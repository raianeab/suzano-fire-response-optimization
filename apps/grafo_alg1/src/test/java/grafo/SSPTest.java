package grafo;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SSPTest {

    @Test
    public void executar_DemandaSatisfeita_FluxoCorreto() {
        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoDestino(10L, 2);

        // r1 custo 0.8, capacidade 1
        g.adicionarAresta(1L, 10L, 0.8, 1);
        // r2 custo 0.2, capacidade 3
        g.adicionarAresta(2L, 10L, 0.2, 3);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g);

        // demanda era 2, r2 tem capacidade 3 e menor custo
        // deve alocar 2 de r2 para up 10
        assertEquals(2, resultado.getQuantidadeAlocada(2L, 10L));
    }

    @Test
    public void executar_CapacidadeInsuficiente_AlocaParcial() {
        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 3);

        // r1 tem capacidade só para 2
        g.adicionarAresta(1L, 10L, 0.5, 2);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g);

        // aloca só 2, demanda era 3
        assertEquals(2, resultado.getQuantidadeAlocada(1L, 10L));
    }

    @Test
    public void executar_DuasOcorrencias_AlocaAmbas() {
        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarNoDestino(20L, 1);

        g.adicionarAresta(1L, 10L, 0.3, 5);
        g.adicionarAresta(1L, 20L, 0.4, 5);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g);

        assertEquals(1, resultado.getQuantidadeAlocada(1L, 10L));
        assertEquals(1, resultado.getQuantidadeAlocada(1L, 20L));
    }
}
