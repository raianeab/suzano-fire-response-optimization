package grafo;

import dominio.Rastreadores;
import org.junit.Test;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;

public class SSPTest {

    private Cluster criarCluster(long clusterId, long rastreadorId,
                                 String tipo, double lat, double lon) {
        Rastreadores r = new Rastreadores(rastreadorId, "R" + rastreadorId, lat, lon, tipo);
        Cluster c = new Cluster(clusterId);
        c.adicionarRastreador(r);
        return c;
    }

    // Soma total alocado por qualquer rastreador para uma UP
    private int totalAlocadoParaUP(ResultadoAlocacao resultado, long upId) {
        int total = 0;
        for (Map.Entry<Long, Map<Long, Integer>> e : resultado.getAlocacoes().entrySet())
            total += e.getValue().getOrDefault(upId, 0);
        return total;
    }

    @Test
    public void executar_DemandaSatisfeita_FluxoCorreto() {
        Cluster c1 = criarCluster(1L, 1L, "Aviao", -20.0, -50.0);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarAresta(1L, 10L, 100.0, 0.0, 1);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(c1), "Aviao");

        assertEquals(1, totalAlocadoParaUP(resultado, 10L));
    }

    @Test
    public void executar_CapacidadeInsuficiente_AlocaParcial() {
        // Cluster com 2 Aviões — demanda 3 — aloca apenas 2
        Rastreadores r1 = new Rastreadores(1L, "R1", -20.0, -50.0, "Aviao");
        Rastreadores r2 = new Rastreadores(2L, "R2", -20.1, -50.1, "Aviao");
        Cluster c1 = new Cluster(1L);
        c1.adicionarRastreador(r1);
        c1.adicionarRastreador(r2);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 3);
        g.adicionarAresta(1L, 10L, 50.0, 0.0, 2);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(c1), "Aviao");

        assertEquals(2, totalAlocadoParaUP(resultado, 10L));
    }

    @Test
    public void executar_DuasOcorrencias_AlocaAmbas() {
        // Cluster com 2 Aviões — duas ocorrências com demanda 1 cada
        Rastreadores r1 = new Rastreadores(1L, "R1", -20.0, -50.0, "Aviao");
        Rastreadores r2 = new Rastreadores(2L, "R2", -20.1, -50.1, "Aviao");
        Cluster c1 = new Cluster(1L);
        c1.adicionarRastreador(r1);
        c1.adicionarRastreador(r2);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarNoDestino(20L, 1);
        g.adicionarAresta(1L, 10L, 30.0, 0.0, 2);
        g.adicionarAresta(1L, 20L, 40.0, 0.0, 2);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(c1), "Aviao");

        assertEquals(1, totalAlocadoParaUP(resultado, 10L));
        assertEquals(1, totalAlocadoParaUP(resultado, 20L));
    }

    @Test
    public void executar_DoisClusters_MaisProximoAlocadoPrimeiro() {
        Cluster c1 = criarCluster(1L, 1L, "Aviao", -20.0, -50.0);
        Cluster c2 = criarCluster(2L, 2L, "Aviao", -21.0, -51.0);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarNoDestino(20L, 1);
        g.adicionarAresta(1L, 10L, 10.0, 0.0, 1);
        g.adicionarAresta(1L, 20L, 90.0, 0.0, 1);
        g.adicionarAresta(2L, 10L, 80.0, 0.0, 1);
        g.adicionarAresta(2L, 20L, 15.0, 0.0, 1);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(c1, c2), "Aviao");

        assertEquals(1, resultado.getQuantidadeAlocada(1L, 10L));
        assertEquals(1, resultado.getQuantidadeAlocada(2L, 20L));
    }

    @Test
    public void executar_TresOcorrencias_EstoqueCompartilhadoEntreArestas() {
        // Cluster com 2 Aviões — 3 ocorrências com demanda 1 cada
        // deve atender OC1 e OC2, OC3 fica sem
        Rastreadores r1 = new Rastreadores(1L, "R1", -20.0, -50.0, "Aviao");
        Rastreadores r2 = new Rastreadores(2L, "R2", -20.1, -50.1, "Aviao");
        Cluster c1 = new Cluster(1L);
        c1.adicionarRastreador(r1);
        c1.adicionarRastreador(r2);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarNoDestino(20L, 1);
        g.adicionarNoDestino(30L, 1);
        g.adicionarAresta(1L, 10L, 20.0, 0.0, 2);
        g.adicionarAresta(1L, 20L, 50.0, 0.0, 2);
        g.adicionarAresta(1L, 30L, 80.0, 0.0, 2);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(c1), "Aviao");

        assertEquals(1, totalAlocadoParaUP(resultado, 10L));
        assertEquals(1, totalAlocadoParaUP(resultado, 20L));
        assertEquals(0, totalAlocadoParaUP(resultado, 30L));
    }

    @Test
    public void executar_DemandaComplementada_DoisClusters() {
        // OC1 precisa de 3 — C1 tem 2, C2 tem 2 — C1 aloca 2, C2 completa com 1
        Rastreadores r1 = new Rastreadores(1L, "R1", -20.0, -50.0, "Aviao");
        Rastreadores r2 = new Rastreadores(2L, "R2", -20.1, -50.1, "Aviao");
        Cluster c1 = new Cluster(1L);
        c1.adicionarRastreador(r1);
        c1.adicionarRastreador(r2);

        Rastreadores r3 = new Rastreadores(3L, "R3", -21.0, -51.0, "Aviao");
        Rastreadores r4 = new Rastreadores(4L, "R4", -21.1, -51.1, "Aviao");
        Cluster c2 = new Cluster(2L);
        c2.adicionarRastreador(r3);
        c2.adicionarRastreador(r4);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoDestino(10L, 3);
        g.adicionarAresta(1L, 10L, 10.0, 0.0, 2);
        g.adicionarAresta(2L, 10L, 30.0, 0.0, 2);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(c1, c2), "Aviao");

        // Com fluxo em bloco: C1 envia 2 de uma vez (sua capacidade),
        // C2 complementa com 1. O SSP registra pelo ID do cluster (não do rastreador).
        // C1 tem cluster ID=1L, C2 tem cluster ID=2L.
        assertEquals(3, totalAlocadoParaUP(resultado, 10L));
        assertEquals(2, resultado.getQuantidadeAlocada(1L, 10L)); // C1 (cluster 1L) enviou 2
        assertEquals(1, resultado.getQuantidadeAlocada(2L, 10L)); // C2 (cluster 2L) complementou 1
    }

    @Test
    public void executar_CincoOcorrenciasSimultaneas_TresClusters() {
        Cluster c1 = criarCluster(1L, 1L, "Aviao", -20.0, -50.0);
        Cluster c2 = criarCluster(2L, 2L, "Aviao", -21.0, -51.0);
        Cluster c3 = criarCluster(3L, 3L, "Aviao", -22.0, -52.0);

        c1.adicionarRastreador(new Rastreadores(11L, "R11", -20.05, -50.05, "Aviao"));
        c2.adicionarRastreador(new Rastreadores(22L, "R22", -21.05, -51.05, "Aviao"));

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoOrigem(3L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarNoDestino(20L, 1);
        g.adicionarNoDestino(30L, 1);
        g.adicionarNoDestino(40L, 1);
        g.adicionarNoDestino(50L, 1);
        g.adicionarAresta(1L, 10L, 10.0, 0.0, 2);
        g.adicionarAresta(1L, 20L, 15.0, 0.0, 2);
        g.adicionarAresta(1L, 30L, 80.0, 0.0, 2);
        g.adicionarAresta(1L, 40L, 90.0, 0.0, 2);
        g.adicionarAresta(1L, 50L, 95.0, 0.0, 2);
        g.adicionarAresta(2L, 10L, 70.0, 0.0, 2);
        g.adicionarAresta(2L, 20L, 75.0, 0.0, 2);
        g.adicionarAresta(2L, 30L, 12.0, 0.0, 2);
        g.adicionarAresta(2L, 40L, 18.0, 0.0, 2);
        g.adicionarAresta(2L, 50L, 88.0, 0.0, 2);
        g.adicionarAresta(3L, 10L, 85.0, 0.0, 1);
        g.adicionarAresta(3L, 20L, 90.0, 0.0, 1);
        g.adicionarAresta(3L, 30L, 77.0, 0.0, 1);
        g.adicionarAresta(3L, 40L, 82.0, 0.0, 1);
        g.adicionarAresta(3L, 50L, 11.0, 0.0, 1);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(c1, c2, c3), "Aviao");

        assertEquals(1, totalAlocadoParaUP(resultado, 10L));
        assertEquals(1, totalAlocadoParaUP(resultado, 20L));
        assertEquals(1, totalAlocadoParaUP(resultado, 30L));
        assertEquals(1, totalAlocadoParaUP(resultado, 40L));
        assertEquals(1, totalAlocadoParaUP(resultado, 50L));
    }

    @Test
    public void executar_SeisOcorrencias_CapacidadeEsgotadaParcialmente() {
        // C1 com 2 rastreadores, C2 com 2 rastreadores
        // 6 ocorrências com demanda 1 cada — só 4 são atendidas
        Cluster c1 = criarCluster(1L, 1L, "Veiculo4x4", -20.0, -50.0);
        c1.adicionarRastreador(new Rastreadores(11L, "R11", -20.1, -50.1, "Veiculo4x4"));

        Cluster c2 = criarCluster(2L, 2L, "Veiculo4x4", -21.0, -51.0);
        c2.adicionarRastreador(new Rastreadores(22L, "R22", -21.1, -51.1, "Veiculo4x4"));

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarNoDestino(20L, 1);
        g.adicionarNoDestino(30L, 1);
        g.adicionarNoDestino(40L, 1);
        g.adicionarNoDestino(50L, 1);
        g.adicionarNoDestino(60L, 1);
        // C1 mais próximo de OC10 e OC20
        g.adicionarAresta(1L, 10L, 5.0,  0.0, 2);
        g.adicionarAresta(1L, 20L, 10.0, 0.0, 2);
        g.adicionarAresta(1L, 30L, 50.0, 0.0, 2);
        g.adicionarAresta(1L, 40L, 60.0, 0.0, 2);
        g.adicionarAresta(1L, 50L, 70.0, 0.0, 2);
        g.adicionarAresta(1L, 60L, 80.0, 0.0, 2);
        // C2 mais próximo de OC30 e OC40
        g.adicionarAresta(2L, 10L, 55.0, 0.0, 2);
        g.adicionarAresta(2L, 20L, 60.0, 0.0, 2);
        g.adicionarAresta(2L, 30L, 8.0,  0.0, 2);
        g.adicionarAresta(2L, 40L, 12.0, 0.0, 2);
        g.adicionarAresta(2L, 50L, 65.0, 0.0, 2);
        g.adicionarAresta(2L, 60L, 70.0, 0.0, 2);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(c1, c2), "Veiculo4x4");

        // C1 atende OC10 e OC20, C2 atende OC30 e OC40
        assertEquals(1, totalAlocadoParaUP(resultado, 10L));
        assertEquals(1, totalAlocadoParaUP(resultado, 20L));
        assertEquals(1, totalAlocadoParaUP(resultado, 30L));
        assertEquals(1, totalAlocadoParaUP(resultado, 40L));
        // OC50 e OC60 ficam sem recursos
        assertEquals(0, totalAlocadoParaUP(resultado, 50L));
        assertEquals(0, totalAlocadoParaUP(resultado, 60L));
    }

    @Test
    public void liberarRastreadores_OcorrenciaEncerrada_RastreadoresLiberados() {
        Rastreadores r = new Rastreadores(1L, "R1", -20.0, -50.0, "Aviao");
        Cluster c1 = new Cluster(1L);
        c1.adicionarRastreador(r);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarAresta(1L, 10L, 100.0, 0.0, 1);

        SSP ssp = new SSP();
        ResultadoAlocacao resultado = ssp.executar(g, List.of(c1), "Aviao");

        assertFalse(r.isDisponivel());

        ssp.liberarRastreadores(resultado, List.of(c1));

        assertTrue(r.isDisponivel());
    }

    @Test
    public void executar_TresClusters_SoReduzQuemFoiAlocado() {
        Cluster c1 = criarCluster(1L, 1L, "Aviao", -20.0, -50.0);
        Cluster c2 = criarCluster(2L, 2L, "Aviao", -21.0, -51.0);
        Cluster c3 = criarCluster(3L, 3L, "Aviao", -22.0, -52.0);

        Rastreadores r1 = c1.getRastreadores().get(0);
        Rastreadores r2 = c2.getRastreadores().get(0);
        Rastreadores r3 = c3.getRastreadores().get(0);

        Grafo g = new Grafo();
        g.adicionarNoOrigem(1L);
        g.adicionarNoOrigem(2L);
        g.adicionarNoOrigem(3L);
        g.adicionarNoDestino(10L, 1);
        g.adicionarNoDestino(20L, 1);
        g.adicionarAresta(1L, 10L, 10.0, 0.0, 1);
        g.adicionarAresta(1L, 20L, 90.0, 0.0, 1);
        g.adicionarAresta(2L, 10L, 80.0, 0.0, 1);
        g.adicionarAresta(2L, 20L, 15.0, 0.0, 1);
        g.adicionarAresta(3L, 10L, 95.0, 0.0, 1);
        g.adicionarAresta(3L, 20L, 95.0, 0.0, 1);

        SSP ssp = new SSP();
        ssp.executar(g, List.of(c1, c2, c3), "Aviao");

        assertFalse(r1.isDisponivel());
        assertFalse(r2.isDisponivel());
        assertTrue(r3.isDisponivel());
    }
}
