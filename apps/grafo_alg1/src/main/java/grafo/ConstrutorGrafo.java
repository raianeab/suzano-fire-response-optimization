package grafo;

import main.OcorrenciaIncendio;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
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
 *
 * Um filtro de distância máxima por grupo de recurso impede que
 * clusters muito distantes sejam considerados na alocação:
 * - Grupo "aereo": Avião, Helicóptero
 * - Grupo "terrestre": demais tipos de veículos e brigadistas
 *
 * Se nenhum cluster estiver dentro do limite para uma ocorrência,
 * ela não recebe recursos e é classificada como não atendida.
 */
public class ConstrutorGrafo {

    /**
     * Constrói um conjunto de grafos, um para cada tipo de recurso
     * necessário nas ocorrências de incêndio.
     *
     * Usa distância máxima ilimitada — sem filtro por distância.
     * Use construirGrafoIndividual com distanciaMaximaPorGrupo para
     * aplicar o filtro configurado pelo front-end.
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
            grafos.add(construirGrafoIndividual(clusters, ocorrencias, tipo, null));

        return grafos;
    }

    /**
     * Constrói um grafo individual para um tipo específico de recurso,
     * sem filtro de distância máxima.
     *
     * @param clusters lista de clusters formados pelo DBSCAN
     * @param ocorrencias lista de ocorrências de incêndio
     * @param tipoRecurso tipo de recurso considerado no grafo
     * @return grafo construído para o tipo de recurso especificado
     */
    public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso) {
        return construirGrafoIndividual(clusters, ocorrencias, tipoRecurso, null);
    }

    /**
     * Constrói um grafo individual para um tipo específico de recurso,
     * aplicando filtro de distância máxima por grupo configurado pelo front-end.
     *
     * Clusters cujo centroide está além da distância máxima definida para
     * o grupo do recurso não geram aresta para a ocorrência — são ignorados
     * na alocação. Se nenhum cluster estiver dentro do limite, a ocorrência
     * fica sem recursos e é classificada como não atendida.
     *
     * Grupos de recurso:
     * - "aereo": Avião, Helicóptero
     * - "terrestre": Veículo 4x4, Veículo 4x2, Veículo Pipa Fixo,
     *   Veículo Pipa Spot, Veículo Multi Uso, Brigadista Fixo, Brigadista Spot
     *
     * @param clusters lista de clusters formados pelo DBSCAN
     * @param ocorrencias lista de ocorrências de incêndio
     * @param tipoRecurso tipo de recurso considerado no grafo
     * @param distanciaMaximaPorGrupo mapa "aereo"/"terrestre" -> distância máxima em km
     *                                 null ou ausência de chave = sem limite
     * @return grafo construído para o tipo de recurso especificado
     */
    public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso,
                                          Map<String, Double> distanciaMaximaPorGrupo) {

        Grafo g = new Grafo();

        // Resolve o grupo do tipo de recurso e a distância máxima permitida
        String grupo = resolverGrupo(tipoRecurso);
        double distMax = Double.MAX_VALUE;
        if (distanciaMaximaPorGrupo != null && distanciaMaximaPorGrupo.containsKey(grupo))
            distMax = distanciaMaximaPorGrupo.get(grupo);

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

        // 3. Arestas: apenas clusters dentro da distância máxima permitida
        for (Cluster c : clusters) {
            int disponibilidade = c.getDisponibilidade(tipoRecurso);
            if (disponibilidade <= 0) continue;

            for (OcorrenciaIncendio oc : ocorrencias) {
                if (oc.getDemanda(tipoRecurso) <= 0) continue;

                double dist = calcularHaversine(
                        c.getCentroideLatitude(), c.getCentroideLongitude(),
                        oc.getLatitude(), oc.getLongitude()
                );

                // Ignora clusters além da distância máxima do grupo
                if (dist > distMax) continue;

                g.adicionarAresta(c.getId(), oc.getId(), dist, disponibilidade);
            }
        }

        return g;
    }

    /**
     * Resolve o grupo de recurso a partir do tipo.
     *
     * @param tipoRecurso tipo de recurso (ex: "Avião", "Veículo 4x4")
     * @return "aereo" para recursos aéreos, "terrestre" para os demais
     */
    private String resolverGrupo(String tipoRecurso) {
        if (tipoRecurso == null) return "terrestre";
        switch (tipoRecurso) {
            case "Avião":
            case "Helicóptero":
                return "aereo";
            default:
                return "terrestre";
        }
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
