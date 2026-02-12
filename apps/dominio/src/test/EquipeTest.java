package test;

import main.Equipe;
import org.junit.Test;
import static org.junit.Assert.*;

public class EquipeTest {

    @Test
    public void createEquipe_ValidInputs_CorrectValues() {
        // Criando entidade
        Equipe equipe = new Equipe(
                "Brigada Florestal", 12, "Disponível"
        );

        assertEquals("Brigada Florestal", equipe.getTipo());
        assertEquals(12, equipe.getQuantidadeBrigadistas());
        assertEquals("Disponível", equipe.getDisponibilidade());
        assertNull(equipe.getId());
    }
}
