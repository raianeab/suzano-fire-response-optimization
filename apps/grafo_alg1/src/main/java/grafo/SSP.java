package grafo;

public class SSP {

    private final Dijkstra dijkstra;

    public SSP() {
        this.dijkstra = new Dijkstra();
    }

    public ResultadoAlocacao executar(Grafo g) {
        ResultadoAlocacao resultado = new ResultadoAlocacao();

        while (g.temDemandaInsatisfeita()) {
            boolean enviouFluxo = false;

            for (No destino : g.getNosDestino()) {
                if (destino.getDemanda() <= 0) continue;

                Aresta aresta = dijkstra.menorCaminho(g, destino.getId());
                if (aresta == null) continue;
                if (aresta.getCapacidadeResidual() <= 0) continue;

                int fluxo = Math.min(aresta.getCapacidadeResidual(), destino.getDemanda());

                aresta.setFluxo(aresta.getFluxo() + fluxo);
                destino.setDemanda(destino.getDemanda() - fluxo);
                resultado.adicionarAlocacao(aresta.getRastreadorId(), aresta.getUpId(), fluxo);
                resultado.registrarDistancia(aresta.getRastreadorId(), aresta.getUpId(), aresta.getCustoLogistico());

                enviouFluxo = true;
            }

            if (!enviouFluxo) break;
        }

        return resultado;
    }
}
