package grafo;

/**
 * Classe utilitária para cálculo de distância entre dois pontos geográficos
 * usando a fórmula de Haversine.
 */
public class Haversine {
    
    // Raio da Terra em quilômetros
    private static final double RAIO_TERRA_KM = 6371.0;
    
    /**
     * Calcula a distância em quilômetros entre dois pontos geográficos.
     * 
     * @param lat1 Latitude do primeiro ponto em graus
     * @param lon1 Longitude do primeiro ponto em graus
     * @param lat2 Latitude do segundo ponto em graus
     * @param lon2 Longitude do segundo ponto em graus
     * @return Distância em quilômetros
     */
    public static double calcularDistancia(double lat1, double lon1, double lat2, double lon2) {
        // Converter de graus para radianos
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        // Converter latitudes para radianos
        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);
        
        // Aplicar fórmula de Haversine
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.sin(dLon / 2) * Math.sin(dLon / 2) * 
                   Math.cos(lat1) * Math.cos(lat2);
        
        double c = 2 * Math.asin(Math.sqrt(a));
        
        // Retornar distância em km
        return RAIO_TERRA_KM * c;
    }
}
