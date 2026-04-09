package grafo;

import dominio.Rastreadores;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Implementa o algoritmo Successive Shortest Path (SSP) para
 * alocação de recursos em um grafo logístico baseado em clusters.
 *
 * O algoritmo resolve um problema de Fluxo de Custo Mínimo onde:
 * - Nós de origem são clusters de rastreadores (formados pelo DBSCAN)
 * - Nós de destino são UPs com ocorrência ativa
 * - Arestas conectam clusters e UPs com custo = distância do centroide
 *   e capacidade = quantidade disponível do tipo no cluster
 *
 * O cluster é a unidade de alocação — equivalente ao rastreador no
 * modelo anterior. Em cada iteração, o SSP envia o máximo possível
 * entre a capacidade residual do cluster e a demanda restante da UP,
 * em vez de 1 unidade por vez. Se o cluster não cobre toda a demanda,
 * o próximo cluster mais próximo complementa na iteração seguinte.
 *
 * O output registra um rastreador representativo do cluster (o primeiro
 * disponível do tipo) como identificador da alocação, com a quantidade
 * total enviada por aquele cluster para aquela UP.
 */
public class SSP {

    private final Dijkstra dijkstra;

    /**
     * Cria uma instância do SSP com o algoritmo de Dijkstra interno.
     */
    public SSP() {
        this.dijkstra = new Dijkstra();
    }

    /**
     * Executa o algoritmo SSP no grafo fornecido.
     *
     * @param g grafo logístico com clusters como origens e UPs como destinos
     * @param clusters lista de clusters para consulta de rastreadores representativos
     * @param tipoRecurso tipo de recurso sendo alocado
     * @return resultado com alocações, status de atendimento e agregações
     */
    public ResultadoAlocacao executar(Grafo g, List<Cluster> clusters, String tipoRecurso) {
        ResultadoAlocacao resultado = new ResultadoAlocacao();

        Map<Long, Cluster> clusterPorId = new HashMap<>();
        for (Cluster c : clusters)
            clusterPorId.put(c.getId(), c);

        // Registra demanda original antes de alocar — necessário para
        // classificar o atendimento em OK, PARCIAL ou ALERTA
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

                // Fluxo em bloco: envia o máximo possível entre
                // capacidade residual do cluster e demanda restante da UP
                int fluxo = Math.min(aresta.getCapacidadeResidual(), destino.getDemanda());

                // Pega um rastreador representativo do cluster para o output
                // (qualquer um disponível do tipo — usado só como identificador)
                Rastreadores representante = cluster.getRastreadores().stream()
                        .filter(r -> r.isDisponivel() && r.atendeRecurso(tipoRecurso))
                        .findFirst()
                        .orElse(null);
                if (representante == null)
                    continue;

                aresta.setFluxo(aresta.getFluxo() + fluxo);
                destino.setDemanda(destino.getDemanda() - fluxo);

                // Marca os rastreadores alocados internamente no cluster
                // para controle de disponibilidade
                int marcados = 0;
                for (Rastreadores r : cluster.getRastreadores()) {
                    if (marcados >= fluxo) break;
                    if (r.isDisponivel() && r.atendeRecurso(tipoRecurso)) {
                        r.alocar();
                        marcados++;
                    }
                }

                sincronizarCapacidadeArestas(g, cluster.getId(),
                        cluster.getDisponibilidade(tipoRecurso));

                // Registra o representante com a quantidade total do bloco
                // Registra pelo ID do cluster — facilita comparação com NS
                resultado.adicionarAlocacao(cluster.getId(), destino.getId(), fluxo);
                resultado.registrarDistancia(cluster.getId(), destino.getId(),
                        aresta.getCustoLogistico());

                enviouFluxo = true;
            }

            if (!enviouFluxo)
                break;
        }

        // Registra demandas restantes para classificação
        for (No destino : g.getNosDestino())
            if (destino.getDemanda() > 0)
                resultado.registrarDemandaNaoAtendida(destino.getId(), destino.getDemanda());

        return resultado;
    }

    /**
     * Sincroniza a capacidade de todas as arestas de um cluster
     * com sua disponibilidade atual após uma alocação em bloco.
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
     * Identifica os clusters pelos IDs dos representantes registrados no resultado.
     *
     * @param resultado resultado da alocação encerrada
     * @param clusters lista de clusters
     */
    public void liberarRastreadores(ResultadoAlocacao resultado, List<Cluster> clusters) {
        // Alocações agora registradas por clusterId — libera diretamente pelo ID
        Set<Long> clusterIds = resultado.getAlocacoes().keySet();
        for (Cluster c : clusters)
            if (clusterIds.contains(c.getId()))
                c.getRastreadores().forEach(r -> { if (!r.isDisponivel()) r.liberar(); });
    }
}
