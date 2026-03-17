package grafo;

import main.Rastreadores;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Implementa o algoritmo Successive Shortest Path (SSP) para
 * alocação de recursos em um grafo logístico baseado em clusters.
 *
 * O algoritmo resolve um problema equivalente ao de
 * fluxo de custo mínimo (Minimum Cost Flow), onde:
 *
 * - Nós de origem representam clusters de rastreadores (formados pelo DBSCAN)
 * - Nós de destino representam unidades produtivas com demanda
 * - Arestas representam conexões logísticas com custo (distância do centroide)
 *   e capacidade (quantidade de rastreadores disponíveis do tipo no cluster)
 *
 * Antes de iniciar a alocação, registra a demanda original de cada ocorrência
 * para permitir classificação posterior em atendida, parcial ou não atendida.
 *
 * Após a execução, registra as demandas restantes não satisfeitas.
 */
public class SSP {

    private final Dijkstra dijkstra;

    public SSP() {
        this.dijkstra = new Dijkstra();
    }

    /**
     * Executa o algoritmo de alocação de recursos no grafo fornecido.
     *
     * @param g grafo logístico contendo origens (clusters), destinos e arestas
     * @param clusters lista de clusters para alocar rastreadores
     * @param tipoRecurso tipo de recurso sendo alocado neste grafo
     * @return objeto contendo o resultado final das alocações
     */
    public ResultadoAlocacao executar(Grafo g, List<Cluster> clusters, String tipoRecurso) {
        ResultadoAlocacao resultado = new ResultadoAlocacao();

        Map<Long, Cluster> clusterPorId = new HashMap<>();
        for (Cluster c : clusters)
            clusterPorId.put(c.getId(), c);

        // Registra demanda original de cada ocorrência antes de alocar
        // Necessário para classificar o atendimento após o SSP
        for (No destino : g.getNosDestino())
            resultado.registrarDemandaOriginal(destino.getId(), destino.getDemanda());

        while (g.temDemandaInsatisfeita()) {
            boolean enviouFluxo = false;

            for (No destino : g.getNosDestino()) {
                if (destino.getDemanda() <= 0)
                    continue;

                Aresta aresta = dijkstra.menorCaminho(g, destino.getId());
                if (aresta == null)
                    continue;
                if (aresta.getCapacidadeResidual() <= 0)
                    continue;

                Cluster cluster = clusterPorId.get(aresta.getRastreadorId());
                if (cluster == null)
                    continue;

                Rastreadores rastreadorAlocado = cluster.alocarRastreador(tipoRecurso);
                if (rastreadorAlocado == null)
                    continue;

                aresta.setFluxo(aresta.getFluxo() + 1);
                destino.setDemanda(destino.getDemanda() - 1);

                sincronizarCapacidadeArestas(g, cluster.getId(),
                        cluster.getDisponibilidade(tipoRecurso));

                resultado.adicionarAlocacao(rastreadorAlocado.getId(), destino.getId(), 1);
                resultado.registrarDistancia(rastreadorAlocado.getId(), destino.getId(),
                        aresta.getCustoLogistico());

                enviouFluxo = true;
            }

            if (!enviouFluxo)
                break;
        }

        // Registra demandas restantes para classificação do atendimento
        for (No destino : g.getNosDestino())
            if (destino.getDemanda() > 0)
                resultado.registrarDemandaNaoAtendida(destino.getId(), destino.getDemanda());

        return resultado;
    }

    /**
     * Sincroniza a capacidade de todas as arestas de um cluster
     * com sua disponibilidade atual.
     */
    private void sincronizarCapacidadeArestas(Grafo g, long clusterId, int disponibilidadeAtual) {
        No noOrigem = g.getNoPorId(clusterId);
        if (noOrigem == null) return;

        for (Aresta a : noOrigem.getArestas()) {
            int novaCapacidade = a.getFluxo() + disponibilidadeAtual;
            a.setCapacidade(novaCapacidade);
        }
    }

    /**
     * Libera os rastreadores alocados quando uma ocorrência é encerrada.
     *
     * @param resultado resultado da alocação da ocorrência encerrada
     * @param clusters lista de clusters para liberar rastreadores
     */
    public void liberarRastreadores(ResultadoAlocacao resultado, List<Cluster> clusters) {
        Set<Long> rastreadorIds = resultado.getAlocacoes().keySet();
        for (Cluster c : clusters)
            c.liberarRastreadores(rastreadorIds);
    }
}
