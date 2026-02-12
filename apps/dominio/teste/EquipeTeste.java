import  org.junit.Test;
import static org.junit.Assert.*;

public class EquipeTeste {

    @Test
    public void createEquipe_ValidInputs_CorrectValues() {
        Equipe equipe = new Equipe(
            "Brigada Florestal",12,"Disponível"
        );

        assertEquals("Brigada Florestal", equipe.getTipo());
        assertEquals(12, equipe.getQuantidadeBrigadistas());
        assertEquals("Disponível", equipe.getDisponibilidade());
    }
}
