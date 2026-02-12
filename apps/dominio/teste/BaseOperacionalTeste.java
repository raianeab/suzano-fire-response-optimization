import  org.junit.Test;
import static org.junit.Assert.*;

public class BaseOperacionalTeste {

    @Test
    public void createBaseOperacional_ValidInputs_CorrectValues() {
        BaseOperacional base = new BaseOperacional(
            "BA","Base do sul da Bahia","Ativa"
        );

        assertEquals("BA", base.getNome());
        assertEquals("Base do sul da Bahia", base.getDescricao());
        assertEquals("Ativa", base.getStatusOperacional());
        assertNull(base.getId()); // id não foi definido
    }
}

