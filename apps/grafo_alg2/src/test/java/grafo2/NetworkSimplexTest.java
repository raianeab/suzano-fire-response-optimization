package grafo2;

import dominio.*;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class NetworkSimplexTest {

    private UnidadeProdutiva criarUP(long id, String codigo, double lat, double lon) {
        BaseOperacional base = new BaseOperacional("Base1", "Ativo");
        NucleoOperacional nucleo = new NucleoOperacional("N1", "Ativo", base);
        FazendaOperacional fazenda = new FazendaOperacional("F1", "Ativa", nucleo);
        return new UnidadeProdutiva(id, codigo, 350.0, lat, lon, fazenda);
    }

    private Cluster criarCluster(long clusterId, long rastreadorId,
                                 String tipo, double lat, double lon) {
        Rastreadores r = new Rastreadores(rastreadorId, "R" + rastreadorId, lat, lon, tipo);
        Cluster c = new Cluster(clusterId);
        c.adicionarRastreador(r);
        return c;
    }

    @Test
    public void resolver_CasoSimplesRetornaResultado() {

        // Cluster e ocorrencia no mesmo ponto — deve existir aresta real viavel
        Cluster c1 = criarCluster(1L, 1L, "Helicóptero", -21.79, -48.17);

        UnidadeProdutiva up = criarUP(10L, "UP01", -21.79, -48.17);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                10L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.79, -48.17, up
        );
        oc.adicionarRecurso("Helicóptero", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo g = construtor.construirGrafoIndividual(
                List.of(c1),
                List.of(oc),
                "Helicóptero"
        );

        NetworkSimplex ns = new NetworkSimplex(g);
        ResultadoNetworkSimplex resultado = ns.resolver();

        assertNotNull(resultado);
    }

    @Test
    public void resolver_CasoSimplesRetornaTipoRecursoCorreto() {

        // O resultado deve manter o mesmo tipo de recurso do grafo processado
        Cluster c1 = criarCluster(1L, 1L, "Helicóptero", -21.79, -48.17);

        UnidadeProdutiva up = criarUP(10L, "UP01", -21.79, -48.17);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                10L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.79, -48.17, up
        );
        oc.adicionarRecurso("Helicóptero", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo g = construtor.construirGrafoIndividual(
                List.of(c1),
                List.of(oc),
                "Helicóptero"
        );

        NetworkSimplex ns = new NetworkSimplex(g);
        ResultadoNetworkSimplex resultado = ns.resolver();

        assertEquals("Helicóptero", resultado.getTipoRecurso());
    }

    @Test
    public void resolver_CasoSimplesRetornaStatusOtimo() {

        // Caso simples com uma origem e uma demanda atendivel
        // Pela implementacao atual, o algoritmo deve retornar OTIMO
        Cluster c1 = criarCluster(1L, 1L, "Helicóptero", -21.79, -48.17);

        UnidadeProdutiva up = criarUP(10L, "UP01", -21.79, -48.17);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                10L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.79, -48.17, up
        );
        oc.adicionarRecurso("Helicóptero", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo g = construtor.construirGrafoIndividual(
                List.of(c1),
                List.of(oc),
                "Helicóptero"
        );

        NetworkSimplex ns = new NetworkSimplex(g);
        ResultadoNetworkSimplex resultado = ns.resolver();

        assertEquals(ResultadoNetworkSimplex.Status.OTIMO, resultado.getStatus());
        assertTrue(resultado.isOtimo());
    }

    @Test
    public void resolver_CasoSimplesGeraAlocacaoReal() {

        // Como existe aresta real viavel entre origem e destino,
        // o resultado deve registrar alguma alocacao no mapa final
        Cluster c1 = criarCluster(1L, 1L, "Helicóptero", -21.79, -48.17);

        UnidadeProdutiva up = criarUP(10L, "UP01", -21.79, -48.17);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                10L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.79, -48.17, up
        );
        oc.adicionarRecurso("Helicóptero", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo g = construtor.construirGrafoIndividual(
                List.of(c1),
                List.of(oc),
                "Helicóptero"
        );

        NetworkSimplex ns = new NetworkSimplex(g);
        ResultadoNetworkSimplex resultado = ns.resolver();

        assertFalse(resultado.getAlocacao().isEmpty());
    }

    @Test
    public void resolver_SemArestaRealApresentaDeficit() {

        // Cluster em SP e ocorrencia em Brasilia — fora do raio de 500 km
        // Sem aresta real, a solucao fica dependente da estrutura artificial
        Cluster c1 = criarCluster(1L, 1L, "Avião", -23.5505, -46.6333);

        UnidadeProdutiva up = criarUP(100L, "UP01", -15.7801, -47.9292);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                100L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -15.7801, -47.9292, up
        );
        oc.adicionarRecurso("Avião", 1);

        Map<String, Double> distanciaMaxima = new HashMap<>();
        distanciaMaxima.put("aereo", 500.0); // SP a ~874 km — fora do raio

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo g = construtor.construirGrafoIndividual(
                List.of(c1),
                List.of(oc),
                "Avião",
                distanciaMaxima
        );

        NetworkSimplex ns = new NetworkSimplex(g);
        ResultadoNetworkSimplex resultado = ns.resolver();

        assertTrue(resultado.getDeficit() > 0);
    }
}
