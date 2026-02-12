import  org.junit.Test;
import static org.junit.Assert.*;

public class NucleoOperacionalTeste {

    @Test
    public void createNucleoOperacional_ValidInputs_CorrectValues() {
        NucleoOperacional nucleo =
                new NucleoOperacional(
                    "C1", "Núcleo Central", "Ativo"
                    );

        assertEquals("C1", nucleo.getCodigo());
        assertEquals("Núcleo Central", nucleo.getNome());
        assertEquals("Ativo", nucleo.getStatus());
        assertNull(nucleo.getId()); // id não foi definido
    }

}
