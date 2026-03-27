package routing;

import org.junit.Test;
import routing.config.RoutingConfig;
import routing.strategy.IRoutingStrategy;
import routing.strategy.RoutingStrategyFactory;

import static org.junit.Assert.*;

/**
 * Testes da factory de estratégias.
 */
public class RoutingStrategyFactoryTest {

    @Test
    public void deveCriarEstrategiaEuclidiana() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setCostStrategy(RoutingConfig.CostStrategy.EUCLIDEAN);

        IRoutingStrategy strategy = RoutingStrategyFactory.criar(config);
        assertEquals("euclidean", strategy.getNome());
    }

    @Test
    public void deveCriarEstrategiaCorrigida() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setCostStrategy(RoutingConfig.CostStrategy.EUCLIDEAN_CORRECTED);

        IRoutingStrategy strategy = RoutingStrategyFactory.criar(config);
        assertEquals("euclidean-corrected", strategy.getNome());
    }

    @Test
    public void deveFazerFallbackSemApiKey() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setCostStrategy(RoutingConfig.CostStrategy.HYBRID);
        config.setOrsApiKey(null);

        IRoutingStrategy strategy = RoutingStrategyFactory.criar(config);
        assertEquals("euclidean-corrected", strategy.getNome());
    }

    @Test
    public void deveCriarHibridaComApiKey() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setCostStrategy(RoutingConfig.CostStrategy.HYBRID);
        config.setOrsApiKey("fake-key-for-test");

        IRoutingStrategy strategy = RoutingStrategyFactory.criar(config);
        assertEquals("hybrid", strategy.getNome());
    }
}
