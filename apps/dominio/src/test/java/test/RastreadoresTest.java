package test;

import main.Rastreadores;
import org.junit.Test;
import static org.junit.Assert.*;

public class RastreadoresTest {

    @Test
    public void createRastreadores_ValidInputs_CorrectValues() {
        // Criando entidade
        Rastreadores rastreador = new Rastreadores(
                1L, "Rastreador-001", "Ativo", -21.7945, -48.1759
        );

        assertEquals("Rastreador-001", rastreador.getNome());
        assertEquals("Ativo", rastreador.getStatus());
        assertEquals(-21.7945, rastreador.getLatitude(), 0.0001);
        assertEquals(-48.1759, rastreador.getLongitude(), 0.0001);
        assertEquals(1L, (long) rastreador.getId());

        // Testando os sets
        rastreador.setNome("Rastreador-002");
        rastreador.setStatus("Inativo");
        rastreador.setLatitude(32.5445);
        rastreador.setLongitude(-32.2135);

        assertEquals("Rastreador-002", rastreador.getNome());
        assertEquals("Inativo", rastreador.getStatus());
        assertEquals(32.5445, rastreador.getLatitude(), 0.0001);
        assertEquals(-32.2135, rastreador.getLongitude(), 0.0001);

        // Testando recursos
        rastreador.adicionarRecurso("Veiculo4x4", 3);
        rastreador.adicionarRecurso("Helicoptero", 1);

        assertEquals(3, rastreador.getDisponibilidade("Veiculo4x4"));
        assertEquals(1, rastreador.getDisponibilidade("Helicoptero"));
        assertEquals(0, rastreador.getDisponibilidade("Aviao"));
        assertTrue(rastreador.verificarCapacidade());
    }
}
