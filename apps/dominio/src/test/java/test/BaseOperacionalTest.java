package test;

import dominio.BaseOperacional;
import org.junit.Test;
import static org.junit.Assert.*;

public class BaseOperacionalTest {

    @Test
    public void createBaseOperacional_ValidInputs_CorrectValues() {
        // Criando entidade
        BaseOperacional base = new BaseOperacional(
                "BA", "Ativa"
        );

        assertEquals("BA", base.getNome());
        assertEquals("Ativa", base.getStatusOperacional());
        assertNull(base.getId());

        //Testando os sets
        base.setNome("SP");
        base.setStatusOperacional("Inativa");

        // Verificando se os valores foram alterados corretamente
        assertEquals("SP", base.getNome());
        assertEquals("Inativa", base.getStatusOperacional());
    }
}
