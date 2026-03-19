package grafo;

import main.OcorrenciaIncendio;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Classe responsável por construir grafos a partir dos clusters
 * de rastreadores e ocorrências de incêndio.
 *
 * Cada grafo representa a alocação de um tipo específico de recurso
 * entre clusters (origem) e ocorrências (destino).
 *
 * O custo logístico de cada aresta é calculado pela distância entre
 * o centroide do cluster e a ocorrência. A capacidade da aresta é
 * a quantidade de rastreadores disponíveis do tipo no cluster.
 */
public class ConstrutorGrafo {

    /**
     * Constrói um conjunto de grafos, um para cada tipo de recurso
     * necessário nas ocorrências de incêndio.
     *
     * @param clusters lista de clusters formados pelo DBSCAN
     * @param ocorrencias lista de ocorrências de incêndio
     * @return lista de grafos, um por tipo de recurso
     */
    public List<Grafo> construirGrafos(List<Cluster> clusters,
                                       List<OcorrenciaIncendio> ocorrencias) {

        List<Grafo> grafos = new ArrayList<>();
        Set<String> tiposRecurso = new LinkedHashSet<>();

        for (OcorrenciaIncendio oc : ocorrencias)
            tiposRecurso.addAll(oc.getRecursosNecessarios().keySet());

        for (String tipo : tiposRecurso)
            grafos.add(construirGrafoIndividual(clusters, ocorrencias, tipo));

        return grafos;
    }

    /**
     * Constrói um grafo individual para um tipo específico de recurso.
     *
     * O grafo possui:
     * - Nós de origem: clusters com rastreadores disponíveis do tipo
     * - Nós de destino: ocorrências que demandam o recurso
     * - Arestas: conexão entre cluster e ocorrência com custo calculado
     *   pela distância Haversine entre o centroide do cluster e a UP
     *
     * @param clusters lista de clusters formados pelo DBSCAN
     * @param ocorrencias lista de ocorrências de incêndio
     * @param tipoRecurso tipo de recurso considerado no grafo
     * @return grafo construído para o tipo de recurso especificado
     */
    public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso) {

        Grafo g = new Grafo();

        // 1. Origem: clusters com rastreadores disponíveis do tipo solicitado
        for (Cluster c : clusters) {
            if (c.getDisponibilidade(tipoRecurso) > 0)
                g.adicionarNoOrigem(c.getId());
        }

        // 2. Destino: ocorrências com demanda pelo recurso
        for (OcorrenciaIncendio oc : ocorrencias) {
            int demanda = oc.getDemanda(tipoRecurso);
            if (demanda > 0)
                g.adicionarNoDestino(oc.getId(), demanda);
        }

        // 3. Arestas: distância do centroide do cluster à ocorrência
        // Capacidade = quantidade de rastreadores disponíveis do tipo no cluster
        for (Cluster c : clusters) {
            int disponibilidade = c.getDisponibilidade(tipoRecurso);
            if (disponibilidade <= 0) continue;

            for (OcorrenciaIncendio oc : ocorrencias) {
                if (oc.getDemanda(tipoRecurso) <= 0) continue;

                double dist = calcularHaversine(
                        c.getCentroideLatitude(), c.getCentroideLongitude(),
                        oc.getLatitude(), oc.getLongitude()
                );

                g.adicionarAresta(c.getId(), oc.getId(), dist, disponibilidade);
            }
        }

        return g;
    }

    /**
     * Calcula a distância geográfica entre dois pontos
     * utilizando a fórmula de Haversine.
     *
     * @param lat1 latitude do primeiro ponto
     * @param lon1 longitude do primeiro ponto
     * @param lat2 latitude do segundo ponto
     * @param lon2 longitude do segundo ponto
     * @return distância em quilômetros
     */
    private double calcularHaversine(double lat1, double lon1,
                                     double lat2, double lon2) {

        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) *
                        Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
