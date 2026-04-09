package grafo2;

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
    public void construirGrafo_OrigemCriadaComOfertaNegativa() {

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

        No origem = g.getNosOrigem().get(0);

        // No Network Simplex, nos de origem representam oferta
        // Por isso a demanda deve ser negativa
        assertTrue(origem.getDemanda() < 0);
    }

    @Test
    public void construirGrafo_DestinoCriadoComDemandaPositiva() {

        Cluster c1 = criarCluster(1L, 1L, "Helicóptero", -21.79, -48.17);

        UnidadeProdutiva up = criarUP(10L, "UP01", -21.79, -48.17);

        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                10L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.79, -48.17, up
        );

        oc.adicionarRecurso("Helicóptero", 2);

        ConstrutorGrafo construtor = new ConstrutorGrafo();

        Grafo g = construtor.construirGrafoIndividual(
                List.of(c1),
                List.of(oc),
                "Helicóptero"
        );

        No destino = g.getNosDestino().get(0);

        // No de destino representa uma ocorrencia com necessidade de recurso
        // Por isso a demanda deve ser positiva
        assertTrue(destino.getDemanda() > 0);
    }

    @Test
    public void construirGrafo_ClusterDentroDoRaio_GeraAresta() {

        // Cluster e UP no mesmo ponto — distancia 0 km, dentro de qualquer raio
        // Tipo identico nos dois lados: "Avião"
        Cluster c1 = criarCluster(1L, 1L, "Avião", -21.79, -48.17);

        UnidadeProdutiva up = criarUP(10L, "UP01", -21.79, -48.17);

        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                10L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.79, -48.17, up
        );

        oc.adicionarRecurso("Avião", 1);

        Map<String, Double> dist = new HashMap<>();
        dist.put("aereo", 100.0); // raio de 100 km — distancia 0 km esta dentro

        ConstrutorGrafo construtor = new ConstrutorGrafo();

        Grafo g = construtor.construirGrafoIndividual(
                List.of(c1),
                List.of(oc),
                "Avião",
                dist
        );

        No origem = g.getNosOrigem().get(0);

        assertEquals(1, origem.getArestas().size());
    }

    @Test
    public void construirGrafo_ClusterForaDoRaio_NaoGeraAresta() {

        // Cluster em SP (~874 km de Brasilia) — fora do raio de 500 km
        // IDs distintos para evitar colisao entre origem e destino
        Cluster c1 = criarCluster(1L, 1L, "Avião", -23.55, -46.63);

        UnidadeProdutiva up = criarUP(10L, "UP01", -15.78, -47.92);

        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                10L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -15.78, -47.92, up
        );

        oc.adicionarRecurso("Avião", 1);

        Map<String, Double> dist = new HashMap<>();
        dist.put("aereo", 500.0); // SP a 874 km — fora do raio

        ConstrutorGrafo construtor = new ConstrutorGrafo();

        Grafo g = construtor.construirGrafoIndividual(
                List.of(c1),
                List.of(oc),
                "Avião",
                dist
        );

        No origem = g.getNosOrigem().get(0);

        // o no de origem entra no grafo, mas nao deve gerar aresta
        // porque a distancia ficou acima do limite permitido
        assertTrue(origem.getArestas().isEmpty());
    }

    @Test
    public void construirGrafo_QuandoOfertaMaiorQueDemanda_CriaNoArtificial() {

        // Dois clusters com o mesmo tipo de recurso e apenas uma ocorrencia com demanda 1
        // Assim, a oferta total fica maior que a demanda total
        Cluster c1 = criarCluster(1L, 1L, "Helicóptero", -21.79, -48.17);
        Cluster c2 = criarCluster(2L, 2L, "Helicóptero", -21.80, -48.18);

        UnidadeProdutiva up = criarUP(10L, "UP01", -21.79, -48.17);

        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                10L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.79, -48.17, up
        );

        oc.adicionarRecurso("Helicóptero", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();

        Grafo g = construtor.construirGrafoIndividual(
                List.of(c1, c2),
                List.of(oc),
                "Helicóptero"
        );

        boolean temArtificial = false;

        for (No n : g.getTodosNos()) {
            if (n.isArtificial()) {
                temArtificial = true;
                break;
            }
        }

        assertTrue(temArtificial);
    }
}
