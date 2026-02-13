package test;

import main.NucleoOperacional;
import org.junit.Test;
import static org.junit.Assert.*;

public class NucleoOperacionalTest {

    @Test
    public void createNucleoOperacional_ValidInputs_CorrectValues() {
        // Criando entidade
        NucleoOperacional nucleo = new NucleoOperacional(
                "C1", "Núcleo Central", "Ativo"
        );

        assertEquals("C1", nucleo.getCodigo());
        assertEquals("Núcleo Central", nucleo.getNome());
        assertEquals("Ativo", nucleo.getStatus());
        assertNull(nucleo.getId());

        //Testando os sets
        nucleo.setCodigo("C2");
        nucleo.setNome("Núcleo Oeste");
        nucleo.setStatus("Inativo");

        assertEquals("C2", nucleo.getCodigo());
        assertEquals("Núcleo Oeste", nucleo.getNome());
        assertEquals("Inativo", nucleo.getStatus());
    }
}
