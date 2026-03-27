package routing;

import org.junit.Test;
import routing.costmatrix.CostMatrixResult;
import routing.strategy.EuclideanStrategy;
import routing.util.Coordenada;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Testes da estratégia euclidiana pura.
 */
public class EuclideanStrategyTest {

    @Test
    public void deveCalcularDistanciaHaversineEntreDosPontos() {
        EuclideanStrategy strategy = new EuclideanStrategy();

        // Campo Grande, MS → Dourados, MS (~220km em linha reta)
        Coordenada campoGrande = new Coordenada(-20.4697, -54.6201);
        Coordenada dourados = new Coordenada(-22.2233, -54.8083);

        CostMatrixResult result = strategy.calcularMatriz(
                List.of(campoGrande), List.of(dourados));

        double distanciaMetros = result.getCusto(0, 0);
        double distanciaKm = distanciaMetros / 1000.0;

        assertTrue("Distância deve ser > 190km", distanciaKm > 190);
        assertTrue("Distância deve ser < 210km", distanciaKm < 210);
        assertEquals("euclidean", result.getEstrategiaUsada(0, 0));
    }

    @Test
    public void deveRetornarMatrizComDimensoesCorretas() {
        EuclideanStrategy strategy = new EuclideanStrategy();

        List<Coordenada> origens = List.of(
                new Coordenada(-20.4697, -54.6201),
                new Coordenada(-21.0000, -55.0000),
                new Coordenada(-19.5000, -53.5000)
        );
        List<Coordenada> destinos = List.of(
                new Coordenada(-22.2233, -54.8083),
                new Coordenada(-20.0000, -56.0000)
        );

        CostMatrixResult result = strategy.calcularMatriz(origens, destinos);

        assertEquals(3, result.getCustos().length);
        assertEquals(2, result.getCustos()[0].length);
    }

    @Test
    public void distanciaDeveSerZeroParaMesmoPonto() {
        EuclideanStrategy strategy = new EuclideanStrategy();
        Coordenada ponto = new Coordenada(-20.4697, -54.6201);

        CostMatrixResult result = strategy.calcularMatriz(
                List.of(ponto), List.of(ponto));

        assertEquals(0.0, result.getCusto(0, 0), 0.001);
    }
}
