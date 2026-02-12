import  org.junit.Test;
import static org.junit.Assert.*;

public class FazendaOperacionalTeste {

    @Test
    public void createFazendaOperacional_ValidInputs_CorrectValues() {

        FazendaOperacional fazenda = new FazendaOperacional(
            "Fazenda Leste","Ativa"
        );

        assertEquals("Fazenda Leste", fazenda.getNome());
        assertEquals("Ativa", fazenda.getStatus());
        assertNull(fazenda.getId()); // id não foi definido
    }

}
