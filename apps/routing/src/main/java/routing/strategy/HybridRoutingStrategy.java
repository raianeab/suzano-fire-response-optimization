package routing.strategy;

import routing.api.MatrixService;
import routing.api.MatrixService.MatrixResult;
import routing.api.OrsApiException;
import routing.api.SnapService;
import routing.api.SnapService.SnapResult;
import routing.cache.RoutingCache;
import routing.config.RoutingConfig;
import routing.config.RoutingConfig.CostMetric;
import routing.costmatrix.CostMatrixResult;
import routing.costmatrix.OffRoadCalculator;
import routing.util.Coordenada;
import routing.util.Haversine;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Estratégia híbrida: API de rotas (ORS) para trechos on-road + estimativa
 * corrigida para trechos off-road.
 *
 * Custo total por par = offroad_origem + onroad (API) + offroad_destino
 *
 * Fallback em cascata:
 * 1. hybrid (API + off-road corrigido)
 * 2. euclidean-corrected (se API falhar)
 * 3. euclidean (se tudo falhar)
 */
public class HybridRoutingStrategy implements IRoutingStrategy {

    private static final Logger LOG = Logger.getLogger(HybridRoutingStrategy.class.getName());

    private final RoutingConfig config;
    private final SnapService snapService;
    private final MatrixService matrixService;
    private final OffRoadCalculator offRoadCalculator;
    private final RoutingCache cache;

    // Estratégias de fallback
    private final EuclideanCorrectedStrategy fallbackCorrected;
    private final EuclideanStrategy fallbackEuclidean;

    public HybridRoutingStrategy(RoutingConfig config, SnapService snapService,
                                  MatrixService matrixService, RoutingCache cache) {
        this.config = config;
        this.snapService = snapService;
        this.matrixService = matrixService;
        this.offRoadCalculator = new OffRoadCalculator(config);
        this.cache = cache;
        this.fallbackCorrected = new EuclideanCorrectedStrategy(config);
        this.fallbackEuclidean = new EuclideanStrategy();
    }

