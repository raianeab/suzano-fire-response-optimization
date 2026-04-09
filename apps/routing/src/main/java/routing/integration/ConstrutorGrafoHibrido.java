package routing.integration;

import grafo.Cluster;
import grafo.Grafo;
import dominio.OcorrenciaIncendio;
import routing.config.RoutingConfig;
import routing.costmatrix.CostMatrixBuilder;
import routing.costmatrix.CostMatrixResult;
import routing.util.Coordenada;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Construtor de grafos que utiliza a estratégia híbrida de routing
 * para calcular os custos das arestas.
 *
 * Substitui o ConstrutorGrafo original (que usa Haversine pura)
 * sem alterar a lógica do algoritmo SSP.
 */
public class ConstrutorGrafoHibrido {

    private static final Logger LOG = Logger.getLogger(ConstrutorGrafoHibrido.class.getName());

    /**
     * Offset aplicado aos IDs de destino (ocorrências) no grafo para evitar
     * colisão com IDs de origem (clusters) no mapa compartilhado de nós.
     * O SSP retorna os IDs com offset; o handler deve subtrair este valor.
     */
    public static final long DEST_ID_OFFSET = 100_000_000L;

    private final CostMatrixBuilder costMatrixBuilder;
    private CostMatrixResult ultimoResultado;

    public ConstrutorGrafoHibrido(RoutingConfig config) {
        this.costMatrixBuilder = new CostMatrixBuilder(config);
    }

    public ConstrutorGrafoHibrido(CostMatrixBuilder builder) {
        this.costMatrixBuilder = builder;
    }

    /**
     * Constrói um grafo individual usando a estratégia de custo configurada.
     */
    public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso) {
        Grafo g = new Grafo();

        List<Cluster> clustersValidos = new ArrayList<>();
        List<OcorrenciaIncendio> ocorrenciasValidas = new ArrayList<>();

        for (Cluster c : clusters) {
            if (c.getDisponibilidade(tipoRecurso) > 0) {
                g.adicionarNoOrigem(c.getId());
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
            return g;
        }

        // Montar coordenadas
        List<Coordenada> origens = new ArrayList<>();
        for (Cluster c : clustersValidos)
            origens.add(new Coordenada(c.getCentroideLatitude(), c.getCentroideLongitude()));

        List<Coordenada> destinos = new ArrayList<>();
        for (OcorrenciaIncendio oc : ocorrenciasValidas)
            destinos.add(new Coordenada(oc.getLatitude(), oc.getLongitude()));

        // Calcular matriz via estratégia
        CostMatrixResult resultado = costMatrixBuilder.construir(origens, destinos);
        this.ultimoResultado = resultado;

        LOG.info("Estratégia: " + costMatrixBuilder.getStrategy().getNome());
        resultado.imprimirResumo();

        // Criar arestas
        for (int i = 0; i < clustersValidos.size(); i++) {
            Cluster c = clustersValidos.get(i);
            int disponibilidade = c.getDisponibilidade(tipoRecurso);
            for (int j = 0; j < ocorrenciasValidas.size(); j++) {
                OcorrenciaIncendio oc = ocorrenciasValidas.get(j);
                double distKm = routing.util.Haversine.distanciaKm(
                        c.getCentroideLatitude(), c.getCentroideLongitude(),
                        oc.getLatitude(), oc.getLongitude());
                g.adicionarAresta(c.getId(), oc.getId() + DEST_ID_OFFSET, resultado.getCusto(i, j), distKm, disponibilidade);
            }
        }

        return g;
    }

    public CostMatrixResult getUltimoResultado() { return ultimoResultado; }
    public String getEstrategiaAtual() { return costMatrixBuilder.getStrategy().getNome(); }
}
