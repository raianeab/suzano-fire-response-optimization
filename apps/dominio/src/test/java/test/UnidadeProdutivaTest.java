package test;

import dominio.BaseOperacional;
import dominio.FazendaOperacional;
import dominio.NucleoOperacional;
import dominio.UnidadeProdutiva;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnidadeProdutivaTest {

    @Test
    public void createUnidadeProdutiva_ValidInputs_CorrectValues() {
        BaseOperacional base = new BaseOperacional("Base Sul", "Ativo");
        NucleoOperacional nucleo = new NucleoOperacional("C1", "Núcleo Central", base);
        FazendaOperacional fazenda = new FazendaOperacional("Fazenda Leste", "Ativa", nucleo);
        UnidadeProdutiva unidade = new UnidadeProdutiva(1L, "C1JH01", 350.0, -21.7945, -48.1759, fazenda);

        assertEquals("C1JH01", unidade.getCodigo());
        assertEquals(350.0, unidade.getArea(), 0.01);
        assertEquals((Long) 1L, unidade.getId());

        unidade.setCodigo("C1JR27");
        unidade.setArea(230.0);

        assertEquals("C1JR27", unidade.getCodigo());
        assertEquals(230.0, unidade.getArea(), 0.01);

        assertEquals(15.5, unidade.calcularDistanciaBaseProxima(), 0.001);
    }
}
