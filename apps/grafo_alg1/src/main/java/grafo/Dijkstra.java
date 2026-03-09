package grafo;

import java.util.*;

public class Dijkstra {

    public List<Aresta> menorCaminho(Grafo g, long destinoId) {
        Map<Long, Double> distancias = new HashMap<>();
        Map<Long, Aresta> arestaAnterior = new HashMap<>();
        PriorityQueue<long[]> fila = new PriorityQueue<>(
                Comparator.comparingDouble(a -> Double.longBitsToDouble(a[1]))
        );

        for (No no : g.getTodosNos())
            distancias.put(no.getId(), Double.MAX_VALUE);

        for (No no : g.getNosOrigem()) {
            distancias.put(no.getId(), 0.0);
            fila.offer(new long[]{no.getId(), Double.doubleToLongBits(0.0)});
        }

        while (!fila.isEmpty()) {
            long[] atual = fila.poll();
            long noAtualId = atual[0];
            double distAtual = Double.longBitsToDouble(atual[1]);

            if (distAtual > distancias.get(noAtualId)) continue;

            No noAtual = g.getNoPorId(noAtualId);
            for (Aresta aresta : noAtual.getArestas()) {
                if (aresta.getCapacidadeResidual() <= 0) continue;

                long vizinhoId = aresta.getUpId();
                double novaDist = distancias.get(noAtualId) + aresta.getCustoLogistico();

                if (novaDist < distancias.getOrDefault(vizinhoId, Double.MAX_VALUE)) {
                    distancias.put(vizinhoId, novaDist);
                    arestaAnterior.put(vizinhoId, aresta);
                    fila.offer(new long[]{vizinhoId, Double.doubleToLongBits(novaDist)});
                }
            }
        }

        return reconstruirCaminho(arestaAnterior, destinoId);
    }

    private List<Aresta> reconstruirCaminho(Map<Long, Aresta> arestaAnterior, long destinoId) {
        List<Aresta> caminho = new ArrayList<>();
        Long atual = destinoId;

        while (arestaAnterior.containsKey(atual)) {
            Aresta aresta = arestaAnterior.get(atual);
            caminho.add(0, aresta);
            atual = aresta.getRastreadorId();
        }

        return caminho.isEmpty() ? null : caminho;
    }
}
