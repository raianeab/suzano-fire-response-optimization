package test;

import main.UnidadeProdutiva;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnidadeProdutivaTest {

    @Test
    public void createUnidadeProdutiva_ValidInputs_CorrectValues() {
        // Criando entidade
        UnidadeProdutiva unidade = new UnidadeProdutiva(
                "C1JH01", 350.0
        );

        assertEquals("C1JH01", unidade.getCodigo());
        assertEquals(350.0, unidade.getArea(), 0.01);
        assertNull(unidade.getId());

        //Testando os sets
        unidade.setCodigo("C1JR27");
        unidade.setArea(230.0);

        assertEquals("C1JR27", unidade.getCodigo());
        assertEquals(230.0, unidade.getArea(), 0.01);

        //Metodos adicionais
        assertEquals(15.5, unidade.calcularDistanciaBaseProxima(), 0.001);
    }
}
