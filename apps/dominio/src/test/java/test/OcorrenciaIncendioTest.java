package test;

import dominio.BaseOperacional;
import dominio.FazendaOperacional;
import dominio.NucleoOperacional;
import dominio.OcorrenciaIncendio;
import dominio.UnidadeProdutiva;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class OcorrenciaIncendioTest {

    @Test
    public void createOcorrenciaIncendio_ValidInputs_CorrectValues() {
        BaseOperacional base = new BaseOperacional("Base Sul", "Ativo");
        NucleoOperacional nucleo = new NucleoOperacional("C1", "Núcleo Central", base);
        FazendaOperacional fazenda = new FazendaOperacional("Fazenda Leste", "Ativa", nucleo);
        UnidadeProdutiva unidade = new UnidadeProdutiva(1L, "C1JH01", 350.0, -21.7945, -48.1759, fazenda);
        LocalDateTime dataHoraDeteccao = LocalDateTime.of(2024, 2, 11, 14, 30);

        OcorrenciaIncendio ocorrencia = new OcorrenciaIncendio(
                1L, "Alta", "Florestal", "Ativo", dataHoraDeteccao,
                -21.7945, -48.1759, unidade
        );

        assertEquals("Alta", ocorrencia.getSeveridade());
        assertEquals("Florestal", ocorrencia.getTipoIncendio());
        assertEquals("Ativo", ocorrencia.getStatus());
        assertEquals(dataHoraDeteccao, ocorrencia.getDataHoraDeteccao());
        assertEquals(-21.7945, ocorrencia.getLatitude(), 0.0001);
        assertEquals(-48.1759, ocorrencia.getLongitude(), 0.0001);
        assertEquals(unidade, ocorrencia.getUnidadeProdutiva());
        assertEquals((Long) 1L, ocorrencia.getId());

        ocorrencia.setSeveridade("Baixa");
        ocorrencia.setTipoIncendio("Copa");
        ocorrencia.setStatus("Inativo");
        ocorrencia.setLatitude(-32.6345);
        ocorrencia.setLongitude(-63.9805);

        assertEquals("Baixa", ocorrencia.getSeveridade());
        assertEquals("Copa", ocorrencia.getTipoIncendio());
        assertEquals("Inativo", ocorrencia.getStatus());
        assertEquals(-32.6345, ocorrencia.getLatitude(), 0.0001);
        assertEquals(-63.9805, ocorrencia.getLongitude(), 0.0001);

        assertTrue(ocorrencia.registrarOcorrencia());
        assertEquals(30, ocorrencia.calcularTempoResposta());

        ocorrencia.adicionarRecurso("VeiculoTerrestre", 2);
        assertEquals(2, ocorrencia.getDemanda("VeiculoTerrestre"));
    }
}
