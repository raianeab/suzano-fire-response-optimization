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

        //Testando os sets
        rastreador.setNome("Rastreador-002");
        rastreador.setStatus("Inativo");
        rastreador.setCapacidadeOperacional(200);
        rastreador.setLatitude(32.5445);
        rastreador.setLongitude(-32.2135);

        assertEquals("Rastreador-002", rastreador.getNome());
        assertEquals("Inativo", rastreador.getStatus());
        assertEquals(200, rastreador.getCapacidadeOperacional());
        assertEquals(32.5445, rastreador.getLatitude(), 0.0001);
        assertEquals(-32.2135, rastreador.getLongitude(), 0.0001);

        //Metodos adicionais
        assertTrue(rastreador.verificarCapacidade());

        rastreador.alocarEquipe();
        assertEquals(199, rastreador.getCapacidadeOperacional());

        rastreador.alocarRecursos();
        assertEquals(198, rastreador.getCapacidadeOperacional());

    }
}
