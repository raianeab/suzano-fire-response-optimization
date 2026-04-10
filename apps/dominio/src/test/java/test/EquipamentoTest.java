package test;

import dominio.Equipamento;
import dominio.Recurso;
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

        //Testando os sets
        // Alterando valores com setters
        equipamento.setStatus("Indisponível");
        equipamento.setDisponibilidade(false);  // note que em Java é 'false' com minúscula
        equipamento.setNecessidade("Uso médio");
        equipamento.setNome("Motoserras");
        equipamento.setQuantidade(7); // supondo que '7' seja para quantidade ou número, e que exista um setter adequado

        // Verificando se os valores foram alterados corretamente
        assertEquals("Indisponível", equipamento.getStatus());
        assertFalse(equipamento.getDisponibilidade()); // se for boolean, getter normalmente começa com 'is'
        assertEquals("Uso médio", equipamento.getNecessidade());
        assertEquals("Motoserras", equipamento.getNome());
        assertEquals(7, equipamento.getQuantidade());

        //Metodos adicionais
        assertTrue(equipamento.verificarQuantidade());
    }
}
