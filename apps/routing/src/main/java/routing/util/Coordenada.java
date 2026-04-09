package routing.util;

import java.util.Locale;
import java.util.Objects;

/**
 * Representação imutável de uma coordenada geográfica.
 * Internamente armazena em (latitude, longitude).
 */
public class Coordenada {

    private final double latitude;
    private final double longitude;

    /**
     * Cria uma coordenada geográfica imutável.
     *
     * @param latitude  latitude em graus decimais
     * @param longitude longitude em graus decimais
     */
    public Coordenada(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /** @return latitude em graus decimais */
    public double getLatitude() { return latitude; }

    /** @return longitude em graus decimais */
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
        return String.format(Locale.ROOT, "%.5f,%.5f", latitude, longitude);
    }

    /**
     * Compara duas coordenadas por igualdade exata de latitude e longitude.
     *
     * @param o objeto a comparar
     * @return true se ambas as coordenadas forem iguais
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordenada c)) return false;
        return Double.compare(c.latitude, latitude) == 0
                && Double.compare(c.longitude, longitude) == 0;
    }

    /**
     * Retorna o hash code baseado em latitude e longitude.
     *
     * @return hash code da coordenada
     */
    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude);
    }

    /**
     * Retorna a coordenada no formato "(latitude, longitude)".
     *
     * @return representação textual da coordenada
     */
    @Override
    public String toString() {
        return String.format("(%f, %f)", latitude, longitude);
    }
}
