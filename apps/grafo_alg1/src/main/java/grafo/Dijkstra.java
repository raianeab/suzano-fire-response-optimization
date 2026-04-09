package grafo;

/**
 * Implementação de busca do menor custo global entre todos os
 * pares (origem, destino) de um grafo bipartido.
 *
 * Em cada chamada, percorre todas as arestas do grafo e retorna
 * aquela com o menor custo logístico, desde que tenha capacidade
 * residual e que o destino ainda possua demanda não satisfeita.
 *
 * Essa abordagem implementa corretamente o princípio do SSP:
 * a cada iteração, o caminho aumentante escolhido é o de menor
 * custo global, não o de menor custo por destino individualmente.
 */
public class Dijkstra {

    /**
     * Encontra a aresta de menor custo logístico em todo o grafo,
     * considerando todos os pares (origem, destino) simultaneamente.
     *
     * Apenas arestas com capacidade residual positiva e cujo destino
     * ainda possua demanda não satisfeita são consideradas.
     *
     * @param g grafo contendo os nós e arestas
     * @return a aresta de menor custo global, ou {@code null} se não houver
     */
    public Aresta menorCaminho(Grafo g) {

        Aresta melhor = null;
        double menorCusto = Double.MAX_VALUE;

        // Percorre todos os nós de origem do grafo
        for (No origem : g.getNosOrigem()) {

            // Analisa todas as arestas que saem do nó
            for (Aresta aresta : origem.getArestas()) {

                // Ignora arestas sem capacidade residual
                if (aresta.getCapacidadeResidual() <= 0)
                    continue;

                // Ignora se o destino já está satisfeito
                No destino = g.getNoPorId(aresta.getUpId());
                if (destino == null || destino.getDemanda() <= 0)
                    continue;

                // Atualiza a melhor aresta encontrada globalmente
                if (aresta.getCustoLogistico() < menorCusto) {
                    menorCusto = aresta.getCustoLogistico();
                    melhor = aresta;
                }
            }
        }

        return melhor;
    }
}
