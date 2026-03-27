package routing;

import org.junit.Test;
import routing.config.RoutingConfig;
import routing.costmatrix.OffRoadCalculator;
import routing.util.Coordenada;
import routing.util.Haversine;

import static org.junit.Assert.*;

/**
 * Testes do calculador off-road.
 */
public class OffRoadCalculatorTest {

    @Test
    public void distanciaCorrigidaDeveAplicarFator() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setRuralCorrectionFactor(1.3);
        OffRoadCalculator calc = new OffRoadCalculator(config);

        Coordenada a = new Coordenada(-20.4697, -54.6201);
        Coordenada b = new Coordenada(-20.5000, -54.6500);

        double distReal = Haversine.distanciaMetros(a, b);
        double distCorr = calc.distanciaCorrigidaMetros(a, b);

        assertEquals(distReal * 1.3, distCorr, 1.0);
    }

    @Test
    public void duracaoEstimadaDeveUsarVelocidadeOffroad() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setOffroadSpeedKmh(30.0);
        config.setRuralCorrectionFactor(1.0); // sem correção para simplificar
        OffRoadCalculator calc = new OffRoadCalculator(config);

        // 30km a 30km/h = 1h = 3600s
        double duracao = calc.duracaoEstimadaSegundos(30_000); // 30km em metros
        assertEquals(3600.0, duracao, 1.0);
    }

    @Test
    public void corrigirDistanciaSnapDeveAplicarFator() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setRuralCorrectionFactor(1.4);
        OffRoadCalculator calc = new OffRoadCalculator(config);

        double corrigida = calc.corrigirDistanciaSnap(1000.0);
        assertEquals(1400.0, corrigida, 0.01);
    }
}
