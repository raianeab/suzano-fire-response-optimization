package routing.strategy;

import routing.costmatrix.CostMatrixResult;
import routing.util.Coordenada;

import java.util.List;

/**
 * Interface Strategy para cálculo de matriz de custos.
 * Permite alternar entre diferentes estratégias de cálculo
 * sem alterar a lógica dos algoritmos de alocação.
 */
public interface IRoutingStrategy {

    /**
     * Calcula a matriz de custos entre origens e destinos.
     *
     * @param origens  coordenadas dos recursos/clusters
     * @param destinos coordenadas das UPs/ocorrências
     * @return resultado contendo a matriz de custos e metadados
     */
    CostMatrixResult calcularMatriz(List<Coordenada> origens, List<Coordenada> destinos);

    /**
     * Retorna o nome da estratégia.
     */
    String getNome();
}
