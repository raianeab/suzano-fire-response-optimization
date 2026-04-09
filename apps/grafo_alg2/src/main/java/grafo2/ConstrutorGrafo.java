package grafo2;

import dominio.OcorrenciaIncendio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Constrói grafos de fluxo de custo mínimo para o Network Simplex.
 *
 * Balanceamento (somaOferta == somaDemanda é pré-condição do NS):
 *
 *  - Oferta > Demanda: adiciona nó ARTIFICIAL transbordo com demanda = excesso
 *    e arestas de custo 0 de cada origem para ele.
 *
 *  - Demanda > Oferta: adiciona nó ARTIFICIAL fonte com oferta = déficit
 *    e arestas de custo 0 dele para cada destino.
 *
 * CRÍTICO — por que adicionarNoArtificial e adicionarArestaArtificial:
 *  - adicionarNoDestino/adicionarNoOrigem colocam o nó nas listas do NS,
 *    fazendo o InicializadorRede criar arestas Big-M para eles.
 *    Dois caminhos Big-M iguais causam ciclo degenerado.
 *  - adicionarAresta cria aresta reversa automática -> fluxo negativo no NS.
 *  - adicionarNoArtificial + adicionarArestaArtificial evitam ambos os problemas.
 *
 * @author G02
 */
public class ConstrutorGrafo {

