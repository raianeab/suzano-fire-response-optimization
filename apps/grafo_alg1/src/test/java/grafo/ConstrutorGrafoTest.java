package grafo;

import dominio.*;
import org.junit.Test;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.Assert.*;

public class ConstrutorGrafoTest {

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
    public void construirGrafos_DoisRecursos_DoisGrafos() {
        Cluster c1 = criarCluster(1L, 1L, "Helicóptero", -21.7945, -48.1759);

        UnidadeProdutiva up = criarUP(1L, "UP01", -21.7945, -48.1759);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                1L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.7945, -48.1759, up
        );
        oc.adicionarRecurso("Veiculo4x4", 2);
        oc.adicionarRecurso("Helicóptero", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        List<Grafo> grafos = construtor.construirGrafos(List.of(c1), List.of(oc));

        assertEquals(2, grafos.size());
    }

    @Test
    public void construirGrafo_ClusterSemRecurso_NaoAdicionadoComoOrigem() {
        Cluster c1 = criarCluster(1L, 1L, "Helicóptero", -21.7945, -48.1759);
        Cluster c2 = criarCluster(2L, 2L, "Veiculo4x4", -21.8500, -48.2000);

        UnidadeProdutiva up = criarUP(1L, "UP01", -21.7945, -48.1759);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                1L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.7945, -48.1759, up
        );
        oc.adicionarRecurso("Helicóptero", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo grafo = construtor.construirGrafoIndividual(
                List.of(c1, c2), List.of(oc), "Helicóptero");

        assertEquals(1, grafo.getNosOrigem().size());
    }

    @Test
    public void construirGrafo_ClusterIndisponivel_NaoAdicionadoComoOrigem() {
        Rastreadores r = new Rastreadores(1L, "R1", -21.7945, -48.1759, "Avião");
        r.alocar();
        Cluster c1 = new Cluster(1L);
        c1.adicionarRastreador(r);

        UnidadeProdutiva up = criarUP(1L, "UP01", -21.7945, -48.1759);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                1L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.7945, -48.1759, up
        );
        oc.adicionarRecurso("Avião", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo grafo = construtor.construirGrafoIndividual(
                List.of(c1), List.of(oc), "Avião");

        assertEquals(0, grafo.getNosOrigem().size());
    }

    @Test
    public void construirGrafo_ClusterDentroDoRaio_GeraAresta() {
        // Cluster e UP no mesmo ponto — distancia 0 km, dentro de qualquer raio
        // Tipo identico nos dois lados: "Avião"
        Cluster c1 = criarCluster(1L, 1L, "Avião", -21.7945, -48.1759);

        UnidadeProdutiva up = criarUP(100L, "UP01", -21.7945, -48.1759);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                100L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.7945, -48.1759, up
        );
        oc.adicionarRecurso("Avião", 1);

        Map<String, Double> distanciaMaxima = new HashMap<>();
        distanciaMaxima.put("aereo", 100.0); // raio de 100 km — distancia 0 km esta dentro

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo grafo = construtor.construirGrafoIndividual(
                List.of(c1), List.of(oc), "Avião", distanciaMaxima);

        assertEquals(1, grafo.getNosOrigem().size());
        assertEquals(1, grafo.getNosOrigem().get(0).getArestas().size());
    }

    @Test
    public void construirGrafo_ClusterForaDoRaio_NaoGeraAresta() {
        // Cluster em SP (~874 km de Brasilia) — fora do raio de 500 km
        // IDs distintos para evitar colisao no nosporId do grafo
        Cluster c1 = criarCluster(1L, 1L, "Avião", -23.5505, -46.6333);

        UnidadeProdutiva up = criarUP(100L, "UP01", -15.7801, -47.9292);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                100L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -15.7801, -47.9292, up
        );
        oc.adicionarRecurso("Avião", 1);

        Map<String, Double> distanciaMaxima = new HashMap<>();
        distanciaMaxima.put("aereo", 500.0); // SP a 874 km — fora do raio

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo grafo = construtor.construirGrafoIndividual(
                List.of(c1), List.of(oc), "Avião", distanciaMaxima);

        // cluster entra como no de origem mas nao gera aresta
        boolean temAresta = grafo.getNosOrigem().stream()
                .anyMatch(no -> !no.getArestas().isEmpty());
        assertFalse(temAresta);
    }

    @Test
    public void construirGrafo_AereoComRaioMaior_ClusterAlocado() {
        // Mesmo par SP-Brasilia (~874 km)
        // Com raio aereo de 1000 km deve gerar aresta
        // IDs distintos para evitar colisao no nosporId do grafo
        Cluster c1 = criarCluster(1L, 1L, "Avião", -23.5505, -46.6333);

        UnidadeProdutiva up = criarUP(100L, "UP01", -15.7801, -47.9292);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                100L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -15.7801, -47.9292, up
        );
        oc.adicionarRecurso("Avião", 1);

        Map<String, Double> distanciaMaxima = new HashMap<>();
        distanciaMaxima.put("aereo", 1000.0); // SP a 874 km — dentro do raio de 1000 km

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo grafo = construtor.construirGrafoIndividual(
                List.of(c1), List.of(oc), "Avião", distanciaMaxima);

        assertEquals(1, grafo.getNosOrigem().size());
        assertEquals(1, grafo.getNosOrigem().get(0).getArestas().size());
    }
}
