package routing.integration;

import grafo2.Cluster;
import grafo2.Grafo;
import grafo2.No;
import dominio.OcorrenciaIncendio;
import routing.config.RoutingConfig;
import routing.costmatrix.CostMatrixBuilder;
import routing.costmatrix.CostMatrixResult;
import routing.util.Coordenada;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Construtor de grafos para o Network Simplex (grafo_alg2).
 * Usa a mesma estratégia de custo híbrido do ConstrutorGrafoHibrido,
 * mas constrói um grafo2.Grafo compatível com o NetworkSimplex.
 */
public class ConstrutorGrafoNS {

    private static final Logger LOG = Logger.getLogger(ConstrutorGrafoNS.class.getName());

    /**
     * Offset aplicado aos IDs de ocorrência para evitar colisão com IDs de cluster
     * no mapa nosPorId do Grafo. Cluster IDs são sequenciais (1, 2, 3...),
     * ocorrência IDs vêm do banco e podem coincidir.
     */
    public static final long DEST_ID_OFFSET = 100_000_000L;

    private final CostMatrixBuilder costMatrixBuilder;
    private CostMatrixResult ultimoResultado;

    public ConstrutorGrafoNS(RoutingConfig config) {
        this.costMatrixBuilder = new CostMatrixBuilder(config);
    }

    public ConstrutorGrafoNS(CostMatrixBuilder builder) {
        this.costMatrixBuilder = builder;
    }

    public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso) {
        Grafo g = new Grafo(tipoRecurso);

        List<Cluster> clustersValidos = new ArrayList<>();
        List<OcorrenciaIncendio> ocorrenciasValidas = new ArrayList<>();

        for (Cluster c : clusters) {
            int disp = c.getDisponibilidade(tipoRecurso);
            if (disp > 0) {
                g.adicionarNoOrigem(c.getId());
                g.getNoPorId(c.getId()).setDemanda(-disp);
                clustersValidos.add(c);
            }
        }

        for (OcorrenciaIncendio oc : ocorrencias) {
            int demanda = oc.getDemanda(tipoRecurso);
            if (demanda > 0) {
                g.adicionarNoDestino(oc.getId() + DEST_ID_OFFSET, demanda);
                ocorrenciasValidas.add(oc);
            }
        }

        if (clustersValidos.isEmpty() || ocorrenciasValidas.isEmpty()) {
            balancear(g);
            return g;
        }

        // Montar coordenadas para a matriz de custos
        List<Coordenada> origens = new ArrayList<>();
        for (Cluster c : clustersValidos)
            origens.add(new Coordenada(c.getCentroideLatitude(), c.getCentroideLongitude()));

        List<Coordenada> destinos = new ArrayList<>();
        for (OcorrenciaIncendio oc : ocorrenciasValidas)
            destinos.add(new Coordenada(oc.getLatitude(), oc.getLongitude()));

        // Calcular matriz via estratégia (euclidean, hybrid, etc.)
        CostMatrixResult resultado = costMatrixBuilder.construir(origens, destinos);
        this.ultimoResultado = resultado;

        LOG.info("[NS] Estratégia: " + costMatrixBuilder.getStrategy().getNome());
        resultado.imprimirResumo();

        // Criar arestas
        for (int i = 0; i < clustersValidos.size(); i++) {
            Cluster c = clustersValidos.get(i);
            int disponibilidade = c.getDisponibilidade(tipoRecurso);
            for (int j = 0; j < ocorrenciasValidas.size(); j++) {
                g.adicionarAresta(c.getId(), ocorrenciasValidas.get(j).getId() + DEST_ID_OFFSET,
                        resultado.getCusto(i, j), disponibilidade);
            }
        }

        balancear(g);
        return g;
    }

    /**
     * Balanceia o grafo para o NetworkSimplex (somaOferta == somaDemanda).
     */
    private void balancear(Grafo g) {
        int somaOrigem = g.getNosOrigem().stream().mapToInt(No::getDemanda).sum();
        int somaDestino = g.getNosDestino().stream().mapToInt(No::getDemanda).sum();
        int desequilibrio = somaOrigem + somaDestino;

        if (desequilibrio < 0) {
            // Oferta > Demanda — transbordo artificial absorve o excesso
            long idTransbordo = gerarIdBalanceamento(g, 1_000_000L);
            No transbordo = g.adicionarNoArtificial(idTransbordo);
            transbordo.setDemanda(-desequilibrio);
            for (No origem : new ArrayList<>(g.getNosOrigem())) {
                g.adicionarArestaArtificial(origem, transbordo, 0.0,
                        Math.abs(origem.getDemanda()));
            }
        } else if (desequilibrio > 0) {
            // Demanda > Oferta — fonte artificial supre o deficit
            long idFonte = gerarIdBalanceamento(g, 2_000_000L);
            No fonte = g.adicionarNoArtificial(idFonte);
            fonte.setDemanda(-desequilibrio);
            for (No destino : new ArrayList<>(g.getNosDestino())) {
                g.adicionarArestaArtificial(fonte, destino, 0.0, desequilibrio);
            }
        }
    }

    private long gerarIdBalanceamento(Grafo g, long offset) {
        long maxOrigem = g.getNosOrigem().stream().mapToLong(No::getId).max().orElse(0);
        long maxDestino = g.getNosDestino().stream().mapToLong(No::getId).max().orElse(0);
        return Math.max(maxOrigem, maxDestino) + offset;
    }

    public CostMatrixResult getUltimoResultado() { return ultimoResultado; }
}
