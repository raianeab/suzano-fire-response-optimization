package routing.util;

/**
 * Cálculo de distância geográfica usando a fórmula de Haversine.
 */
public final class Haversine {

    private static final double RAIO_TERRA_KM = 6371.0;
    private static final double RAIO_TERRA_M = 6_371_000.0;

    private Haversine() {}

    /**
     * Calcula a distância em quilômetros entre dois pontos.
     */
    public static double distanciaKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return RAIO_TERRA_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /**
     * Calcula a distância em metros entre dois pontos.
     */
    public static double distanciaMetros(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return RAIO_TERRA_M * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /**
     * Calcula a distância em metros entre duas Coordenadas.
     */
    public static double distanciaMetros(Coordenada a, Coordenada b) {
        return distanciaMetros(a.getLatitude(), a.getLongitude(),
                               b.getLatitude(), b.getLongitude());
    }

    /**
     * Calcula a distância em quilômetros entre duas Coordenadas.
     */
    public static double distanciaKm(Coordenada a, Coordenada b) {
        return distanciaKm(a.getLatitude(), a.getLongitude(),
                           b.getLatitude(), b.getLongitude());
    }
}
