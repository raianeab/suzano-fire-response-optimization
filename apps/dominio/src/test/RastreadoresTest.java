package test;

import main.Rastreadores;
import org.junit.Test;
import static org.junit.Assert.*;

public class RastreadoresTest {

    @Test
    public void createRastreadores_ValidInputs_CorrectValues() {
        // Criando entidade
        Rastreadores rastreador = new Rastreadores(
                "Rastreador-001", "Ativo", 100, -21.7945, -48.1759
        );

        assertEquals("Rastreador-001", rastreador.getNome());
        assertEquals("Ativo", rastreador.getStatus());
        assertEquals(100, rastreador.getCapacidadeOperacional());
        assertEquals(-21.7945, rastreador.getLatitude(), 0.0001);
        assertEquals(-48.1759, rastreador.getLongitude(), 0.0001);
        assertNull(rastreador.getId());
    }
}
