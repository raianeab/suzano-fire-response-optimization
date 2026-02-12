package test;

import main.Equipamento;
import main.Recurso;
import org.junit.Test;
import static org.junit.Assert.*;

public class EquipamentoTest {

    @Test
    public void createEquipamento_ValidInputs_CorrectValues() {
        // Criando entidade
        Equipamento equipamento = new Equipamento(
                "Equipamento", "Disponível", true, "Uso emergencial", "Bomba Costal", 5
        );

        // Atributos herdados de Recurso
        assertEquals("Equipamento", equipamento.getTipo());
        assertEquals("Disponível", equipamento.getStatus());
        assertTrue(equipamento.getDisponibilidade());
        assertEquals("Uso emergencial", equipamento.getNecessidade());

        // Atributos específicos de Equipamento
        assertEquals("Bomba Costal", equipamento.getNome());
        assertEquals(5, equipamento.getQuantidade());

        // Verifica herança
        assertTrue(equipamento instanceof Recurso);
        assertNull(equipamento.getId());
    }
}
