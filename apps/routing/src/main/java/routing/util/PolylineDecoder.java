package routing.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Decodifica polylines encoded no formato Google (usado pela ORS API).
 * Baseado no algoritmo de decodificação do Google Maps.
 */
public final class PolylineDecoder {

    private PolylineDecoder() {}

    /**
     * Decodifica uma polyline encoded e retorna lista de coordenadas [lat, lon].
     *
     * @param encoded string encoded da polyline
     * @return lista de coordenadas decodificadas
     */
    public static List<Coordenada> decode(String encoded) {
        List<Coordenada> pontos = new ArrayList<>();
        int index = 0;
        int lat = 0;
        int lon = 0;

        while (index < encoded.length()) {
            int shift = 0;
            int result = 0;
            int b;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1F) << shift;
                shift += 5;
            } while (b >= 0x20);
            lat += (result & 1) != 0 ? ~(result >> 1) : (result >> 1);

            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1F) << shift;
                shift += 5;
            } while (b >= 0x20);
            lon += (result & 1) != 0 ? ~(result >> 1) : (result >> 1);

            pontos.add(new Coordenada(lat / 1e5, lon / 1e5));
        }

        return pontos;
    }
}
