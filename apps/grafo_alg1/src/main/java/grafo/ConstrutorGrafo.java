package grafo;

import main.OcorrenciaIncendio;
import java.util.*;

public class ConstrutorGrafo {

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

    public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso) {
        return construirGrafoIndividual(clusters, ocorrencias, tipoRecurso, null);
    }

    public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso,
                                          Map<String, Double> distanciaMaximaPorGrupo) {

        Grafo g = new Grafo();

        String grupo = resolverGrupo(tipoRecurso);
        double distMax = Double.MAX_VALUE;

        if (distanciaMaximaPorGrupo != null &&
                distanciaMaximaPorGrupo.containsKey(grupo)) {
            distMax = distanciaMaximaPorGrupo.get(grupo);
        }

        // 🔹 1. Nós de origem (clusters)
        for (Cluster c : clusters) {
            if (c.getDisponibilidade(tipoRecurso) > 0)
                g.adicionarNoOrigem(c.getId());
        }

        // 🔹 2. Nós de destino (ocorrências)
        for (OcorrenciaIncendio oc : ocorrencias) {
            int demanda = oc.getDemanda(tipoRecurso);
            if (demanda > 0)
                g.adicionarNoDestino(oc.getId(), demanda);
        }

        // 🔹 3. Arestas com custo ponderado por severidade
        for (Cluster c : clusters) {

            int disponibilidade = c.getDisponibilidade(tipoRecurso);
            if (disponibilidade <= 0) continue;

            for (OcorrenciaIncendio oc : ocorrencias) {

                if (oc.getDemanda(tipoRecurso) <= 0) continue;

                double dist = calcularHaversine(
                        c.getCentroideLatitude(), c.getCentroideLongitude(),
                        oc.getLatitude(), oc.getLongitude()
                );

                if (dist > distMax) continue;

                double peso = pesoSeveridade(oc.getSeveridade());

                // custo final usado no SSP
                double custo = dist * peso;

                g.adicionarAresta(c.getId(), oc.getId(), custo, disponibilidade);
            }
        }

        return g;
    }


    private double pesoSeveridade(String severidade) {
        if (severidade == null) return 1.0;

        switch (severidade) {
            case "Alta":  return 0.3;  // prioridade forte
            case "Média": return 1.0;
            case "Baixa": return 2.5;  // penalização
            default:      return 1.0;
        }
    }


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
