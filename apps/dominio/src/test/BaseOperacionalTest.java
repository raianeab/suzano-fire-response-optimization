package test;

import main.BaseOperacional;
import org.junit.Test;
import static org.junit.Assert.*;

public class BaseOperacionalTest {

    @Test
    public void createBaseOperacional_ValidInputs_CorrectValues() {
        // Criando entidade
        BaseOperacional base = new BaseOperacional(
                "BA", "Base do sul da Bahia", "Ativa"
        );

        assertEquals("BA", base.getNome());
        assertEquals("Base do sul da Bahia", base.getDescricao());
        assertEquals("Ativa", base.getStatusOperacional());
        assertNull(base.getId());
    }
}
