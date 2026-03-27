package routing.cache;

import routing.api.SnapService.SnapResult;
import routing.util.Coordenada;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Cache em memória para resultados de snap e custos de matriz.
 * Usa chaves baseadas nas coordenadas arredondadas para 5 casas decimais.
 */
public class RoutingCache {

    private static final Logger LOG = Logger.getLogger(RoutingCache.class.getName());

    private final Map<String, SnapResult> snapCache = new ConcurrentHashMap<>();
    private final Map<String, Double> matrixCache = new ConcurrentHashMap<>();

    /**
     * Busca resultado de snap no cache.
     */
    public SnapResult getSnap(Coordenada coord) {
        return snapCache.get(coord.cacheKey());
    }

    /**
     * Armazena resultado de snap no cache.
     */
    public void putSnap(Coordenada coord, SnapResult result) {
        snapCache.put(coord.cacheKey(), result);
    }

    /**
     * Busca custo de matriz no cache.
     */
    public Double getMatrixCost(Coordenada origem, Coordenada destino) {
        return matrixCache.get(matrixKey(origem, destino));
    }

    /**
     * Armazena custo de matriz no cache.
     */
    public void putMatrixCost(Coordenada origem, Coordenada destino, double cost) {
        matrixCache.put(matrixKey(origem, destino), cost);
    }

    /**
     * Verifica se o snap de uma coordenada já está em cache.
     */
    public boolean hasSnap(Coordenada coord) {
        return snapCache.containsKey(coord.cacheKey());
    }

    /**
     * Limpa todo o cache.
     */
    public void clear() {
        snapCache.clear();
        matrixCache.clear();
        LOG.info("Cache de routing limpo.");
    }

    public int snapCacheSize() { return snapCache.size(); }
    public int matrixCacheSize() { return matrixCache.size(); }

    private String matrixKey(Coordenada origem, Coordenada destino) {
        return origem.cacheKey() + "->" + destino.cacheKey();
    }
}
