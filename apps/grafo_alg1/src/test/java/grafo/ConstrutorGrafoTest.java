package grafo;

import main.*;
import org.junit.Test;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.Assert.*;

public class ConstrutorGrafoTest {

    @Test
    public void construirGrafos_DoisRecursos_DoisGrafos() {
        // rastreadores
        Rastreadores r1 = new Rastreadores(1L, "R1", "Ativo", -21.7945, -48.1759);
        r1.adicionarRecurso("Helicoptero", 2);

        Rastreadores r2 = new Rastreadores(2L, "R2", "Ativo", -21.8500, -48.2000);

        List<Rastreadores> rastreadores = Arrays.asList(r1, r2);

        // hierarquia
        BaseOperacional base = new BaseOperacional("Base1", "Ativo");
        NucleoOperacional nucleo = new NucleoOperacional("N1", "Ativo", base);
        FazendaOperacional fazenda = new FazendaOperacional("F1", "Ativa", nucleo);
        UnidadeProdutiva up = new UnidadeProdutiva(1L, "UP01", 350.0, -21.7945, -48.1759, fazenda);

        // ocorrência
        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                1L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.7945, -48.1759, up
        );
        oc.adicionarRecurso("Veiculo4x4", 2);
        oc.adicionarRecurso("Helicoptero", 1);

        List<OcorrenciaIncendio> ocorrencias = Arrays.asList(oc);
        //List<RotaAcesso> rotas = Collections.emptyList();

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        List<Grafo> grafos = construtor.construirGrafos(rastreadores, ocorrencias);

        assertEquals(2, grafos.size());
    }

    @Test
    public void construirGrafo_RastreadorSemRecurso_NaoAdicionadoComoOrigem() {
        Rastreadores r1 = new Rastreadores(1L, "R1", "Ativo", -21.7945, -48.1759);
        r1.adicionarRecurso("Helicoptero", 3);

        Rastreadores r2 = new Rastreadores(2L, "R2", "Ativo", -21.8500, -48.2000);

        List<Rastreadores> rastreadores = Arrays.asList(r1, r2);

        BaseOperacional base = new BaseOperacional("Base1", "Ativo");
        NucleoOperacional nucleo = new NucleoOperacional("N1", "Ativo", base);
        FazendaOperacional fazenda = new FazendaOperacional("F1", "Ativa", nucleo);
        UnidadeProdutiva up = new UnidadeProdutiva(1L, "UP01", 350.0, -21.7945, -48.1759, fazenda);

        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                1L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.7945, -48.1759, up
        );
        oc.adicionarRecurso("Helicoptero", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();
        List<Grafo> grafos = construtor.construirGrafos(
                rastreadores, Arrays.asList(oc));

        // só r1 tem Helicoptero, grafo deve ter 1 nó de origem
        assertEquals(1, grafos.get(0).getNosOrigem().size());
    }
}
