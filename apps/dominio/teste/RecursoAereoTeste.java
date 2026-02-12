import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RecursoAereoTeste {

    @Test
    public void createRecursoAereo_ValidInputs_CorrectValues() {
        RecursoAereo aeronave = new RecursoAereo(
            "Aeronave","Disponível",true,"Combate a incêndio",180,4000.0,"Helicóptero",12
        );

        assertEquals("Aeronave", aeronave.getTipo());
        assertEquals("Disponível", aeronave.getStatus());
        assertTrue(aeronave.getDisponibilidade());
        assertEquals("Combate a incêndio", aeronave.getDescricao());

        assertEquals(180, aeronave.getAutonomiaVoo());
        assertEquals(4000.0, aeronave.getCapacidadeCarga(), 0.01);
        assertEquals("Helicóptero", aeronave.getTipoAeronave());
        assertEquals(12, aeronave.getQuantidade());

        // Verifica se herdou corretamente
        assertInstanceOf(Recurso.class, aeronave);
    }
}
