package routing.strategy;

import routing.api.MatrixService;
import routing.api.OpenRouteServiceClient;
import routing.api.SnapService;
import routing.cache.RoutingCache;
import routing.config.RoutingConfig;
import routing.config.RoutingConfig.CostStrategy;

import java.util.logging.Logger;

/**
 * Factory para criação da estratégia de routing conforme a configuração.
 */
public class RoutingStrategyFactory {

    private static final Logger LOG = Logger.getLogger(RoutingStrategyFactory.class.getName());

    /**
     * Cria a estratégia de routing com base na configuração fornecida.
     *
     * @param config configuração do módulo de routing
     * @return instância da estratégia correspondente
     */
    public static IRoutingStrategy criar(RoutingConfig config) {
        return criar(config, new RoutingCache());
    }

    /**
     * Cria a estratégia de routing com cache compartilhado.
     *
     * @param config configuração do módulo de routing
     * @param cache  cache compartilhado
     * @return instância da estratégia correspondente
     */
    public static IRoutingStrategy criar(RoutingConfig config, RoutingCache cache) {
        CostStrategy strategy = config.getCostStrategy();
        LOG.info("Criando estratégia de routing: " + strategy);

        return switch (strategy) {
            case EUCLIDEAN -> new EuclideanStrategy();
            case EUCLIDEAN_CORRECTED -> new EuclideanCorrectedStrategy(config);
            case HYBRID -> {
                if (config.getOrsApiKey() == null || config.getOrsApiKey().isBlank()) {
                    LOG.warning("ORS_API_KEY não configurada. Usando fallback euclidean-corrected.");
                    yield new EuclideanCorrectedStrategy(config);
                }
                OpenRouteServiceClient client = new OpenRouteServiceClient(config);
                SnapService snapService = new SnapService(client, config);
                MatrixService matrixService = new MatrixService(client, config);
                yield new HybridRoutingStrategy(config, snapService, matrixService, cache);
            }
        };
    }
}
