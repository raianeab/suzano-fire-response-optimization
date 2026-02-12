package test;

import main.VeiculoTerrestre;
import main.Recurso;
import org.junit.Test;
import static org.junit.Assert.*;

public class VeiculoTerrestreTest {

    @Test
    public void createVeiculoTerrestre_ValidInputs_CorrectValues() {
        // Criando entidade
        VeiculoTerrestre veiculo = new VeiculoTerrestre(
                "Veículo Terrestre", "Disponível", true, "Combate a incêndio",
                "Caminhão", 5000.0, "4x4", 5
        );

        // Atributos herdados de Recurso
        assertEquals("Veículo Terrestre", veiculo.getTipo());
        assertEquals("Disponível", veiculo.getStatus());
        assertTrue(veiculo.getDisponibilidade());
        assertEquals("Combate a incêndio", veiculo.getNecessidade());

        // Atributos específicos de VeiculoTerrestre
        assertEquals("Caminhão", veiculo.getTipoVeiculo());
        assertEquals(5000.0, veiculo.getCapacidadeAgua(), 0.01);
        assertEquals("4x4", veiculo.getTracao());
        assertEquals(5, veiculo.getQuantidade());

        // Verifica herança
        assertTrue(veiculo instanceof Recurso);
        assertNull(veiculo.getId());
    }
}
