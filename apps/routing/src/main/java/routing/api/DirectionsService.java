package routing.api;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import routing.config.RoutingConfig;
import routing.util.Coordenada;
import routing.util.PolylineDecoder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Serviço de consulta de geometria de rotas (polyline) via API ORS Directions.
 */
public class DirectionsService {

    private static final Logger LOG = Logger.getLogger(DirectionsService.class.getName());
    private static final Gson GSON = new Gson();

    private static final String OSRM_BASE = "http://router.project-osrm.org/route/v1/driving";

    private final OpenRouteServiceClient client;
    private final HttpClient httpClient;
    private final Map<String, DirectionsResult> cache = new HashMap<>();

    /**
     * Cria o serviço de direções com o cliente ORS e um HttpClient para fallback OSRM.
     *
     * @param client cliente HTTP configurado para a API ORS
     */
    public DirectionsService(OpenRouteServiceClient client) {
        this.client = client;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Resultado de uma consulta de direções.
     */
    public static class DirectionsResult {
        private final List<Coordenada> polyline;
        private final double distanceMeters;
        private final double durationSeconds;

        /**
         * Cria um resultado de direções com geometria e métricas da rota.
         *
         * @param polyline        lista de coordenadas que formam a geometria da rota
         * @param distanceMeters  distância total da rota em metros
         * @param durationSeconds duração estimada da rota em segundos
         */
        public DirectionsResult(List<Coordenada> polyline, double distanceMeters, double durationSeconds) {
            this.polyline = polyline;
            this.distanceMeters = distanceMeters;
            this.durationSeconds = durationSeconds;
        }

        /** @return lista de coordenadas que compõem a geometria da rota */
        public List<Coordenada> getPolyline() { return polyline; }

        /** @return distância total da rota em metros */
        public double getDistanceMeters() { return distanceMeters; }

        /** @return duração estimada da rota em segundos */
        public double getDurationSeconds() { return durationSeconds; }
    }

    /**
     * Consulta a rota entre dois pontos. Tenta ORS primeiro; se falhar, usa OSRM.
     * Resultados são cacheados por par de coordenadas para evitar chamadas duplicadas.
     */
    public DirectionsResult consultar(Coordenada origem, Coordenada destino)
            throws OrsApiException {

        String cacheKey = origem.cacheKey() + "|" + destino.cacheKey();
        DirectionsResult cached = cache.get(cacheKey);
        if (cached != null) return cached;

        DirectionsResult result;
        try {
            result = consultarORS(origem, destino);
        } catch (OrsApiException e) {
            LOG.warning("ORS directions indisponível, usando OSRM: " + e.getMessage());
            result = consultarOSRM(origem, destino);
        }

        cache.put(cacheKey, result);
        return result;
    }

    /**
     * Consulta a geometria da rota entre dois pontos diretamente via API ORS Directions.
     *
     * @param origem  coordenada de origem
     * @param destino coordenada de destino
     * @return resultado com polyline, distância e duração
     * @throws OrsApiException se a API ORS não retornar rota válida
     */
    private DirectionsResult consultarORS(Coordenada origem, Coordenada destino)
            throws OrsApiException {

        JsonObject body = new JsonObject();
        JsonArray coordinates = new JsonArray();
        JsonArray orig = new JsonArray();
        orig.add(origem.getLongitude()); orig.add(origem.getLatitude());
        coordinates.add(orig);
        JsonArray dest = new JsonArray();
        dest.add(destino.getLongitude()); dest.add(destino.getLatitude());
        coordinates.add(dest);
        body.add("coordinates", coordinates);

        String responseBody = client.post(client.endpointComProfile("/directions"), GSON.toJson(body));
        JsonObject response = GSON.fromJson(responseBody, JsonObject.class);
        JsonArray routes = response.getAsJsonArray("routes");
        if (routes == null || routes.isEmpty())
            throw new OrsApiException("Nenhuma rota ORS entre " + origem + " e " + destino);

        JsonObject route = routes.get(0).getAsJsonObject();
        List<Coordenada> polyline = PolylineDecoder.decode(route.get("geometry").getAsString());
        JsonObject summary = route.getAsJsonObject("summary");
        return new DirectionsResult(polyline, summary.get("distance").getAsDouble(),
                summary.get("duration").getAsDouble());
    }

    /**
     * Consulta a geometria da rota via OSRM público como fallback quando ORS falha.
     *
     * @param origem  coordenada de origem
     * @param destino coordenada de destino
     * @return resultado com polyline, distância e duração
     * @throws OrsApiException se o OSRM também falhar
     */
    private DirectionsResult consultarOSRM(Coordenada origem, Coordenada destino)
            throws OrsApiException {

        String url = String.format("%s/%.6f,%.6f;%.6f,%.6f?overview=full&geometries=polyline",
                OSRM_BASE,
                origem.getLongitude(), origem.getLatitude(),
                destino.getLongitude(), destino.getLatitude());

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200)
                throw new OrsApiException("OSRM retornou HTTP " + response.statusCode());

            JsonObject json = GSON.fromJson(response.body(), JsonObject.class);
            if (!"Ok".equals(json.get("code").getAsString()))
                throw new OrsApiException("OSRM code: " + json.get("code").getAsString());

            JsonObject route = json.getAsJsonArray("routes").get(0).getAsJsonObject();
            JsonObject leg = route.getAsJsonArray("legs").get(0).getAsJsonObject();
            List<Coordenada> polyline = PolylineDecoder.decode(route.get("geometry").getAsString());
            return new DirectionsResult(polyline, leg.get("distance").getAsDouble(),
                    leg.get("duration").getAsDouble());

        } catch (IOException | InterruptedException e) {
            throw new OrsApiException("Erro OSRM: " + e.getMessage(), e);
        }
    }
}
