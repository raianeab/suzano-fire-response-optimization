package test;

import dominio.Rastreadores;
import org.junit.Test;
import static org.junit.Assert.*;

public class RastreadoresTest {

    @Test
    public void createRastreadores_ValidInputs_CorrectValues() {
        // Criando entidade com novo modelo — tipoRecurso em vez de status
        Rastreadores rastreador = new Rastreadores(
                1L, "Rastreador-001", -21.7945, -48.1759, "Veículo 4x4"
        );

        assertEquals("Rastreador-001", rastreador.getNome());
        assertEquals("Veículo 4x4", rastreador.getTipoRecurso());
        assertEquals(-21.7945, rastreador.getLatitude(), 0.0001);
        assertEquals(-48.1759, rastreador.getLongitude(), 0.0001);
        assertEquals(1L, (long) rastreador.getId());

        // Testando os sets
        rastreador.setNome("Rastreador-002");
        rastreador.setLatitude(32.5445);
        rastreador.setLongitude(-32.2135);

        assertEquals("Rastreador-002", rastreador.getNome());
        assertEquals(32.5445, rastreador.getLatitude(), 0.0001);
        assertEquals(-32.2135, rastreador.getLongitude(), 0.0001);

        // Testando disponibilidade inicial
        assertTrue(rastreador.isDisponivel());
        assertTrue(rastreador.atendeRecurso("Veículo 4x4"));
        assertFalse(rastreador.atendeRecurso("Avião"));

        // Testando alocação
        rastreador.alocar();
        assertFalse(rastreador.isDisponivel());
        assertFalse(rastreador.atendeRecurso("Veículo 4x4"));

        // Testando liberação
        rastreador.liberar();
        assertTrue(rastreador.isDisponivel());
        assertTrue(rastreador.atendeRecurso("Veículo 4x4"));
    }
}
