package grafo;

import org.junit.Test;

import static org.junit.Assert.*;

public class DijkstraTest {

    @Test
    public void menorCaminho_DoisRastreadores_RetornaMenorCusto() {
        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoDestino(10L, 2);

        // r1 tem custo maior
        g.adicionarAresta(1L, 10L, 0.8, 0.0, 3);
        // r2 tem custo menor
        g.adicionarAresta(2L, 10L, 0.2, 0.0, 3);

        Dijkstra dijkstra = new Dijkstra();
        Aresta melhor = dijkstra.menorCaminho(g, 10L);

        assertNotNull(melhor);
        assertEquals(2L, (long) melhor.getRastreadorId());
        assertEquals(0.2, melhor.getCustoLogistico(), 0.001);
    }

    @Test
    public void menorCaminho_SemCapacidadeResidual_RetornaNull() {
        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 2);

        // aresta sem capacidade residual
        g.adicionarAresta(1L, 10L, 0.5, 0.0, 0);

        Dijkstra dijkstra = new Dijkstra();
        Aresta melhor = dijkstra.menorCaminho(g, 10L);

        assertNull(melhor);
    }

    @Test
    public void menorCaminho_SemArestas_RetornaNull() {
        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 2);

        Dijkstra dijkstra = new Dijkstra();
        Aresta melhor = dijkstra.menorCaminho(g, 10L);

        assertNull(melhor);
    }
}
