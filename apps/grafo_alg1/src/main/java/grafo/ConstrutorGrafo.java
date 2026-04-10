package grafo;

import dominio.OcorrenciaIncendio;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Constrói grafos de fluxo de custo mínimo para o SSP.
 *
 * Cada aresta carrega dois valores de custo separados:
 *
 * - custoLogistico = dist × fatorSeveridade — usado pelo Dijkstra para
 *   priorizar clusters mais próximos de ocorrências críticas. Alta=0.5,
 *   Média=1.0, Baixa=2.0.
 *
 * - distanciaReal = distância Haversine pura em km — usada no output e
 *   no cálculo do custo total reportado, comparável com o Network Simplex.
 *
 * O filtro de distância máxima por grupo usa a distância real para decidir
 * se o cluster está dentro do raio configurado.
 *
 * Grupos de recurso:
 * - "aereo":     Avião, Helicóptero
 * - "terrestre": Veículo 4x4, Veículo 4x2, Veículo Pipa, Veículo Multi Uso
 *
 * @author G02
 */
public class ConstrutorGrafo {

    /**
     * Constrói um grafo individual para cada tipo de recurso presente
     * nas ocorrências fornecidas.
     *
     * @param clusters    clusters formados pelo DBSCAN
     * @param ocorrencias lista de ocorrências ativas com demanda de recursos
     * @return lista de grafos, um por tipo de recurso detectado
     */
    public List<Grafo> construirGrafos(List<Cluster> clusters,
                                       List<OcorrenciaIncendio> ocorrencias) {
        List<Grafo> grafos = new ArrayList<>();
        Set<String> tipos = new LinkedHashSet<>();
        for (OcorrenciaIncendio oc : ocorrencias)
            tipos.addAll(oc.getRecursosNecessarios().keySet());
        for (String tipo : tipos)
            grafos.add(construirGrafoIndividual(clusters, ocorrencias, tipo, null));
        return grafos;
    }

    /**
     * Constrói um grafo individual para o tipo de recurso informado,
     * sem limite de distância máxima.
     *
     * @param clusters    clusters formados pelo DBSCAN
     * @param ocorrencias lista de ocorrências com demanda pelo recurso
     * @param tipoRecurso tipo de recurso sendo alocado
     * @return grafo construído para o tipo de recurso
     */
    public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso) {
        return construirGrafoIndividual(clusters, ocorrencias, tipoRecurso, null);
    }

    /**
     * Constrói um grafo individual para um tipo de recurso com filtro de
     * distância máxima por grupo configurado pelo front-end.
     *
     * @param clusters               clusters formados pelo DBSCAN
     * @param ocorrencias            ocorrências com ocorrência ativa
     * @param tipoRecurso            tipo de recurso sendo alocado
     * @param distanciaMaximaPorGrupo mapa "aereo"/"terrestre" → distância máxima em km
     * @return grafo construído para o tipo de recurso
     */
    public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso,
                                          Map<String, Double> distanciaMaximaPorGrupo) {
        Grafo g = new Grafo();

        String grupo   = resolverGrupo(tipoRecurso);
        double distMax = Double.MAX_VALUE;
        if (distanciaMaximaPorGrupo != null && distanciaMaximaPorGrupo.containsKey(grupo))
            distMax = distanciaMaximaPorGrupo.get(grupo);

        // 1. Nós de origem — clusters com disponibilidade > 0
        for (Cluster c : clusters)
            if (c.getDisponibilidade(tipoRecurso) > 0)
                g.adicionarNoOrigem(c.getId());

        // 2. Nós de destino — ocorrências com demanda pelo recurso
        for (OcorrenciaIncendio oc : ocorrencias) {
            int demanda = oc.getDemanda(tipoRecurso);
            if (demanda > 0)
                g.adicionarNoDestino(oc.getId(), demanda);
        }

        // 3. Arestas — apenas dentro da distância máxima do grupo
        for (Cluster c : clusters) {
            int disp = c.getDisponibilidade(tipoRecurso);
            if (disp <= 0) continue;

            for (OcorrenciaIncendio oc : ocorrencias) {
                if (oc.getDemanda(tipoRecurso) <= 0) continue;

                double distReal = calcularHaversine(
                        c.getCentroideLatitude(), c.getCentroideLongitude(),
                        oc.getLatitude(), oc.getLongitude());

                if (distReal > distMax) continue;

                // custoLogistico = distReal × fator — Dijkstra usa este valor
                // para priorizar ocorrências críticas.
                // distReal é guardada separadamente para o output e custo total.
                double custo = distReal * fatorSeveridade(oc.getSeveridade());

                g.adicionarAresta(c.getId(), oc.getId(), custo, distReal, disp);
            }
        }

        return g;
    }

    /**
     * Fator de prioridade por severidade aplicado ao custo do Dijkstra.
     * Alta → custo reduzido. Baixa → custo aumentado.
     *
     * @param severidade nível de severidade da ocorrência ("Alta", "Média" ou "Baixa")
     * @return fator multiplicador (0.5 para Alta, 1.0 para Média, 2.0 para Baixa)
     */
    private double fatorSeveridade(String severidade) {
        if (severidade == null) return 1.0;
        switch (severidade) {
            case "Alta":  return 0.5;
            case "Média": return 1.0;
            case "Baixa": return 2.0;
            default:      return 1.0;
        }
    }

    /**
     * Resolve o grupo de recurso a partir do tipo.
     * Tipos não mapeados caem em "terrestre" por default.
     *
     * @param tipoRecurso tipo de recurso (ex: "Avião", "Helicóptero", "Veículo 4x4")
     * @return grupo ao qual pertence o tipo ("aereo" ou "terrestre")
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
