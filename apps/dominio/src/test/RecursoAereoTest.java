package test;

import main.RecursoAereo;
import main.Recurso;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecursoAereoTest {

    @Test
    public void createRecursoAereo_ValidInputs_CorrectValues() {
        // Criando entidade
        RecursoAereo aeronave = new RecursoAereo(
                "Aeronave", "Disponível", true, "Alta",
                180, 4000.0, "Helicóptero", 12
        );

        // Atributos herdados de Recurso
        assertEquals("Aeronave", aeronave.getTipo());
        assertEquals("Disponível", aeronave.getStatus());
        assertTrue(aeronave.getDisponibilidade());
        assertEquals("Alta", aeronave.getNecessidade());
        assertEquals(12, aeronave.getQuantidade());

        // Atributos específicos de RecursoAereo
        assertEquals(180, aeronave.getAutonomiaVoo());
        assertEquals(4000.0, aeronave.getCapacidadeCarga(), 0.01);
        assertEquals("Helicóptero", aeronave.getTipoAeronave());

        // Verifica herança
        assertTrue(aeronave instanceof Recurso);
        assertNull(aeronave.getId());
    }
}
