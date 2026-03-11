package grafo;

/**
 * Implementação simplificada de busca de menor custo entre
 * nós de origem e um nó de destino dentro de um grafo.
 *
 * A classe percorre todas as arestas que partem dos nós de origem
 * e seleciona aquela que possui o menor custo logístico até o
 * destino especificado, desde que exista capacidade residual.
 *
 * Essa abordagem é inspirada no princípio do algoritmo de Dijkstra,
 * porém não executa o algoritmo completo de caminhos mínimos em grafos.
 */
public class Dijkstra {

    /**
     * Encontra a aresta de menor custo logístico que conecta
     * algum nó de origem ao destino especificado.
     *
     * Apenas arestas com capacidade residual positiva são consideradas.
     *
     * @param g grafo contendo os nós e arestas
     * @param destinoId identificador do nó de destino
     * @return a aresta de menor custo que leva ao destino,
     *         ou {@code null} caso nenhuma aresta válida seja encontrada
     */
    public Aresta menorCaminho(Grafo g, long destinoId) {

        Aresta melhor = null;
        double menorCusto = Double.MAX_VALUE;

        // Percorre todos os nós de origem do grafo
        for (No origem : g.getNosOrigem()) {

            // Analisa todas as arestas que saem do nó
            for (Aresta aresta : origem.getArestas()) {

                // Verifica se a aresta leva ao destino desejado
                if (aresta.getUpId() != destinoId)
                    continue;

                // Ignora arestas sem capacidade residual
                if (aresta.getCapacidadeResidual() <= 0)
                    continue;

                // Atualiza a melhor aresta encontrada
                if (aresta.getCustoLogistico() < menorCusto) {
                    menorCusto = aresta.getCustoLogistico();
                    melhor = aresta;
                }
            }
        }

        return melhor;
    }
}