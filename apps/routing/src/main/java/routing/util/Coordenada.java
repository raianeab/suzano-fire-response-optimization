package routing.util;

import java.util.Objects;

/**
 * Representação imutável de uma coordenada geográfica.
 * Internamente armazena em (latitude, longitude).
 */
public class Coordenada {

    private final double latitude;
    private final double longitude;

    public Coordenada(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    /**
     * Retorna no formato [longitude, latitude] exigido pela API ORS.
     */
    public double[] toLonLat() {
        return new double[]{ longitude, latitude };
    }

    /**
     * Cria a partir do formato [longitude, latitude] da API ORS.
     */
    public static Coordenada fromLonLat(double lon, double lat) {
        return new Coordenada(lat, lon);
    }

    /**
     * Arredonda para 5 casas decimais (precisão ~1m), útil para chaves de cache.
     */
    public String cacheKey() {
        return String.format("%.5f,%.5f", latitude, longitude);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordenada c)) return false;
        return Double.compare(c.latitude, latitude) == 0
                && Double.compare(c.longitude, longitude) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude);
    }

    @Override
    public String toString() {
        return String.format("(%f, %f)", latitude, longitude);
    }
}