    @Override
    public CostMatrixResult calcularMatriz(List<Coordenada> origens, List<Coordenada> destinos) {
        int nOrig = origens.size();
        int nDest = destinos.size();

        double[][] custos = new double[nOrig][nDest];
        String[][] estrategias = new String[nOrig][nDest];
        Map<String, Coordenada> snapMap = new HashMap<>();

        try {
            // 1. Snap de todos os pontos
            List<SnapResult> snapOrigens = snapComCache(origens);
            List<SnapResult> snapDestinos = snapComCache(destinos);

            // Armazenar mapeamento snap para uso posterior (geometria)
            for (SnapResult sr : snapOrigens) {
                if (!sr.isSemViaProxima()) {
                    snapMap.put(sr.getOriginal().cacheKey(), sr.getSnapped());
                }
            }
            for (SnapResult sr : snapDestinos) {
                if (!sr.isSemViaProxima()) {
                    snapMap.put(sr.getOriginal().cacheKey(), sr.getSnapped());
                }
            }

            // 2. Coletar coordenadas snapped para consulta de matriz
            List<Coordenada> origensSnapped = new ArrayList<>();
            List<Coordenada> destinosSnapped = new ArrayList<>();
            List<Integer> indicesOrigensValidos = new ArrayList<>();
            List<Integer> indicesDestinosValidos = new ArrayList<>();

            for (int i = 0; i < nOrig; i++) {
                if (!snapOrigens.get(i).isSemViaProxima()) {
                    origensSnapped.add(snapOrigens.get(i).getSnapped());
                    indicesOrigensValidos.add(i);
                }
            }
            for (int j = 0; j < nDest; j++) {
                if (!snapDestinos.get(j).isSemViaProxima()) {
                    destinosSnapped.add(snapDestinos.get(j).getSnapped());
                    indicesDestinosValidos.add(j);
                }
            }

            // 3. Consultar matriz on-road (apenas pontos snapped válidos)
            MatrixResult matrixResult = null;
            if (!origensSnapped.isEmpty() && !destinosSnapped.isEmpty()) {
                matrixResult = matrixService.calcular(origensSnapped, destinosSnapped);
            }

            // 4. Calcular custo híbrido para cada par
            for (int i = 0; i < nOrig; i++) {
                SnapResult snapOrig = snapOrigens.get(i);

                for (int j = 0; j < nDest; j++) {
                    SnapResult snapDest = snapDestinos.get(j);

                    // Ambos sem via próxima → fallback euclidiano corrigido
                    if (snapOrig.isSemViaProxima() && snapDest.isSemViaProxima()) {
                        custos[i][j] = offRoadCalculator.distanciaCorrigidaMetros(
                                origens.get(i), destinos.get(j));
                        estrategias[i][j] = "euclidean-corrected";
                        continue;
                    }

                    // Um dos dois sem via → usar euclidiano corrigido para o par
                    if (snapOrig.isSemViaProxima() || snapDest.isSemViaProxima()) {
                        custos[i][j] = offRoadCalculator.distanciaCorrigidaMetros(
                                origens.get(i), destinos.get(j));
                        estrategias[i][j] = "euclidean-corrected";
                        continue;
                    }

                    // Ambos snapped → calcular custo híbrido
                    double offroadOrigem = offRoadCalculator.corrigirDistanciaSnap(
                            snapOrig.getSnappedDistanceMeters());
                    double offroadDestino = offRoadCalculator.corrigirDistanciaSnap(
                            snapDest.getSnappedDistanceMeters());

                    double onroad = 0;
                    if (matrixResult != null) {
                        int mi = indicesOrigensValidos.indexOf(i);
                        int mj = indicesDestinosValidos.indexOf(j);
                        if (mi >= 0 && mj >= 0) {
                            onroad = extrairCustoMatrix(matrixResult, mi, mj);
                        }
                    }

                    custos[i][j] = offroadOrigem + onroad + offroadDestino;
                    estrategias[i][j] = "hybrid";
                }
            }

            LOG.info("Matriz híbrida calculada com sucesso: " + nOrig + "×" + nDest);
            return new CostMatrixResult(custos, estrategias, snapMap);

        } catch (OrsApiException e) {
            LOG.log(Level.WARNING, "Falha na API ORS, usando fallback euclidean-corrected", e);
            try {
                return fallbackCorrected.calcularMatriz(origens, destinos);
            } catch (Exception e2) {
                LOG.log(Level.SEVERE, "Fallback euclidean-corrected falhou, usando euclidean puro", e2);
                return fallbackEuclidean.calcularMatriz(origens, destinos);
            }
        }
    }

    /**
     * Extrai o custo da matriz conforme a métrica configurada.
     */
    private double extrairCustoMatrix(MatrixResult matrix, int i, int j) {
        return switch (config.getCostMetric()) {
            case DISTANCE -> matrix.getDistances()[i][j];
            case DURATION -> matrix.getDurations()[i][j];
            case WEIGHTED -> {
                double w = config.getCostWeightDistance();
                yield w * matrix.getDistances()[i][j] + (1 - w) * matrix.getDurations()[i][j];
            }
        };
    }

    /**
     * Realiza snap com cache: primeiro verifica o cache, depois chama a API
     * apenas para coordenadas não cacheadas.
     */
    private List<SnapResult> snapComCache(List<Coordenada> coordenadas) throws OrsApiException {
        List<SnapResult> resultados = new ArrayList<>(Collections.nCopies(coordenadas.size(), null));
        List<Coordenada> naoCacheadas = new ArrayList<>();
        List<Integer> indicesNaoCacheados = new ArrayList<>();

        for (int i = 0; i < coordenadas.size(); i++) {
            SnapResult cached = cache.getSnap(coordenadas.get(i));
            if (cached != null) {
                resultados.set(i, cached);
            } else {
                naoCacheadas.add(coordenadas.get(i));
                indicesNaoCacheados.add(i);
            }
        }

        if (!naoCacheadas.isEmpty()) {
            List<SnapResult> novos = snapService.snap(naoCacheadas);
            for (int k = 0; k < novos.size(); k++) {
                int idx = indicesNaoCacheados.get(k);
                resultados.set(idx, novos.get(k));
                cache.putSnap(naoCacheadas.get(k), novos.get(k));
            }
        }

        return resultados;
    }

    @Override
    public String getNome() {
        return "hybrid";
    }
}
