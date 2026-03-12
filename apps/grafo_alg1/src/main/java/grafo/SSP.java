package grafo;

import main.Rastreadores;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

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

    public SSP() {
        this.dijkstra = new Dijkstra();
    }

    /**
     * Executa o algoritmo de alocação de recursos no grafo fornecido.
     *
     * Após cada alocação, reduz a capacidade de todas as arestas do
     * mesmo rastreador para refletir o estoque real disponível,
     * evitando que o total alocado ultrapasse o estoque do rastreador.
     *
     * @param g grafo logístico contendo origens, destinos e arestas
     * @param rastreadores lista de rastreadores para atualizar disponibilidade
     * @param tipoRecurso tipo de recurso sendo alocado neste grafo
     * @return objeto contendo o resultado final das alocações
     */
    public ResultadoAlocacao executar(Grafo g, List<Rastreadores> rastreadores, String tipoRecurso) {
        ResultadoAlocacao resultado = new ResultadoAlocacao();

        // Mapa auxiliar para acesso rápido ao rastreador por ID
        Map<Long, Rastreadores> rastreadorPorId = new HashMap<>();
        for (Rastreadores r : rastreadores)
            rastreadorPorId.put(r.getId(), r);

        while (g.temDemandaInsatisfeita()) {
            boolean enviouFluxo = false;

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

                // Atualiza o fluxo da aresta alocada
                aresta.setFluxo(aresta.getFluxo() + fluxo);

                // Atualiza a demanda do destino
                destino.setDemanda(destino.getDemanda() - fluxo);

                // Reduz o estoque do rastreador e sincroniza capacidade
                // de todas as suas arestas no grafo
                Rastreadores r = rastreadorPorId.get(aresta.getRastreadorId());
                if (r != null) {
                    r.reduzirRecurso(tipoRecurso, fluxo);
                    sincronizarCapacidadeArestas(g, aresta.getRastreadorId(), r.getDisponibilidade(tipoRecurso));
                }

                resultado.adicionarAlocacao(aresta.getRastreadorId(), aresta.getUpId(), fluxo);
                resultado.registrarDistancia(aresta.getRastreadorId(), aresta.getUpId(), aresta.getCustoLogistico());

                enviouFluxo = true;
            }

            if (!enviouFluxo)
                break;
        }

        return resultado;
    }

    /**
     * Sincroniza a capacidade de todas as arestas de um rastreador
     * com seu estoque atual, impedindo alocação além do disponível.
     *
     * @param g grafo logístico
     * @param rastreadorId ID do rastreador a sincronizar
     * @param estoqueAtual estoque atual do rastreador após alocação
     */
    private void sincronizarCapacidadeArestas(Grafo g, long rastreadorId, int estoqueAtual) {
        No noOrigem = g.getNoPorId(rastreadorId);
        if (noOrigem == null) return;

        for (Aresta a : noOrigem.getArestas()) {
            // A capacidade máxima desta aresta passa a ser o estoque atual
            // O fluxo já enviado é mantido — apenas o teto é ajustado
            int novaCapacidade = a.getFluxo() + estoqueAtual;
            a.setCapacidade(novaCapacidade);
        }
    }

    /**
     * Devolve os recursos alocados aos rastreadores quando uma ocorrência é encerrada.
     *
     * @param resultado resultado da alocação da ocorrência encerrada
     * @param rastreadores lista de rastreadores para restaurar disponibilidade
     * @param tipoRecurso tipo de recurso a ser devolvido
     */
    public void devolverRecursos(ResultadoAlocacao resultado, List<Rastreadores> rastreadores, String tipoRecurso) {
        Map<Long, Rastreadores> rastreadorPorId = new HashMap<>();
        for (Rastreadores r : rastreadores)
            rastreadorPorId.put(r.getId(), r);

        for (Map.Entry<Long, Map<Long, Integer>> entryRastreador : resultado.getAlocacoes().entrySet()) {
            Long rastreadorId = entryRastreador.getKey();
            Rastreadores r = rastreadorPorId.get(rastreadorId);
            if (r == null) continue;

            int totalAlocado = entryRastreador.getValue().values()
                    .stream().mapToInt(Integer::intValue).sum();

            r.devolverRecurso(tipoRecurso, totalAlocado);
        }
    }
}
