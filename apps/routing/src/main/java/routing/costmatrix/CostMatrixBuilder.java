package routing.costmatrix;

import routing.cache.RoutingCache;
import routing.config.RoutingConfig;
import routing.strategy.IRoutingStrategy;
import routing.strategy.RoutingStrategyFactory;
import routing.util.Coordenada;

import java.util.List;
import java.util.logging.Logger;

/**
 * Orquestrador da construção da matriz de custos.
 * Ponto de entrada principal para o módulo de routing.
 *
 * Uso típico:
 * <pre>
 *   RoutingConfig config = RoutingConfig.fromEnv();
 *   CostMatrixBuilder builder = new CostMatrixBuilder(config);
 *   CostMatrixResult result = builder.construir(origens, destinos);
 *   double custo = result.getCusto(0, 1);
 * </pre>
 */
public class CostMatrixBuilder {

    private static final Logger LOG = Logger.getLogger(CostMatrixBuilder.class.getName());

    private final IRoutingStrategy strategy;
    private final RoutingCache cache;

    /**
     * Cria o builder instanciando a estratégia de routing a partir das configurações.
     *
     * @param config configurações do módulo de routing
     */
    public CostMatrixBuilder(RoutingConfig config) {
        this.cache = new RoutingCache();
        this.strategy = RoutingStrategyFactory.criar(config, cache);
    }

    /**
     * Cria o builder com uma estratégia de routing já instanciada.
     * Útil para injeção de dependência e testes.
     *
     * @param strategy estratégia de cálculo de custo a ser utilizada
     */
    public CostMatrixBuilder(IRoutingStrategy strategy) {
        this.strategy = strategy;
        this.cache = new RoutingCache();
    }

    /**
     * Constrói a matriz de custos entre origens e destinos.
     *
     * @param origens  coordenadas dos recursos/clusters
     * @param destinos coordenadas das UPs/ocorrências
     * @return resultado contendo a matriz e metadados
     */
    public CostMatrixResult construir(List<Coordenada> origens, List<Coordenada> destinos) {
        LOG.info(String.format("Construindo matriz de custos (%d origens × %d destinos) "
                + "com estratégia '%s'", origens.size(), destinos.size(), strategy.getNome()));

        CostMatrixResult result = strategy.calcularMatriz(origens, destinos);

        LOG.info("Matriz construída. Cache: snap=" + cache.snapCacheSize()
                + ", matrix=" + cache.matrixCacheSize());

        return result;
    }

    /**
     * Retorna a estratégia em uso.
     */
    public IRoutingStrategy getStrategy() {
        return strategy;
    }

    /**
     * Limpa o cache de routing.
     */
    public void limparCache() {
        cache.clear();
    }
}
