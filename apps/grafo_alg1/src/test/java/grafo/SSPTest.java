package grafo;

import main.Rastreadores;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.assertEquals;

public class SSPTest {

    @Test
    public void executar_DemandaSatisfeita_FluxoCorreto() {
        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoDestino(10L, 2);
        g.adicionarAresta(1L, 10L, 0.8, 1);
        g.adicionarAresta(2L, 10L, 0.2, 3);
        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(), "Aviao");
        // r2 tem menor custo e capacidade suficiente — aloca tudo
        assertEquals(2, resultado.getQuantidadeAlocada(2L, 10L));
    }

    @Test
    public void executar_CapacidadeInsuficiente_AlocaParcial() {
        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 3);
        g.adicionarAresta(1L, 10L, 0.5, 2);
        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(), "Aviao");
        // capacidade 2, demanda 3 — aloca parcialmente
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
        ResultadoAlocacao resultado = ssp.executar(g, List.of(), "Aviao");
        assertEquals(1, resultado.getQuantidadeAlocada(1L, 10L));
        assertEquals(1, resultado.getQuantidadeAlocada(1L, 20L));
    }

    @Test
    public void executar_DuasOcorrencias_RastreadorMaisProximoAlocadoPrimeiro() {
        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarNoDestino(20L, 1);
        // r1 próximo de oc1, r2 próximo de oc2
        g.adicionarAresta(1L, 10L, 10.0, 5);
        g.adicionarAresta(1L, 20L, 90.0, 5);
        g.adicionarAresta(2L, 10L, 80.0, 5);
        g.adicionarAresta(2L, 20L, 15.0, 5);
        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(), "Aviao");
        assertEquals(1, resultado.getQuantidadeAlocada(1L, 10L));
        assertEquals(1, resultado.getQuantidadeAlocada(2L, 20L));
    }

    @Test
    public void executar_TresOcorrencias_EstoqueCompartilhadoEntreArestas() {
        // r1 tem capacidade total 2 — deve atender oc1 e oc2, não oc3
        Rastreadores r1 = new Rastreadores(1L, "R1", "Ativo", -20.0, -50.0);
        r1.adicionarRecurso("Aviao", 2);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarNoDestino(20L, 1);
        g.adicionarNoDestino(30L, 1);
        // todas as arestas com capacidade 2, mas estoque total é 2
        g.adicionarAresta(1L, 10L, 20.0, 2);
        g.adicionarAresta(1L, 20L, 50.0, 2);
        g.adicionarAresta(1L, 30L, 80.0, 2);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(r1), "Aviao");

        // estoque 2 compartilhado — atende oc1 e oc2, oc3 fica sem
        assertEquals(1, resultado.getQuantidadeAlocada(1L, 10L));
        assertEquals(1, resultado.getQuantidadeAlocada(1L, 20L));
        assertEquals(0, resultado.getQuantidadeAlocada(1L, 30L));
    }

    @Test
    public void executar_DemandaComplementada_DoisRastreadores() {
        // oc1 precisa de 5, r1 tem 3 e r2 tem 4 — r1 aloca 3, r2 completa com 2
        Rastreadores r1 = new Rastreadores(1L, "R1", "Ativo", -20.0, -50.0);
        Rastreadores r2 = new Rastreadores(2L, "R2", "Ativo", -21.0, -51.0);
        r1.adicionarRecurso("Aviao", 3);
        r2.adicionarRecurso("Aviao", 4);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoDestino(10L, 5);
        // r1 mais próximo
        g.adicionarAresta(1L, 10L, 10.0, 3);
        g.adicionarAresta(2L, 10L, 30.0, 4);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(r1, r2), "Aviao");

        // r1 aloca 3 (tudo que tem), r2 completa com 2
        assertEquals(3, resultado.getQuantidadeAlocada(1L, 10L));
        assertEquals(2, resultado.getQuantidadeAlocada(2L, 10L));
        assertEquals(0, r1.getDisponibilidade("Aviao"));
        assertEquals(2, r2.getDisponibilidade("Aviao"));
    }

    @Test
    public void executar_CincoOcorrenciasSimultaneas_TresRastreadores() {
        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoOrigem(3L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarNoDestino(20L, 1);
        g.adicionarNoDestino(30L, 1);
        g.adicionarNoDestino(40L, 1);
        g.adicionarNoDestino(50L, 1);
        // r1 próximo de oc1 e oc2
        g.adicionarAresta(1L, 10L, 10.0, 2);
        g.adicionarAresta(1L, 20L, 15.0, 2);
        g.adicionarAresta(1L, 30L, 80.0, 2);
        g.adicionarAresta(1L, 40L, 90.0, 2);
        g.adicionarAresta(1L, 50L, 95.0, 2);
        // r2 próximo de oc3 e oc4
        g.adicionarAresta(2L, 10L, 70.0, 2);
        g.adicionarAresta(2L, 20L, 75.0, 2);
        g.adicionarAresta(2L, 30L, 12.0, 2);
        g.adicionarAresta(2L, 40L, 18.0, 2);
        g.adicionarAresta(2L, 50L, 88.0, 2);
        // r3 próximo de oc5
        g.adicionarAresta(3L, 10L, 85.0, 2);
        g.adicionarAresta(3L, 20L, 90.0, 2);
        g.adicionarAresta(3L, 30L, 77.0, 2);
        g.adicionarAresta(3L, 40L, 82.0, 2);
        g.adicionarAresta(3L, 50L, 11.0, 2);
        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(), "Aviao");
        assertEquals(1, resultado.getQuantidadeAlocada(1L, 10L));
        assertEquals(1, resultado.getQuantidadeAlocada(1L, 20L));
        assertEquals(1, resultado.getQuantidadeAlocada(2L, 30L));
        assertEquals(1, resultado.getQuantidadeAlocada(2L, 40L));
        assertEquals(1, resultado.getQuantidadeAlocada(3L, 50L));
    }

    @Test
    public void executar_SeisOcorrencias_CapacidadeEsgotadaParcialmente() {
        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoDestino(10L, 2);
        g.adicionarNoDestino(20L, 2);
        g.adicionarNoDestino(30L, 2);
        g.adicionarNoDestino(40L, 2);
        g.adicionarNoDestino(50L, 2);
        g.adicionarNoDestino(60L, 2);
        // r1 capacidade 4 total — atende oc1 e oc2
        g.adicionarAresta(1L, 10L, 5.0,  4);
        g.adicionarAresta(1L, 20L, 10.0, 4);
        g.adicionarAresta(1L, 30L, 50.0, 4);
        g.adicionarAresta(1L, 40L, 60.0, 4);
        g.adicionarAresta(1L, 50L, 70.0, 4);
        g.adicionarAresta(1L, 60L, 80.0, 4);
        // r2 capacidade 4 total — atende oc3 e oc4
        g.adicionarAresta(2L, 10L, 55.0, 4);
        g.adicionarAresta(2L, 20L, 60.0, 4);
        g.adicionarAresta(2L, 30L, 8.0,  4);
        g.adicionarAresta(2L, 40L, 12.0, 4);
        g.adicionarAresta(2L, 50L, 65.0, 4);
        g.adicionarAresta(2L, 60L, 70.0, 4);

        Rastreadores r1 = new Rastreadores(1L, "R1", "Ativo", -20.0, -50.0);
        Rastreadores r2 = new Rastreadores(2L, "R2", "Ativo", -21.0, -51.0);
        r1.adicionarRecurso("Veiculo4x4", 4);
        r2.adicionarRecurso("Veiculo4x4", 4);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(r1, r2), "Veiculo4x4");

        assertEquals(2, resultado.getQuantidadeAlocada(1L, 10L));
        assertEquals(2, resultado.getQuantidadeAlocada(1L, 20L));
        assertEquals(2, resultado.getQuantidadeAlocada(2L, 30L));
        assertEquals(2, resultado.getQuantidadeAlocada(2L, 40L));
        assertEquals(0, resultado.getQuantidadeAlocada(1L, 50L));
        assertEquals(0, resultado.getQuantidadeAlocada(2L, 50L));
        assertEquals(0, resultado.getQuantidadeAlocada(1L, 60L));
        assertEquals(0, resultado.getQuantidadeAlocada(2L, 60L));
    }

    @Test
    public void devolverRecursos_OcorrenciaEncerrada_RecursosVoltam() {
        Rastreadores r = new Rastreadores(1L, "Rastreador Teste", "Ativo", -20.0, -50.0);
        r.adicionarRecurso("Aviao", 3);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 2);
        g.adicionarAresta(1L, 10L, 100.0, 3);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(r), "Aviao");

        assertEquals(1, r.getDisponibilidade("Aviao"));

        ssp.devolverRecursos(resultado, List.of(r), "Aviao");

        assertEquals(3, r.getDisponibilidade("Aviao"));
    }

    @Test
    public void executar_TresRastreadores_SoReduzQuemFoiAlocado() {
        Rastreadores r1 = new Rastreadores(1L, "R1", "Ativo", -20.0, -50.0);
        Rastreadores r2 = new Rastreadores(2L, "R2", "Ativo", -21.0, -51.0);
        Rastreadores r3 = new Rastreadores(3L, "R3", "Ativo", -22.0, -52.0);
        r1.adicionarRecurso("Aviao", 5);
        r2.adicionarRecurso("Aviao", 5);
        r3.adicionarRecurso("Aviao", 5);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoOrigem(3L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarNoDestino(20L, 1);
        // r1 próximo de oc1, r2 próximo de oc2, r3 longe de tudo
        g.adicionarAresta(1L, 10L, 10.0, 5);
        g.adicionarAresta(1L, 20L, 90.0, 5);
        g.adicionarAresta(2L, 10L, 80.0, 5);
        g.adicionarAresta(2L, 20L, 15.0, 5);
        g.adicionarAresta(3L, 10L, 95.0, 5);
        g.adicionarAresta(3L, 20L, 95.0, 5);

        SSP ssp = new SSP();
        ssp.executar(g, List.of(r1, r2, r3), "Aviao");

        assertEquals(4, r1.getDisponibilidade("Aviao"));
        assertEquals(4, r2.getDisponibilidade("Aviao"));
        assertEquals(5, r3.getDisponibilidade("Aviao")); // não alocado
    }
}
