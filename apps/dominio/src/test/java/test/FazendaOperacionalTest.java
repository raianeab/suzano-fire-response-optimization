package test;

import dominio.FazendaOperacional;
import org.junit.Test;
import static org.junit.Assert.*;
import dominio.NucleoOperacional;
import dominio.BaseOperacional;

public class FazendaOperacionalTest {

    @Test
    public void createFazendaOperacional_ValidInputs_CorrectValues() {
        // Criando entidade

        BaseOperacional base= new BaseOperacional("Base sul", "Ativo");
        NucleoOperacional nucleo = new NucleoOperacional("C1", "Núcleo Central", base);

        FazendaOperacional fazenda = new FazendaOperacional(
                "Fazenda Leste", "Ativa", nucleo
        );

        assertEquals("Fazenda Leste", fazenda.getNome());
        assertEquals("Ativa", fazenda.getStatus());
        assertNull(fazenda.getId());

        //Testando os sets
        fazenda.setNome("Fazenda Oeste");
        fazenda.setStatus("Inativa");

        assertEquals("Fazenda Oeste", fazenda.getNome());
        assertEquals("Inativa", fazenda.getStatus());
    }
}
