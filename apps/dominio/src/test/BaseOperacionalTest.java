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

        //Testando os sets
        base.setNome("SP");
        base.setDescricao("Base do norte de São Paulo");
        base.setStatusOperacional("Inativa");

        // Verificando se os valores foram alterados corretamente
        assertEquals("SP", base.getNome());
        assertEquals("Base do norte de São Paulo", base.getDescricao());
        assertEquals("Inativa", base.getStatusOperacional());
    }
}
