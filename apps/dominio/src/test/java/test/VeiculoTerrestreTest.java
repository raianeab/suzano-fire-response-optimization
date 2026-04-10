package test;

import dominio.VeiculoTerrestre;
import dominio.Recurso;
import org.junit.Test;
import static org.junit.Assert.*;

public class VeiculoTerrestreTest {

    @Test
    public void createVeiculoTerrestre_ValidInputs_CorrectValues() {
        // Criando entidade
        VeiculoTerrestre veiculo = new VeiculoTerrestre(
                "Veículo Terrestre", "Disponível", true, "Alta",
                "Caminhão", 5000.0, "4x4", 5
        );

        // Atributos herdados de Recurso
        assertEquals("Veículo Terrestre", veiculo.getTipo());
        assertEquals("Disponível", veiculo.getStatus());
        assertTrue(veiculo.getDisponibilidade());
        assertEquals("Alta", veiculo.getNecessidade());

        // Atributos específicos de VeiculoTerrestre
        assertEquals("Caminhão", veiculo.getTipoVeiculo());
        assertEquals(5000.0, veiculo.getCapacidadeAgua(), 0.01);
        assertEquals("4x4", veiculo.getTracao());
        assertEquals(5, veiculo.getQuantidade());

        // Verifica herança
        assertTrue(veiculo instanceof Recurso);
        assertNull(veiculo.getId());

        //Testando os sets
        veiculo.setStatus("Indisponível");
        veiculo.setDisponibilidade(false);
        veiculo.setNecessidade("Baixa");
        veiculo.setTipoVeiculo("Caminhão pipa");
        veiculo.setCapacidadeAgua(3500.0);
        veiculo.setTracao("4x2");
        veiculo.setQuantidade(8);

        assertEquals("Indisponível", veiculo.getStatus());
        assertFalse(veiculo.getDisponibilidade());
        assertEquals("Baixa", veiculo.getNecessidade());

        // Atributos específicos de VeiculoTerrestre
        assertEquals("Caminhão pipa", veiculo.getTipoVeiculo());
        assertEquals(3500.0, veiculo.getCapacidadeAgua(), 0.01);
        assertEquals("4x2", veiculo.getTracao());
        assertEquals(8, veiculo.getQuantidade());
    }
}
