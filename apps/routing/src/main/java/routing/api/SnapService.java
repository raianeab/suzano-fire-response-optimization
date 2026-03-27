package routing.api;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import routing.config.RoutingConfig;
import routing.util.Coordenada;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Serviço de snapping: encontra o ponto mais próximo na malha viária
 * para cada coordenada fornecida.
 */
public class SnapService {

    private static final Logger LOG = Logger.getLogger(SnapService.class.getName());
    private static final Gson GSON = new Gson();

    private final OpenRouteServiceClient client;
    private final RoutingConfig config;

    public SnapService(OpenRouteServiceClient client, RoutingConfig config) {
        this.client = client;
        this.config = config;
    }

    /**
     * Resultado do snap de um ponto.
     */
    public static class SnapResult {
        private final Coordenada original;
        private final Coordenada snapped;
        private final double snappedDistanceMeters;
        private final boolean offroad;
        private final boolean semViaProxima;

        public SnapResult(Coordenada original, Coordenada snapped,
                          double snappedDistanceMeters, boolean offroad, boolean semViaProxima) {
            this.original = original;
            this.snapped = snapped;
            this.snappedDistanceMeters = snappedDistanceMeters;
            this.offroad = offroad;
            this.semViaProxima = semViaProxima;
        }

        public Coordenada getOriginal() { return original; }
        public Coordenada getSnapped() { return snapped; }
        public double getSnappedDistanceMeters() { return snappedDistanceMeters; }
        public boolean isOffroad() { return offroad; }
        public boolean isSemViaProxima() { return semViaProxima; }

        /**
         * Retorna a coordenada efetiva: snapped se disponível, original caso contrário.
         */
        public Coordenada getCoordenadaEfetiva() {
            return semViaProxima ? original : snapped;
        }
    }

    /**
     * Realiza o snap de uma lista de coordenadas à malha viária.
     *
     * @param coordenadas lista de coordenadas para snap
     * @return lista de resultados de snap (mesma ordem da entrada)
     * @throws OrsApiException se a API falhar
     */
    public List<SnapResult> snap(List<Coordenada> coordenadas) throws OrsApiException {
        JsonObject body = new JsonObject();
        JsonArray locations = new JsonArray();
        for (Coordenada c : coordenadas) {
            JsonArray lonLat = new JsonArray();
            lonLat.add(c.getLongitude());
            lonLat.add(c.getLatitude());
            locations.add(lonLat);
        }
        body.add("locations", locations);
        body.addProperty("radius", config.getSnapRadiusMeters());

        String endpoint = client.endpointComProfile("/snap");
        String responseBody = client.post(endpoint, GSON.toJson(body));

        JsonObject response = GSON.fromJson(responseBody, JsonObject.class);
        JsonArray locs = response.getAsJsonArray("locations");

        List<SnapResult> resultados = new ArrayList<>();
        for (int i = 0; i < coordenadas.size(); i++) {
            Coordenada original = coordenadas.get(i);
            JsonElement elem = locs.get(i);

            if (elem.isJsonNull() || !elem.isJsonObject()) {
                LOG.warning("Ponto sem via próxima (null snap): " + original);
                resultados.add(new SnapResult(original, null, 0, true, true));
                continue;
            }

            JsonObject loc = elem.getAsJsonObject();
            JsonElement locationElem = loc.get("location");

            if (locationElem == null || locationElem.isJsonNull()) {
                LOG.warning("Ponto sem via próxima: " + original);
                resultados.add(new SnapResult(original, null, 0, true, true));
                continue;
            }

            JsonArray snappedCoord = locationElem.getAsJsonArray();
            double lon = snappedCoord.get(0).getAsDouble();
            double lat = snappedCoord.get(1).getAsDouble();
            Coordenada snapped = Coordenada.fromLonLat(lon, lat);

            double snapDist = loc.has("snapped_distance") && !loc.get("snapped_distance").isJsonNull()
                    ? loc.get("snapped_distance").getAsDouble()
                    : 0;

            boolean offroad = snapDist > config.getSnapOffroadThresholdMeters();

            if (offroad) {
                LOG.info(String.format("Ponto off-road significativo (%.0fm): %s", snapDist, original));
            }

            resultados.add(new SnapResult(original, snapped, snapDist, offroad, false));
        }

        return resultados;
    }
}
