package routing.strategy;

import routing.costmatrix.CostMatrixResult;
import routing.util.Coordenada;
import routing.util.Haversine;

import java.util.Collections;
import java.util.List;

/**
 * Estratégia euclidiana pura: distância Haversine (linha reta) em metros.
 * Fallback final — sempre funciona, sem dependência de API externa.
 */
public class EuclideanStrategy implements IRoutingStrategy {

    @Override
    public CostMatrixResult calcularMatriz(List<Coordenada> origens, List<Coordenada> destinos) {
        int nOrig = origens.size();
        int nDest = destinos.size();

        double[][] custos = new double[nOrig][nDest];
        String[][] estrategias = new String[nOrig][nDest];

        for (int i = 0; i < nOrig; i++) {
            for (int j = 0; j < nDest; j++) {
                custos[i][j] = Haversine.distanciaMetros(origens.get(i), destinos.get(j));
                estrategias[i][j] = "euclidean";
            }
        }

        return new CostMatrixResult(custos, estrategias, Collections.emptyMap());
    }

    @Override
    public String getNome() {
        return "euclidean";
    }
}
