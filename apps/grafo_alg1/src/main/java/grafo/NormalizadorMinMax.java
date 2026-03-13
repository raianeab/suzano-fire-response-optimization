package grafo;

/**
 * Classe utilitária para normalização de valores usando a técnica Min-Max scaling.
 * Normaliza valores para o intervalo [0, 1].
 */
public class NormalizadorMinMax {
    
    /**
     * Normaliza um valor para o intervalo [0, 1] usando Min-Max scaling.
     * Fórmula: (valor - mínimo) / (máximo - mínimo)
     * 
     * @param valor O valor a ser normalizado
     * @param minimo O valor mínimo do intervalo original
     * @param maximo O valor máximo do intervalo original
     * @return O valor normalizado no intervalo [0, 1]
     * @throws IllegalArgumentException Se mínimo >= máximo
     */
    public static double normalizar(double valor, double minimo, double maximo) {
        if (minimo >= maximo) {
            throw new IllegalArgumentException(
                "Mínimo deve ser menor que máximo. Mínimo: " + minimo + ", Máximo: " + maximo
            );
        }
        
        // Se valor está fora do intervalo, limitar aos extremos
        valor = Math.max(minimo, Math.min(maximo, valor));
        
        // Aplicar fórmula de normalização
        return (valor - minimo) / (maximo - minimo);
    }
    
    /**
     * Desnormaliza um valor do intervalo [0, 1] para o intervalo original.
     * Fórmula: valor_normalizado * (máximo - mínimo) + mínimo
     * 
     * @param valorNormalizado O valor normalizado no intervalo [0, 1]
     * @param minimo O valor mínimo do intervalo original
     * @param maximo O valor máximo do intervalo original
     * @return O valor desnormalizado no intervalo original
     */
    public static double desnormalizar(double valorNormalizado, double minimo, double maximo) {
        return valorNormalizado * (maximo - minimo) + minimo;
    }
}
