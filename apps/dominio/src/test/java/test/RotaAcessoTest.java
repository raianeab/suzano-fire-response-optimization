package test;

import dominio.RotaAcesso;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class RotaAcessoTest {

    @Test
    public void createRotaAcesso_ValidInputs_CorrectValues() {
        LocalDateTime dataAtualizacao = LocalDateTime.of(2026, 1, 10, 8, 0);

        RotaAcesso rota = new RotaAcesso(
                35, "Estrada de Terra", "Alta", "Transitável", dataAtualizacao
        );

        assertEquals(35, rota.getTempoEstimadoMinutos());
        assertEquals("Estrada de Terra", rota.getTipoAcesso());
        assertEquals("Alta", rota.getDificuldadeTerreno());
        assertEquals("Transitável", rota.getStatusRota());
        assertEquals(dataAtualizacao, rota.getDataUltimaAtualizacao());
        assertNull(rota.getId());

        rota.setTempoEstimadoMinutos(23);
        rota.setTipoAcesso("Rodovia");
        rota.setDificuldadeTerreno("Baixa");
        rota.setStatusRota("Interditada");
        rota.setDataUltimaAtualizacao(dataAtualizacao);

        assertEquals(23, rota.getTempoEstimadoMinutos());
        assertEquals("Rodovia", rota.getTipoAcesso());
        assertEquals("Baixa", rota.getDificuldadeTerreno());
        assertEquals("Interditada", rota.getStatusRota());
        assertEquals(dataAtualizacao, rota.getDataUltimaAtualizacao());

        assertFalse(rota.verificarAcessibilidade());
    }
}