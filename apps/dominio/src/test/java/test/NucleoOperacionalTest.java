package test;

import main.NucleoOperacional;
import org.junit.Test;
import static org.junit.Assert.*;
import main.BaseOperacional;
public class NucleoOperacionalTest {

    @Test
    public void createNucleoOperacional_ValidInputs_CorrectValues() {
        // Criando entidade

        BaseOperacional base = new BaseOperacional("Base Sul", "Ativo");

        NucleoOperacional nucleo = new NucleoOperacional(
                "C1", "Núcleo Central", base
        );

        assertEquals("C1", nucleo.getCodigo());
        assertEquals("Ativo", nucleo.getStatus());
        assertNull(nucleo.getId());

        //Testando os sets
        nucleo.setCodigo("C2");
        nucleo.setStatus("Inativo");

        assertEquals("C2", nucleo.getCodigo());
        assertEquals("Inativo", nucleo.getStatus());
    }
}
