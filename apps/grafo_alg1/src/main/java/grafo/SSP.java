package grafo;

/**
 * Implementa o algoritmo Successive Shortest Path (SSP) para
 * alocação de recursos em um grafo logístico.
 *
 * O algoritmo resolve um problema equivalente ao de
 * fluxo de custo mínimo (Minimum Cost Flow), onde:
 *
 * - Nós de origem representam rastreadores ou recursos disponíveis
 * - Nós de destino representam unidades produtivas com demanda
 * - Arestas representam conexões logísticas com custo e capacidade
 *
 * A estratégia do SSP consiste em:
 *
 * 1. Enquanto existir demanda não atendida
 * 2. Encontrar o caminho de menor custo até um destino
 * 3. Enviar o máximo fluxo possível por esse caminho
 * 4. Atualizar capacidades e demandas
 *
 * O processo se repete até que:
 *
 * - todas as demandas sejam atendidas, ou
 * - não existam mais caminhos disponíveis com capacidade residual.
 */
public class SSP {

    /** Algoritmo utilizado para encontrar caminhos de menor custo */
    private final Dijkstra dijkstra;

    /**
     * Construtor da classe SSP.
     * Inicializa o algoritmo de Dijkstra utilizado para busca
     * do menor caminho logístico.
     */
    public SSP() {
        this.dijkstra = new Dijkstra();
    }

    /**
     * Executa o algoritmo de alocação de recursos no grafo fornecido.
     *
     * O método tenta satisfazer a demanda dos nós de destino enviando
     * fluxo pelas arestas de menor custo disponíveis.
     *
     * @param g grafo logístico contendo origens, destinos e arestas
     * @return objeto contendo o resultado final das alocações
     */
    public ResultadoAlocacao executar(Grafo g) {

        ResultadoAlocacao resultado = new ResultadoAlocacao();

        // Continua enquanto existir demanda pendente
        while (g.temDemandaInsatisfeita()) {

            boolean enviouFluxo = false;

            // Percorre todos os destinos do grafo
            for (No destino : g.getNosDestino()) {

                if (destino.getDemanda() <= 0)
                    continue;

                // Busca a aresta de menor custo até o destino
                Aresta aresta = dijkstra.menorCaminho(g, destino.getId());

                if (aresta == null)
                    continue;

                if (aresta.getCapacidadeResidual() <= 0)
                    continue;

                // Determina quanto fluxo pode ser enviado
                int fluxo = Math.min(
                        aresta.getCapacidadeResidual(),
                        destino.getDemanda()
                );

                // Atualiza o fluxo da aresta
                aresta.setFluxo(aresta.getFluxo() + fluxo);

                // Atualiza a demanda do destino
                destino.setDemanda(destino.getDemanda() - fluxo);

                // Registra a alocação
                resultado.adicionarAlocacao(
                        aresta.getRastreadorId(),
                        aresta.getUpId(),
                        fluxo
                );

                // Registra a distância logística
                resultado.registrarDistancia(
                        aresta.getRastreadorId(),
                        aresta.getUpId(),
                        aresta.getCustoLogistico()
                );

                enviouFluxo = true;
            }

            // Se nenhum fluxo foi enviado, não há mais caminhos válidos
            if (!enviouFluxo)
                break;
        }

        return resultado;
    }
}

