package grafo;

import java.util.List;

public class SSP {

    private final Dijkstra dijkstra;

    public SSP() {
        this.dijkstra = new Dijkstra();
    }

    public ResultadoAlocacao executar(Grafo g) {
        ResultadoAlocacao resultado = new ResultadoAlocacao();

        // Enquanto houver qualquer UP com demanda precisando de recursos
        while (g.temDemandaInsatisfeita()) {
            boolean enviouFluxoNestaRodada = false;

            // Percorre todos os nós de destino (UPs/Ocorrências) que precisam de recursos
            for (No destino : g.getNosDestino()) {
                if (destino.getDemanda() <= 0) continue;

                // Chama o SEU método Dijkstra.menorCaminho
                // Ele já começa a busca de todas as origens (Rastreadores) automaticamente
                List<Aresta> caminho = dijkstra.menorCaminho(g, destino.getId());

                if (caminho != null && !caminho.isEmpty()) {
                    int gargalo = calcularGargalo(caminho);

                    if (gargalo > 0) {
                        // O fluxo é o mínimo entre a capacidade do caminho e a demanda da UP
                        int fluxo = Math.min(gargalo, destino.getDemanda());

                        enviarFluxo(caminho, fluxo, destino, resultado);
                        enviouFluxoNestaRodada = true;
                    }
                }
            }

            // Se rodou todas as UPs e não encontrou caminho para nenhuma, encerra
            if (!enviouFluxoNestaRodada) break;
        }

        return resultado;
    }

    private int calcularGargalo(List<Aresta> caminho) {
        int gargalo = Integer.MAX_VALUE;
        for (Aresta aresta : caminho) {
            // Usa o método getCapacidadeResidual que você já tem na classe Aresta
            gargalo = Math.min(gargalo, aresta.getCapacidadeResidual());
        }
        return gargalo;
    }

    private void enviarFluxo(List<Aresta> caminho, int fluxo,
                             No destino, ResultadoAlocacao resultado) {
        for (Aresta aresta : caminho) {
            // Atualiza o fluxo na aresta
            aresta.setFluxo(aresta.getFluxo() + fluxo);

            if (aresta.getRastreadorId() > 0 && aresta.getUpId() > 0) {
                resultado.adicionarAlocacao(aresta.getRastreadorId(), aresta.getUpId(), fluxo);

                resultado.registrarDistancia(aresta.getRastreadorId(), aresta.getUpId(), aresta.getCustoLogistico());
            }
        }
        // Atualiza a demanda do nó destino no grafo
        destino.setDemanda(destino.getDemanda() - fluxo);
    }
}
