package grafo;

import main.*;
import java.util.*;

/**
 * Classe responsável por construir grafos a partir das informações
 * de rastreadores e ocorrências de incêndio.
 *
 * Cada grafo representa a alocação de um tipo específico de recurso
 * entre rastreadores (origem) e ocorrências (destino).
 *
 * A estrutura gerada pode ser utilizada posteriormente em algoritmos
 * de otimização de fluxo e custo mínimo para distribuição de recursos.
 */
public class ConstrutorGrafo {

    /**
     * Constrói um conjunto de grafos, um para cada tipo de recurso necessário
     * nas ocorrências de incêndio.
     *
     * @param rastreadores lista de rastreadores disponíveis
     * @param ocorrencias lista de ocorrências de incêndio
     * @return lista de grafos, onde cada grafo representa a distribuição
     *         de um tipo específico de recurso
     */
    public List<Grafo> construirGrafos(List<Rastreadores> rastreadores,
                                       List<OcorrenciaIncendio> ocorrencias) {

        List<Grafo> grafos = new ArrayList<>();
        Set<String> tiposRecurso = new LinkedHashSet<>();

        // Coleta todos os tipos de recursos necessários nas ocorrências
        for (OcorrenciaIncendio oc : ocorrencias)
            tiposRecurso.addAll(oc.getRecursosNecessarios().keySet());

        // Cria um grafo para cada tipo de recurso
        for (String tipo : tiposRecurso) {
            grafos.add(construirGrafoIndividual(rastreadores, ocorrencias, tipo));
        }

        return grafos;
    }

    /**
     * Constrói um grafo individual para um tipo específico de recurso.
     *
     * O grafo possui:
     * - Nós de origem: rastreadores ativos com disponibilidade do recurso
     * - Nós de destino: ocorrências que demandam o recurso
     * - Arestas: conexões entre rastreadores e ocorrências com custo logístico
     *
     * @param rastreadores lista de rastreadores disponíveis
     * @param ocorrencias lista de ocorrências de incêndio
     * @param tipoRecurso tipo de recurso considerado no grafo
     * @return grafo construído para o tipo de recurso especificado
     */
    public Grafo construirGrafoIndividual(List<Rastreadores> rastreadores,
                                          List<OcorrenciaIncendio> ocorrencias,
                                          String tipoRecurso) {

        Grafo g = new Grafo();

        // 1. Origem: Rastreadores com recursos disponíveis
        for (Rastreadores r : rastreadores) {
            if ("Ativo".equals(r.getStatus()) && r.getDisponibilidade(tipoRecurso) > 0)
                g.adicionarNoOrigem(r.getId());
        }

        // 2. Destino: Ocorrências com demanda pelo recurso
        for (OcorrenciaIncendio oc : ocorrencias) {
            int demanda = oc.getDemanda(tipoRecurso);
            if (demanda > 0) {
                // Limita a entrada no nó de destino à demanda exata
                g.adicionarNoDestino(oc.getId(), demanda);
            }
        }

        // 3. Arestas: conexão entre rastreadores e ocorrências
        for (Rastreadores r : rastreadores) {

            if (!"Ativo".equals(r.getStatus()) || r.getDisponibilidade(tipoRecurso) <= 0)
                continue;

            for (OcorrenciaIncendio oc : ocorrencias) {

                int demandaOcorrencia = oc.getDemanda(tipoRecurso);
                if (demandaOcorrencia <= 0)
                    continue;

                // Distância geográfica entre rastreador e ocorrência
                double dist = calcularHaversine(
                        r.getLatitude(), r.getLongitude(),
                        oc.getLatitude(), oc.getLongitude()
                );

                // Capacidade máxima de envio de recurso
                int capacidadeAresta =
                        Math.min(r.getDisponibilidade(tipoRecurso), demandaOcorrencia);

                g.adicionarAresta(r.getId(), oc.getId(), dist, capacidadeAresta);
            }
        }

        return g;
    }

    /**
     * Calcula a distância geográfica entre dois pontos da Terra
     * utilizando a fórmula de Haversine.
     *
     * A distância é retornada em quilômetros.
     *
     * @param lat1 latitude do primeiro ponto
     * @param lon1 longitude do primeiro ponto
     * @param lat2 latitude do segundo ponto
     * @param lon2 longitude do segundo ponto
     * @return distância entre os dois pontos em quilômetros
     */
    private double calcularHaversine(double lat1, double lon1,
                                     double lat2, double lon2) {

        final int R = 6371; // Raio da Terra em km

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) *
                   Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);

        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
