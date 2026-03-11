package grafo;

import main.*;
import java.util.*;

public class ConstrutorGrafo {

    public List<Grafo> construirGrafos(List<Rastreadores> rastreadores,
                                       List<OcorrenciaIncendio> ocorrencias,
                                       List<RotaAcesso> rotas) {
        List<Grafo> grafos = new ArrayList<>();
        Set<String> tiposRecurso = new LinkedHashSet<>();

        for (OcorrenciaIncendio oc : ocorrencias)
            tiposRecurso.addAll(oc.getRecursosNecessarios().keySet());

        for (String tipo : tiposRecurso) {
            grafos.add(construirGrafoIndividual(rastreadores, ocorrencias, tipo));
        }
        return grafos;
    }

    public Grafo construirGrafoIndividual(List<Rastreadores> rastreadores,
                                           List<OcorrenciaIncendio> ocorrencias,
                                           String tipoRecurso) {
        Grafo g = new Grafo();

        // 1. Origem: Rastreadores (Capacidade disponível)
        for (Rastreadores r : rastreadores) {
            if ("Ativo".equals(r.getStatus()) && r.getDisponibilidade(tipoRecurso) > 0)
                g.adicionarNoOrigem(r.getId());
        }

        // 2. Destino: Ocorrências (Demanda exata)
        for (OcorrenciaIncendio oc : ocorrencias) {
            int demanda = oc.getDemanda(tipoRecurso);
            if (demanda > 0) {
                // O Grafo deve limitar a entrada no nó de destino à demanda exata
                g.adicionarNoDestino(oc.getId(), demanda);
            }
        }

        // 3. Arestas: Conexão Direta
        for (Rastreadores r : rastreadores) {
            if (!"Ativo".equals(r.getStatus()) || r.getDisponibilidade(tipoRecurso) <= 0) continue;

            for (OcorrenciaIncendio oc : ocorrencias) {
                int demandaOcorrencia = oc.getDemanda(tipoRecurso);
                if (demandaOcorrencia <= 0) continue;

                double dist = calcularHaversine(r.getLatitude(), r.getLongitude(),
                        oc.getLatitude(), oc.getLongitude());

                // IMPORTANTE: A capacidade da aresta deve ser o MÍNIMO entre
                // o que o rastreador tem e o que a ocorrência precisa.
                int capacidadeAresta = Math.min(r.getDisponibilidade(tipoRecurso), demandaOcorrencia);

                g.adicionarAresta(r.getId(), oc.getId(), dist, capacidadeAresta);
            }
        }
        return g;
    }

    private double calcularHaversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
