package test;

import main.OcorrenciaIncendio;
import main.UnidadeProdutiva;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class OcorrenciaIncendioTest {

    @Test
    public void createOcorrenciaIncendio_ValidInputs_CorrectValues() {
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva("C1JH01", 350.0);
        LocalDateTime dataHoraDeteccao = LocalDateTime.of(2024, 2, 11, 14, 30);

        // Criando entidade
        OcorrenciaIncendio ocorrencia = new OcorrenciaIncendio(
                "Alta", "Florestal", "Ativo", dataHoraDeteccao,
                -21.7945, -48.1759, unidadeProdutiva
        );

        assertEquals("Alta", ocorrencia.getSeveridade());
        assertEquals("Florestal", ocorrencia.getTipoIncendio());
        assertEquals("Ativo", ocorrencia.getStatus());
        assertEquals(dataHoraDeteccao, ocorrencia.getDataHoraDeteccao());
        assertEquals(-21.7945, ocorrencia.getLatitude(), 0.0001);
        assertEquals(-48.1759, ocorrencia.getLongitude(), 0.0001);
        assertEquals(unidadeProdutiva, ocorrencia.getUnidadeProdutiva());
        assertNull(ocorrencia.getId());

        //Testando os sets
        ocorrencia.setSeveridade("Baixa");
        ocorrencia.setTipoIncendio("Copa");
        ocorrencia.setStatus("Inativo");
        ocorrencia.setDataHoraDeteccao(dataHoraDeteccao);
        ocorrencia.setLatitude(-32.6345);
        ocorrencia.setLongitude(-63.9805);

        assertEquals("Baixa", ocorrencia.getSeveridade());
        assertEquals("Copa", ocorrencia.getTipoIncendio());
        assertEquals("Inativo", ocorrencia.getStatus());
        assertEquals(dataHoraDeteccao, ocorrencia.getDataHoraDeteccao());
        assertEquals(-32.6345, ocorrencia.getLatitude(), 0.0001);
        assertEquals(-63.9805, ocorrencia.getLongitude(), 0.0001);

        //Testando metodos adicionais
        assertTrue(ocorrencia.registrarOcorrencia());
        assertEquals(30, ocorrencia.calcularTempoResposta());
        assertEquals("RecursoTerrestre", ocorrencia.verificarMelhorRecurso());
        assertEquals("RotaPrincipal", ocorrencia.verificarMelhorRota());
    }
}
