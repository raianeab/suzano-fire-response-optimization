package routing.api;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import routing.config.RoutingConfig;
import routing.util.Coordenada;

import java.util.List;
import java.util.logging.Logger;

/**
 * Serviço de consulta da matriz de distâncias/durações via API ORS.
 */
public class MatrixService {

    private static final Logger LOG = Logger.getLogger(MatrixService.class.getName());
    private static final Gson GSON = new Gson();

    private final OpenRouteServiceClient client;
    private final RoutingConfig config;

    /**
     * Cria o serviço de matriz de distâncias com o cliente ORS e configurações.
     *
     * @param client cliente HTTP configurado para a API ORS
     * @param config configurações do módulo de routing (inclui limite de pontos)
     */
    public MatrixService(OpenRouteServiceClient client, RoutingConfig config) {
        this.client = client;
        this.config = config;
    }

    /**
     * Resultado da consulta de matriz.
     */
    public static class MatrixResult {
        private final double[][] distances; // metros
        private final double[][] durations; // segundos

        /**
         * Cria o resultado da matriz com as matrizes de distância e duração.
         *
         * @param distances matriz de distâncias em metros [origens][destinos]
         * @param durations matriz de durações em segundos [origens][destinos]
         */
        public MatrixResult(double[][] distances, double[][] durations) {
            this.distances = distances;
            this.durations = durations;
        }

        /** @return matriz de distâncias em metros [origens][destinos] */
        public double[][] getDistances() { return distances; }

        /** @return matriz de durações em segundos [origens][destinos] */
        public double[][] getDurations() { return durations; }
    }

    /**
     * Consulta a matriz de distâncias e durações entre origens e destinos.
     * Os pontos devem ser coordenadas já snapped (na malha viária).
     *
     * @param origens   coordenadas das origens (recursos/clusters snapped)
     * @param destinos  coordenadas dos destinos (UPs snapped)
     * @return resultado com matrizes de distância e duração
     * @throws OrsApiException se a API falhar
     */
    public MatrixResult calcular(List<Coordenada> origens, List<Coordenada> destinos)
            throws OrsApiException {

        int totalPontos = origens.size() + destinos.size();
        if (totalPontos > config.getMatrixMaxPoints()) {
            LOG.info("Total de pontos (" + totalPontos + ") excede limite ("
                    + config.getMatrixMaxPoints() + "). Usando batching.");
            return calcularComBatching(origens, destinos);
        }

        return calcularDireto(origens, destinos);
    }

    /**
     * Realiza a consulta direta à API ORS Matrix com todas as origens e destinos
     * em uma única requisição.
     *
     * @param origens  coordenadas das origens
     * @param destinos coordenadas dos destinos
     * @return resultado com matrizes de distância e duração
     * @throws OrsApiException se a API falhar
     */
    private MatrixResult calcularDireto(List<Coordenada> origens, List<Coordenada> destinos)
            throws OrsApiException {

        JsonObject body = new JsonObject();

        // Locations: origens primeiro, depois destinos
        JsonArray locations = new JsonArray();
        for (Coordenada c : origens) {
            JsonArray lonLat = new JsonArray();
            lonLat.add(c.getLongitude());
            lonLat.add(c.getLatitude());
            locations.add(lonLat);
        }
        for (Coordenada c : destinos) {
            JsonArray lonLat = new JsonArray();
            lonLat.add(c.getLongitude());
            lonLat.add(c.getLatitude());
            locations.add(lonLat);
        }
        body.add("locations", locations);

        // Sources: índices das origens
        JsonArray sources = new JsonArray();
        for (int i = 0; i < origens.size(); i++) sources.add(i);
        body.add("sources", sources);

        // Destinations: índices dos destinos
        JsonArray destinations = new JsonArray();
        for (int i = 0; i < destinos.size(); i++) destinations.add(origens.size() + i);
        body.add("destinations", destinations);

        // Métricas
        JsonArray metrics = new JsonArray();
        metrics.add("distance");
        metrics.add("duration");
        body.add("metrics", metrics);

        String endpoint = client.endpointComProfile("/matrix");
        String responseBody = client.post(endpoint, GSON.toJson(body));

        JsonObject response = GSON.fromJson(responseBody, JsonObject.class);

        double[][] distances = parseMatrix(response.getAsJsonArray("distances"));
        double[][] durations = parseMatrix(response.getAsJsonArray("durations"));

        return new MatrixResult(distances, durations);
    }

    /**
     * Divide a consulta em sub-matrizes quando o total de pontos excede o limite da API.
     * Itera em lotes de origens e destinos, montando a matriz final por concatenação.
     *
     * @param origens  coordenadas das origens
     * @param destinos coordenadas dos destinos
     * @return resultado com matrizes de distância e duração consolidadas
     * @throws OrsApiException se alguma sub-consulta falhar
     */
    private MatrixResult calcularComBatching(List<Coordenada> origens, List<Coordenada> destinos)
            throws OrsApiException {

        double[][] allDistances = new double[origens.size()][destinos.size()];
        double[][] allDurations = new double[origens.size()][destinos.size()];

        int maxOrigens = Math.max(1, config.getMatrixMaxPoints() / 2);
        int maxDestinos = config.getMatrixMaxPoints() - maxOrigens;

        for (int oi = 0; oi < origens.size(); oi += maxOrigens) {
            int oEnd = Math.min(oi + maxOrigens, origens.size());
            List<Coordenada> batchOrigens = origens.subList(oi, oEnd);

            for (int di = 0; di < destinos.size(); di += maxDestinos) {
                int dEnd = Math.min(di + maxDestinos, destinos.size());
                List<Coordenada> batchDestinos = destinos.subList(di, dEnd);

                MatrixResult batch = calcularDireto(batchOrigens, batchDestinos);

                for (int i = 0; i < batchOrigens.size(); i++) {
                    for (int j = 0; j < batchDestinos.size(); j++) {
                        allDistances[oi + i][di + j] = batch.getDistances()[i][j];
                        allDurations[oi + i][di + j] = batch.getDurations()[i][j];
                    }
                }
            }
        }

        return new MatrixResult(allDistances, allDurations);
    }

    /**
     * Converte um JsonArray bidimensional da resposta ORS em uma matriz double[][].
     *
     * @param matrixJson array JSON contendo as linhas da matriz
     * @return matriz double[][] com os valores da resposta
     */
    private double[][] parseMatrix(JsonArray matrixJson) {
        int rows = matrixJson.size();
        double[][] matrix = new double[rows][];
        for (int i = 0; i < rows; i++) {
            JsonArray row = matrixJson.get(i).getAsJsonArray();
            matrix[i] = new double[row.size()];
            for (int j = 0; j < row.size(); j++) {
                matrix[i][j] = row.get(j).getAsDouble();
            }
        }
        return matrix;
    }
}
