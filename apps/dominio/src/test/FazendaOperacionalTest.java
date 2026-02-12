package test;

import main.FazendaOperacional;
import org.junit.Test;
import static org.junit.Assert.*;

public class FazendaOperacionalTest {

    @Test
    public void createFazendaOperacional_ValidInputs_CorrectValues() {
        // Criando entidade
        FazendaOperacional fazenda = new FazendaOperacional(
                "Fazenda Leste", "Ativa"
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
