package test;

import main.RotaAcesso;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;

public class RotaAcessoTest {

    @Test
    public void createRotaAcesso_ValidInputs_CorrectValues() {
        LocalDateTime dataAtualizacao = LocalDateTime.of(2026, 1, 10, 8, 0);

        // Criando entidade
        RotaAcesso rota = new RotaAcesso(
                45.7, 35, "Estrada de Terra", "Alta", "Transitável", dataAtualizacao
        );

        assertEquals(45.7, rota.getDistanciaKm(), 0.01);
        assertEquals(35, rota.getTempoEstimadoMinutos());
        assertEquals("Estrada de Terra", rota.getTipoAcesso());
        assertEquals("Alta", rota.getDificuldadeTerreno());
        assertEquals("Transitável", rota.getStatusRota());
        assertEquals(dataAtualizacao, rota.getDataUltimaAtualizacao());
        assertNull(rota.getId());
    }
}
