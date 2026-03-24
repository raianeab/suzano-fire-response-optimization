package grafo;

import main.*;
import org.junit.Test;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.Assert.*;

public class ConstrutorGrafoTest {

    // Utilitário — cria hierarquia mínima para UnidadeProdutiva
    private UnidadeProdutiva criarUP(long id, String codigo, double lat, double lon) {
        BaseOperacional base = new BaseOperacional("Base1", "Ativo");
        NucleoOperacional nucleo = new NucleoOperacional("N1", "Ativo", base);
        FazendaOperacional fazenda = new FazendaOperacional("F1", "Ativa", nucleo);
        return new UnidadeProdutiva(id, codigo, 350.0, lat, lon, fazenda);
    }

    // Utilitário — cria cluster com um rastreador do tipo informado
    private Cluster criarCluster(long clusterId, long rastreadorId,
                                 String tipo, double lat, double lon) {
        Rastreadores r = new Rastreadores(rastreadorId, "R" + rastreadorId, lat, lon, tipo);
        Cluster c = new Cluster(clusterId);
        c.adicionarRastreador(r);
        return c;
    }

    @Test
    public void construirGrafos_DoisRecursos_DoisGrafos() {
        // Cluster com Helicóptero
        Cluster c1 = criarCluster(1L, 1L, "Helicoptero", -21.7945, -48.1759);

        UnidadeProdutiva up = criarUP(1L, "UP01", -21.7945, -48.1759);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                1L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.7945, -48.1759, up
        );
        oc.adicionarRecurso("Veiculo4x4", 2);
        oc.adicionarRecurso("Helicoptero", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        List<Grafo> grafos = construtor.construirGrafos(List.of(c1), List.of(oc));

        // dois tipos de recurso nas ocorrências — dois grafos
        assertEquals(2, grafos.size());
    }

    @Test
    public void construirGrafo_ClusterSemRecurso_NaoAdicionadoComoOrigem() {
        // C1 tem Helicoptero, C2 não tem nenhum recurso do tipo solicitado
        Cluster c1 = criarCluster(1L, 1L, "Helicoptero", -21.7945, -48.1759);
        Cluster c2 = criarCluster(2L, 2L, "Veiculo4x4", -21.8500, -48.2000);

        UnidadeProdutiva up = criarUP(1L, "UP01", -21.7945, -48.1759);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                1L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.7945, -48.1759, up
        );
        oc.adicionarRecurso("Helicoptero", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo grafo = construtor.construirGrafoIndividual(List.of(c1, c2), List.of(oc), "Helicoptero");

        // só C1 tem Helicoptero — grafo deve ter 1 nó de origem
        assertEquals(1, grafo.getNosOrigem().size());
    }

    @Test
    public void construirGrafo_ClusterIndisponivel_NaoAdicionadoComoOrigem() {
        // Rastreador já alocado — cluster não deve entrar no grafo
        Rastreadores r = new Rastreadores(1L, "R1", -21.7945, -48.1759, "Aviao");
        r.alocar(); // marca como indisponível
        Cluster c1 = new Cluster(1L);
        c1.adicionarRastreador(r);

        UnidadeProdutiva up = criarUP(1L, "UP01", -21.7945, -48.1759);
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                1L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.7945, -48.1759, up
        );
        oc.adicionarRecurso("Aviao", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        Grafo grafo = construtor.construirGrafoIndividual(List.of(c1), List.of(oc), "Aviao");

        // rastreador indisponível — cluster não deve ser nó de origem
        assertEquals(0, grafo.getNosOrigem().size());
    }
}
