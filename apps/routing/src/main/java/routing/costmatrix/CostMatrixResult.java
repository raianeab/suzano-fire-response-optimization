package routing.costmatrix;

import routing.util.Coordenada;

import java.util.Map;

/**
 * Resultado da construção da matriz de custos.
 * Contém a matriz e metadados sobre o cálculo.
 */
public class CostMatrixResult {

    private final double[][] custos;
    private final String[][] estrategiasUsadas;
    private final Map<String, Coordenada> snapMap;

    /**
     * @param custos              matriz de custos [n_origens][n_destinos]
     * @param estrategiasUsadas   estratégia efetiva usada para cada par [i][j]
     * @param snapMap             mapeamento cacheKey(original) → coordenada snapped
     */
    public CostMatrixResult(double[][] custos, String[][] estrategiasUsadas,
                            Map<String, Coordenada> snapMap) {
        this.custos = custos;
        this.estrategiasUsadas = estrategiasUsadas;
        this.snapMap = snapMap;
    }

    public double[][] getCustos() { return custos; }
    public String[][] getEstrategiasUsadas() { return estrategiasUsadas; }
    public Map<String, Coordenada> getSnapMap() { return snapMap; }

    /**
     * Retorna o custo entre a origem i e o destino j.
     */
    public double getCusto(int i, int j) { return custos[i][j]; }

    /**
     * Retorna a estratégia usada para o par (i, j).
     */
    public String getEstrategiaUsada(int i, int j) { return estrategiasUsadas[i][j]; }

    /**
     * Imprime um resumo da matriz para debug.
     */
    public void imprimirResumo() {
        int total = custos.length * (custos.length > 0 ? custos[0].length : 0);
        int hybrid = 0, corrected = 0, euclidean = 0;

        for (String[] row : estrategiasUsadas) {
            for (String s : row) {
                switch (s) {
                    case "hybrid" -> hybrid++;
                    case "euclidean-corrected" -> corrected++;
                    case "euclidean" -> euclidean++;
                }
            }
        }

        System.out.printf("  Matriz de custos: %d×%d (%d pares)%n",
                custos.length, custos.length > 0 ? custos[0].length : 0, total);
        System.out.printf("  Estratégias: hybrid=%d, euclidean-corrected=%d, euclidean=%d%n",
                hybrid, corrected, euclidean);
    }
}
