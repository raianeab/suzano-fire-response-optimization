package test;

import dominio.Equipe;
import org.junit.Test;
import static org.junit.Assert.*;

public class EquipeTest {

    @Test
    public void createEquipe_ValidInputs_CorrectValues() {
        // Criando entidade
        Equipe equipe = new Equipe(
                "Brigada Florestal", 12, "Indisponível"
        );

        assertEquals("Brigada Florestal", equipe.getTipo());
        assertEquals(12, equipe.getQuantidadeBrigadistas());
        assertEquals("Indisponível", equipe.getDisponibilidade());
        assertNull(equipe.getId());


        //Testando os sets
        equipe.setTipo("Guardas");
        equipe.setQuantidadeBrigadistas(15);
        equipe.setDisponibilidade("Disponível");

        assertEquals("Guardas", equipe.getTipo());
        assertEquals(15, equipe.getQuantidadeBrigadistas());
        assertEquals("Disponível", equipe.getDisponibilidade());

        //Metodos adicionais
        equipe.atenderOcorrencia();
        assertEquals("Em Operação", equipe.getDisponibilidade());

        assertFalse(equipe.verificarDisponibilidade());
    }
}