    /**
     * Constrói um grafo individual para o tipo de recurso informado,
     * sem limite de distância máxima.
     *
     * @param clusters    clusters formados pelo DBSCAN
     * @param ocorrencias lista de ocorrências com demanda pelo recurso
     * @param tipoRecurso tipo de recurso sendo alocado
     * @return grafo balanceado pronto para o Network Simplex
     */
    public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso) {
        return construirGrafoIndividual(clusters, ocorrencias, tipoRecurso, null);
    }

    /**
     * Constrói um grafo individual para o tipo de recurso com filtro de distância máxima
     * por grupo. Aplica fator de severidade ao custo das arestas e balanceia o grafo
     * adicionando nós artificiais quando oferta ≠ demanda.
     *
     * @param clusters                clusters formados pelo DBSCAN
     * @param ocorrencias             lista de ocorrências com demanda pelo recurso
     * @param tipoRecurso             tipo de recurso sendo alocado
     * @param distanciaMaximaPorGrupo mapa "aereo"/"terrestre" → distância máxima em km,
     *                                ou null para sem filtro
     * @return grafo balanceado pronto para o Network Simplex
     */
    public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso,
                                          Map<String, Double> distanciaMaximaPorGrupo) {

        Grafo g = new Grafo(tipoRecurso);

        String grupo   = resolverGrupo(tipoRecurso);
        double distMax = Double.MAX_VALUE;
        if (distanciaMaximaPorGrupo != null && distanciaMaximaPorGrupo.containsKey(grupo))
            distMax = distanciaMaximaPorGrupo.get(grupo);

        // 1. Nos de origem — clusters com disponibilidade > 0
        for (Cluster c : clusters) {
            int disp = c.getDisponibilidade(tipoRecurso);
            if (disp <= 0) continue;
            g.adicionarNoOrigem(c.getId());
            g.getNoPorId(c.getId()).setDemanda(-disp);
        }

        // 2. Nos de destino — ocorrencias com demanda pelo recurso
        for (OcorrenciaIncendio oc : ocorrencias) {
            int demanda = oc.getDemanda(tipoRecurso);
            if (demanda > 0)
                g.adicionarNoDestino(oc.getId(), demanda);
        }

        // 3. Arestas reais — apenas dentro da distancia maxima do grupo
        for (Cluster c : clusters) {
            int disp = c.getDisponibilidade(tipoRecurso);
            if (disp <= 0) continue;

            for (OcorrenciaIncendio oc : ocorrencias) {
                if (oc.getDemanda(tipoRecurso) <= 0) continue;

                double dist = calcularHaversine(
                        c.getCentroideLatitude(), c.getCentroideLongitude(),
                        oc.getLatitude(), oc.getLongitude());

                if (dist > distMax) continue;

                // Fator de prioridade por severidade:
                // Alta = 0.5x distância (muito atrativo), Média = 1.0x, Baixa = 2.0x
                // Faz o NS preferir ocorrências de maior severidade, igual ao SSP.
                double fatorSeveridade;
                switch (oc.getSeveridade()) {
                    case "Alta":  fatorSeveridade = 0.5; break;
                    case "Média": fatorSeveridade = 1.0; break;
                    default:      fatorSeveridade = 2.0; break; // Baixa
                }
                g.adicionarAresta(c.getId(), oc.getId(), dist * fatorSeveridade, disp);
            }
        }

        // -----------------------------------------------------------------------
        // Balanceamento: NS exige somaOferta == somaDemanda (soma total = 0).
        // -----------------------------------------------------------------------
        int somaOrigem    = g.getNosOrigem().stream().mapToInt(No::getDemanda).sum();
        int somaDestino   = g.getNosDestino().stream().mapToInt(No::getDemanda).sum();
        int desequilibrio = somaOrigem + somaDestino;

        if (desequilibrio < 0) {
            // Oferta > Demanda — transbordo artificial absorve o excesso
            long idTransbordo = gerarIdBalanceamento(g, 1_000_000L);
            No transbordo = g.adicionarNoArtificial(idTransbordo);
            transbordo.setDemanda(-desequilibrio); // positivo = absorve excesso

            for (No origem : new ArrayList<>(g.getNosOrigem())) {
                g.adicionarArestaArtificial(origem, transbordo, 0.0,
                        Math.abs(origem.getDemanda()));
            }

        } else if (desequilibrio > 0) {
            // Demanda > Oferta — fonte artificial supre o deficit
            long idFonte = gerarIdBalanceamento(g, 2_000_000L);
            No fonte = g.adicionarNoArtificial(idFonte);
            fonte.setDemanda(-desequilibrio); // negativo = oferta ficticia

            for (No destino : new ArrayList<>(g.getNosDestino())) {
                g.adicionarArestaArtificial(fonte, destino, 0.0, desequilibrio);
            }
        }

        return g;
    }

    // -------------------------------------------------------------------------
    // Auxiliares
    // -------------------------------------------------------------------------

    /**
     * Gera um id para o nó de balanceamento que não colide com ids de origem/destino.
     *
     * @param g      grafo em construção
     * @param offset valor base adicionado ao maior id existente para evitar colisão
     * @return id único para o nó de balanceamento
     */
    private long gerarIdBalanceamento(Grafo g, long offset) {
        long maxOrigem  = g.getNosOrigem().stream().mapToLong(No::getId).max().orElse(0);
        long maxDestino = g.getNosDestino().stream().mapToLong(No::getId).max().orElse(0);
        return Math.max(maxOrigem, maxDestino) + offset;
    }

    /**
     * Resolve o grupo de recurso ("aereo" ou "terrestre") a partir do tipo.
     *
     * @param tipoRecurso tipo de recurso (ex: "Avião", "Veículo 4x4")
     * @return grupo ao qual pertence o tipo
     * @throws IllegalArgumentException se o tipo não for reconhecido
     */
    private String resolverGrupo(String tipoRecurso) {
        switch (tipoRecurso) {
            case "Avião":
            case "Helicóptero":
                return "aereo";
            case "Veículo 4x4":
            case "Veículo 4x2":
            case "Veículo Pipa":
            case "Veículo Multi Uso":
                return "terrestre";
            default:
                throw new IllegalArgumentException(
                        "Tipo de recurso desconhecido: " + tipoRecurso);
        }
    }

    /**
     * Calcula a distância em km entre dois pontos geográficos usando a fórmula de Haversine.
     *
     * @param lat1 latitude do primeiro ponto em graus decimais
     * @param lon1 longitude do primeiro ponto em graus decimais
     * @param lat2 latitude do segundo ponto em graus decimais
     * @param lon2 longitude do segundo ponto em graus decimais
     * @return distância em quilômetros
     */
    private double calcularHaversine(double lat1, double lon1,
                                     double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
