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
 * Correção v1.1: o representante era buscado com r.isDisponivel(), fazendo
 * o SSP pular alocações quando todos os rastreadores já tinham sido marcados
 * na iteração anterior — mesmo com capacidade residual disponível na aresta.
 * O representante agora é buscado sem filtro de disponibilidade, pois é
 * usado apenas como identificador no output, não para controle de fluxo.
 *
 * @author G02
 */
public class SSP {

    private final Dijkstra dijkstra;

    public SSP() {
        this.dijkstra = new Dijkstra();
    }

    public ResultadoAlocacao executar(Grafo g, List<Cluster> clusters, String tipoRecurso) {
        ResultadoAlocacao resultado = new ResultadoAlocacao();

        Map<Long, Cluster> clusterPorId = new HashMap<>();
        for (Cluster c : clusters)
            clusterPorId.put(c.getId(), c);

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

                int fluxo = Math.min(aresta.getCapacidadeResidual(), destino.getDemanda());

                // Representante: qualquer rastreador do tipo no cluster,
                // sem filtro de disponibilidade — usado só como identificador
                // no output, não controla se o fluxo pode ser enviado.
                Rastreadores representante = cluster.getRastreadores().stream()
                        .filter(r -> r.atendeRecurso(tipoRecurso))
                        .findFirst()
                        .orElse(null);
                if (representante == null)
                    continue;

                aresta.setFluxo(aresta.getFluxo() + fluxo);
                destino.setDemanda(destino.getDemanda() - fluxo);

                // Marca rastreadores disponíveis do cluster para controle interno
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

                resultado.adicionarAlocacao(representante.getId(), destino.getId(), fluxo);
                resultado.registrarDistancia(representante.getId(), destino.getId(),
                        aresta.getCustoLogistico());

                enviouFluxo = true;
            }

            if (!enviouFluxo)
                break;
        }

        for (No destino : g.getNosDestino())
            if (destino.getDemanda() > 0)
                resultado.registrarDemandaNaoAtendida(destino.getId(), destino.getDemanda());

        return resultado;
    }

    private void sincronizarCapacidadeArestas(Grafo g, long clusterId, int disponibilidadeAtual) {
        No noOrigem = g.getNoPorId(clusterId);
        if (noOrigem == null) return;

        for (Aresta a : noOrigem.getArestas()) {
            int novaCapacidade = a.getFluxo() + disponibilidadeAtual;
            a.setCapacidade(novaCapacidade);
        }
    }

    public void liberarRastreadores(ResultadoAlocacao resultado, List<Cluster> clusters) {
        Set<Long> representanteIds = resultado.getAlocacoes().keySet();
        for (Cluster c : clusters)
            c.liberarRastreadores(representanteIds);
    }
}
