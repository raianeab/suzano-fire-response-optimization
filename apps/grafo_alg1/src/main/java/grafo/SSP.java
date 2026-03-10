package grafo;

<<<<<<< Updated upstream
import java.util.List;

public class SSP {

    private Dijkstra dijkstra;

    public SSP() {
        this.dijkstra = new Dijkstra();
    }

    public ResultadoAlocacao executar(Grafo g) {
        ResultadoAlocacao resultado = new ResultadoAlocacao();

        while (g.temDemandaInsatisfeita()) {
            boolean enviouFluxo = false;

            for (No destino : g.getNosDestino()) {
                if (destino.getDemanda() <= 0) continue;

                List<Aresta> caminho = dijkstra.menorCaminho(g, destino.getId());
                if (caminho == null) continue;

                int gargalo = calcularGargalo(caminho);
                if (gargalo <= 0) continue;

                // limita pelo que o destino ainda precisa
                int fluxo = Math.min(gargalo, destino.getDemanda());

                enviarFluxo(caminho, fluxo, destino, resultado);
                enviouFluxo = true;
            }

            // se não conseguiu enviar fluxo para nenhum destino, para
            if (!enviouFluxo) break;
        }

        return resultado;
    }

    private int calcularGargalo(List<Aresta> caminho) {
        int gargalo = Integer.MAX_VALUE;
        for (Aresta aresta : caminho)
            gargalo = Math.min(gargalo, aresta.getCapacidadeResidual());
        return gargalo;
    }

    private void enviarFluxo(List<Aresta> caminho, int fluxo,
                             No destino, ResultadoAlocacao resultado) {
        for (Aresta aresta : caminho) {
            aresta.setFluxo(aresta.getFluxo() + fluxo);
            resultado.adicionarAlocacao(aresta.getRastreadorId(),
                    aresta.getUpId(), fluxo);
        }
        destino.setDemanda(destino.getDemanda() - fluxo);
    }
}
=======
    public class SSP {

    }
>>>>>>> Stashed changes
