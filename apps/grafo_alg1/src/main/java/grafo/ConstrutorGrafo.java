package grafo;

import main.OcorrenciaIncendio;
import main.Rastreadores;
import main.RotaAcesso;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConstrutorGrafo {

    public List<Grafo> construirGrafos(List<Rastreadores> rastreadores,
                                       OcorrenciaIncendio ocorrencia,
                                       List<RotaAcesso> rotas) {
        List<Grafo> grafos = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : ocorrencia.getRecursosNecessarios().entrySet()) {
            String tipoRecurso = entry.getKey();
            Grafo g = construirGrafo(rastreadores, ocorrencia, rotas, tipoRecurso);
            grafos.add(g);
        }

        return grafos;
    }

    private Grafo construirGrafo(List<Rastreadores> rastreadores,
                                 OcorrenciaIncendio ocorrencia,
                                 List<RotaAcesso> rotas,
                                 String tipoRecurso) {
        Grafo g = new Grafo();

        // Nós de origem
        for (Rastreadores r : rastreadores) {
            if ("Ativo".equals(r.getStatus()))
                g.adicionarNoOrigem(r.getId());
        }

        // Nó de destino — único, a própria ocorrência
        g.adicionarNoDestino(ocorrencia.getId(), ocorrencia.getDemanda(tipoRecurso));

        // Arestas de rota
        for (RotaAcesso rota : rotas) {
            if (rota.verificarAcessibilidade()) {
                Rastreadores rastreador = buscarRastreadorPorId(rastreadores, rota.getRastreadorId());

                if (rastreador != null) {
                    double distancia = calcularHaversine(
                            rastreador.getLatitude(), rastreador.getLongitude(),
                            ocorrencia.getLatitude(), ocorrencia.getLongitude()
                    );
                    double custo = calcularCustoLogistico(distancia, rota);
                    g.adicionarAresta(rota.getRastreadorId(), ocorrencia.getId(),
                            custo, ocorrencia.getDemanda(tipoRecurso));
                }
            }
        }

        return g;
    }

    private Rastreadores buscarRastreadorPorId(List<Rastreadores> rastreadores, Long id) {
        for (Rastreadores r : rastreadores)
            if (r.getId().equals(id)) return r;
        return null;
    }

    private double calcularHaversine(double lat1, double lon1, double lat2, double lon2) {
        final int RAIO_TERRA = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return RAIO_TERRA * c;
    }

    private double calcularCustoLogistico(double distancia, RotaAcesso rota) {
        double tempo = rota.getTempoEstimadoMinutos();
        double dificuldade = converterDificuldade(rota.getDificuldadeTerreno());
        return (distancia + tempo + dificuldade) / 3.0;
    }

    private double converterDificuldade(String dificuldade) {
        switch (dificuldade) {
            case "Baixa": return 1.0;
            case "Média": return 2.0;
            case "Alta":  return 3.0;
            default:      return 2.0;
        }
    }
}
