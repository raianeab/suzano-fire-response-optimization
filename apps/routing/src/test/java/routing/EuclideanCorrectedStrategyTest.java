package routing;

import org.junit.Test;
import routing.config.RoutingConfig;
import routing.costmatrix.CostMatrixResult;
import routing.strategy.EuclideanCorrectedStrategy;
import routing.strategy.EuclideanStrategy;
import routing.util.Coordenada;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Testes da estratégia euclidiana com fator de correção rural.
 */
public class EuclideanCorrectedStrategyTest {

    @Test
    public void custoCorrigidoDeveSerMaiorQueEuclidianoFator13() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setRuralCorrectionFactor(1.3);

        EuclideanCorrectedStrategy corrected = new EuclideanCorrectedStrategy(config);
        EuclideanStrategy euclidean = new EuclideanStrategy();

        // Fazenda rural em MS
        Coordenada origem = new Coordenada(-20.4697, -54.6201);
        Coordenada destino = new Coordenada(-20.6000, -54.8000);

        CostMatrixResult resultCorr = corrected.calcularMatriz(
                List.of(origem), List.of(destino));
        CostMatrixResult resultEuc = euclidean.calcularMatriz(
                List.of(origem), List.of(destino));

        double custoCorr = resultCorr.getCusto(0, 0);
        double custoEuc = resultEuc.getCusto(0, 0);

        assertTrue("Custo corrigido deve ser maior que euclidiano", custoCorr > custoEuc);

        double ratio = custoCorr / custoEuc;
        assertEquals("Ratio deve ser ~1.3", 1.3, ratio, 0.01);
        assertEquals("euclidean-corrected", resultCorr.getEstrategiaUsada(0, 0));
    }

    @Test
    public void deveUsarFatorDeCorrecaoConfigurado() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setRuralCorrectionFactor(1.5);

        EuclideanCorrectedStrategy strategy = new EuclideanCorrectedStrategy(config);
        EuclideanStrategy base = new EuclideanStrategy();

        Coordenada origem = new Coordenada(-21.0, -55.0);
        Coordenada destino = new Coordenada(-21.5, -55.5);

        double custoCorr = strategy.calcularMatriz(
                List.of(origem), List.of(destino)).getCusto(0, 0);
        double custoBase = base.calcularMatriz(
                List.of(origem), List.of(destino)).getCusto(0, 0);

        double ratio = custoCorr / custoBase;
        assertEquals("Ratio deve ser ~1.5", 1.5, ratio, 0.01);
    }
}
