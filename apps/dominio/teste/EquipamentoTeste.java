import  org.junit.Test;
import static org.junit.Assert.*;

public class EquipamentoTeste {

    @Test
    public void createEquipamento_ValidInputs_CorrectValues() {
        Equipamento equipamento = new Equipamento(
            "Equipamento","Disponível",true,"Uso emergencial","Bomba Costal",5
        );
        // Métodos da classe herdada
        assertEquals("Equipamento", equipamento.getTipo());
        assertEquals("Disponível", equipamento.getStatus());
        assertTrue(equipamento.getDisponibilidade());
        assertEquals("Uso emergencial", equipamento.getNecessidade());
        // Métodos da própria classe
        assertEquals("Bomba Costal", equipamento.getNome());
        assertEquals(5, equipamento.getQuantidade());

        // Verifica se testo corretamente
        assertInstanceOf(Recurso.class, equipamento);
    }
}
