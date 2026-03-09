package grafo;

import main.OcorrenciaIncendio;
import main.Rastreadores;
import main.RotaAcesso;

import java.util.*;

public class ConstrutorGrafo {

    public List<Grafo> construirGrafos(List<Rastreadores> rastreadores,
                                       List<OcorrenciaIncendio> ocorrencias,
                                       List<RotaAcesso> rotas) {
        List<Grafo> grafos = new ArrayList<>();

        // coleta todos os tipos de recurso distintos entre todas as ocorrências
        Set<String> tiposRecurso = new HashSet<>();
        for (OcorrenciaIncendio oc : ocorrencias)
            tiposRecurso.addAll(oc.getRecursosNecessarios().keySet());

        // constrói um grafo por tipo de recurso
        for (String tipoRecurso : tiposRecurso) {
            Grafo g = construirGrafo(rastreadores, ocorrencias, rotas, tipoRecurso);
            grafos.add(g);
        }

        return grafos;
    }

    private Grafo construirGrafo(List<Rastreadores> rastreadores,
                                  List<OcorrenciaIncendio> ocorrencias,
                                  List<RotaAcesso> rotas,
                                  String tipoRecurso) {
        Grafo g = new Grafo();

        // nós de origem
        for (Rastreadores r : rastreadores) {
            if ("Ativo".equals(r.getStatus()))
                g.adicionarNoOrigem(r.getId());
        }

        // nós de destino — uma por ocorrência que tem demanda do tipo
        for (OcorrenciaIncendio oc : ocorrencias) {
            int demanda = oc.getDemanda(tipoRecurso);
            if (demanda > 0)
                g.adicionarNoDestino(oc.getId(), demanda);
        }

        // coleta custos para normalização
        List<Double> distancias = new ArrayList<>();
        List<Double> tempos = new ArrayList<>();

        for (RotaAcesso rota : rotas) {
            if (!rota.verificarAcessibilidade()) continue;
            Rastreadores rastreador = buscarRastreadorPorId(rastreadores, rota.getRastreadorId());
            OcorrenciaIncendio ocorrencia = buscarOcorrenciaPorUpId(ocorrencias, rota.getUpId());
            if (rastreador == null || ocorrencia == null) continue;

            double dist = calcularHaversine(
                rastreador.getLatitude(), rastreador.getLongitude(),
                ocorrencia.getLatitude(), ocorrencia.getLongitude()
            );
            distancias.add(dist);
            tempos.add((double) rota.getTempoEstimadoMinutos());
        }

        double distMin = distancias.stream().mapToDouble(d -> d).min().orElse(0);
        double distMax = distancias.stream().mapToDouble(d -> d).max().orElse(1);
        double tempoMin = tempos.stream().mapToDouble(d -> d).min().orElse(0);
        double tempoMax = tempos.stream().mapToDouble(d -> d).max().orElse(1);

        // arestas de rota com custo normalizado
        int idx = 0;
        for (RotaAcesso rota : rotas) {
            if (!rota.verificarAcessibilidade()) continue;
            Rastreadores rastreador = buscarRastreadorPorId(rastreadores, rota.getRastreadorId());
            OcorrenciaIncendio ocorrencia = buscarOcorrenciaPorUpId(ocorrencias, rota.getUpId());
            if (rastreador == null || ocorrencia == null) continue;

            double distNorm = distMin == distMax ? 0 :
                NormalizadorMinMax.normalizar(distancias.get(idx), distMin, distMax);
            double tempoNorm = tempoMin == tempoMax ? 0 :
                NormalizadorMinMax.normalizar(tempos.get(idx), tempoMin, tempoMax);
            double dificuldade = converterDificuldade(rota.getDificuldadeTerreno());
            double custo = (distNorm + tempoNorm + dificuldade) / 3.0;

            g.adicionarAresta(rota.getRastreadorId(), ocorrencia.getId(),
                              custo, ocorrencia.getDemanda(tipoRecurso));
            idx++;
        }

        return g;
    }

    private Rastreadores buscarRastreadorPorId(List<Rastreadores> rastreadores, Long id) {
        for (Rastreadores r : rastreadores)
            if (r.getId().equals(id)) return r;
        return null;
    }

    private OcorrenciaIncendio buscarOcorrenciaPorUpId(List<OcorrenciaIncendio> ocorrencias, Long upId) {
        for (OcorrenciaIncendio oc : ocorrencias)
            if (oc.getUnidadeProdutiva().getId().equals(upId)) return oc;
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

    private double converterDificuldade(String dificuldade) {
        switch (dificuldade) {
            case "Baixa": return 0.0;
            case "Média": return 0.5;
            case "Alta":  return 1.0;
            default:      return 0.5;
        }
    }
}