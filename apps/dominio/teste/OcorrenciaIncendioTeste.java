import  org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;

public class OcorrenciaIncendioTeste {

    @Test
    public void createOcorrenciaIncendio_ValidInputs_CorrectValues() {
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva();
        LocalDateTime dataHoraDeteccao = LocalDateTime.of(2024, 2, 11, 14, 30);
        
        OcorrenciaIncendio ocorrencia = new OcorrenciaIncendio(
            "Alta","Florestal","Ativo",dataHoraDeteccao,-21.7945,-48.1759,unidadeProdutiva
        );

        assertEquals("Alta", ocorrencia.getSeveridade());
        assertEquals("Florestal", ocorrencia.getTipoIncendio());
        assertEquals("Ativo", ocorrencia.getStatus());
        assertEquals(dataHoraDeteccao, ocorrencia.getDataHoraDeteccao());
        assertEquals(-21.7945, ocorrencia.getLatitude());
        assertEquals(-48.1759, ocorrencia.getLongitude());
        assertEquals(unidadeProdutiva, ocorrencia.getUnidadeProdutiva());
        assertNull(ocorrencia.getId()); // id não foi definido
    }
}
