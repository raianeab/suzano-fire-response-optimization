package routing.strategy;

import routing.config.RoutingConfig;
import routing.costmatrix.CostMatrixResult;
import routing.costmatrix.OffRoadCalculator;
import routing.util.Coordenada;

import java.util.Collections;
import java.util.List;

/**
 * Estratégia euclidiana corrigida: distância Haversine × fator de correção rural.
 * Melhoria rápida sobre a euclidiana pura, sem necessidade de API externa.
 */
public class EuclideanCorrectedStrategy implements IRoutingStrategy {

    private final OffRoadCalculator calculator;

    public EuclideanCorrectedStrategy(RoutingConfig config) {
        this.calculator = new OffRoadCalculator(config);
    }

    @Override
    public CostMatrixResult calcularMatriz(List<Coordenada> origens, List<Coordenada> destinos) {
        int nOrig = origens.size();
        int nDest = destinos.size();

        double[][] custos = new double[nOrig][nDest];
        String[][] estrategias = new String[nOrig][nDest];

        for (int i = 0; i < nOrig; i++) {
            for (int j = 0; j < nDest; j++) {
                custos[i][j] = calculator.distanciaCorrigidaMetros(origens.get(i), destinos.get(j));
                estrategias[i][j] = "euclidean-corrected";
            }
        }

        return new CostMatrixResult(custos, estrategias, Collections.emptyMap());
    }

    @Override
    public String getNome() {
        return "euclidean-corrected";
    }
}
