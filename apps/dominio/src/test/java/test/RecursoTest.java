package test;

import dominio.Recurso;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecursoTest {

    // Classe concreta para testar a classe abstrata Recurso
    private static class RecursoConcreto extends Recurso {
        public RecursoConcreto(String tipo, String status, Boolean disponibilidade, String necessidade) {
            super(tipo, status, disponibilidade, necessidade);
        }
    }

    @Test
    public void createRecurso_ValidInputs_CorrectValues() {
        // Criando entidade
        Recurso recurso = new RecursoConcreto(
                "Equipamento",
                "Ativo",
                true,
                "Urgente"
        );

        assertEquals("Equipamento", recurso.getTipo());
        assertEquals("Ativo", recurso.getStatus());
        assertTrue(recurso.getDisponibilidade());
        assertEquals("Urgente", recurso.getNecessidade());
        assertNull(recurso.getId());

        //Testando os sets
        recurso.setStatus("Inativo");
        recurso.setDisponibilidade(false);
        recurso.setNecessidade("Necessidade baixa");

        assertEquals("Inativo", recurso.getStatus());
        assertFalse(recurso.getDisponibilidade());
        assertEquals("Necessidade baixa", recurso.getNecessidade());

        //Metodos adicionais
        assertFalse(recurso.verificarDisponibilidade());
    }
}
