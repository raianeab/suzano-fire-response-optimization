package grafo;

import java.util.*;

public class Dijkstra {

    public Aresta menorCaminho(Grafo g, long destinoId) {
        Aresta melhor = null;
        double menorCusto = Double.MAX_VALUE;

        for (No origem : g.getNosOrigem()) {
            for (Aresta aresta : origem.getArestas()) {
                if (aresta.getUpId() != destinoId) continue;
                if (aresta.getCapacidadeResidual() <= 0) continue;
                if (aresta.getCustoLogistico() < menorCusto) {
                    menorCusto = aresta.getCustoLogistico();
                    melhor = aresta;
                }
            }
        }

        return melhor;
    }
}
