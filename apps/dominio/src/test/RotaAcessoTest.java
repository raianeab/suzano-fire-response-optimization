package test;

import main.RotaAcesso;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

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

        //Testando os sets
        rota.setDistanciaKm(32.7);
        rota.setTempoEstimadoMinutos(23);
        rota.setTipoAcesso("Rodovia");
        rota.setDificuldadeTerreno("Baixa");
        rota.setStatusRota("Interditada");
        rota.setDataUltimaAtualizacao(dataAtualizacao);

        assertEquals(32.7, rota.getDistanciaKm(), 0.01);
        assertEquals(23, rota.getTempoEstimadoMinutos());
        assertEquals("Rodovia", rota.getTipoAcesso());
        assertEquals("Baixa", rota.getDificuldadeTerreno());
        assertEquals("Interditada", rota.getStatusRota());
        assertEquals(dataAtualizacao, rota.getDataUltimaAtualizacao());

        //Metodos adicionais
        assertFalse(rota.verificarAcessibilidade());
    }
}
