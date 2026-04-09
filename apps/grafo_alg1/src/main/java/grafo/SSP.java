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
 * A cada iteração, o SSP seleciona a aresta de menor custo logístico
 * em todo o grafo (entre todos os pares cluster-UP com capacidade e
 * demanda disponíveis) e envia o máximo possível por aquela aresta.
 * Isso garante que cada augmentação usa o caminho globalmente mais
 * barato, evitando a armadilha gulosa de otimizar destino a destino.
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

            // Busca a aresta de menor custo global entre todos os pares
            // (cluster, UP) com capacidade residual e demanda pendente
            Aresta aresta = dijkstra.menorCaminho(g);
            if (aresta == null)
                break;

            No destino = g.getNoPorId(aresta.getUpId());
            if (destino == null)
                break;

            Cluster cluster = clusterPorId.get(aresta.getRastreadorId());
            if (cluster == null)
                break;

            // Pega um rastreador representativo do cluster para o output
            Rastreadores representante = cluster.getRastreadores().stream()
                    .filter(r -> r.isDisponivel() && r.atendeRecurso(tipoRecurso))
                    .findFirst()
                    .orElse(null);
            if (representante == null)
                break;

            // Fluxo em bloco: envia o máximo possível entre
            // capacidade residual do cluster e demanda restante da UP
            int fluxo = Math.min(aresta.getCapacidadeResidual(), destino.getDemanda());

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

            resultado.adicionarAlocacao(cluster.getId(), destino.getId(), fluxo);
            resultado.registrarDistancia(cluster.getId(), destino.getId(),
                    aresta.getDistanciaReal());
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
     *
     * @param resultado resultado da alocação encerrada
     * @param clusters lista de clusters
     */
    public void liberarRastreadores(ResultadoAlocacao resultado, List<Cluster> clusters) {
        Set<Long> clusterIds = resultado.getAlocacoes().keySet();
        for (Cluster c : clusters)
            if (clusterIds.contains(c.getId()))
                c.getRastreadores().forEach(r -> { if (!r.isDisponivel()) r.liberar(); });
    }
}
