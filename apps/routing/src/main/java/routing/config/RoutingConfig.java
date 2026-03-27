package routing.config;

/**
 * Configurações centrais do módulo de routing.
 * Valores podem ser sobrescritos via variáveis de ambiente.
 */
public class RoutingConfig {

    // --- API OpenRouteService ---
    private String orsApiKey;
    private String orsProfile = "driving-car";
    private String orsBaseUrl = "https://api.openrouteservice.org/v2";

    // --- Métrica de custo ---
    private CostMetric costMetric = CostMetric.DISTANCE;
    private double costWeightDistance = 0.6;

    // --- Fatores de correção rural ---
    private double ruralCorrectionFactor = 1.3;
    private double farmInternalCorrectionFactor = 1.4;
    private double offroadSpeedKmh = 30.0;

    // --- Snapping ---
    private int snapRadiusMeters = 5000;
    private int snapOffroadThresholdMeters = 2000;

    // --- Estratégia ---
    private CostStrategy costStrategy = CostStrategy.HYBRID;

    // --- Resiliência ---
    private int apiTimeoutMs = 10000;
    private int apiMaxRetries = 2;

    // --- Batching (limite da API gratuita: 50 pontos) ---
    private int matrixMaxPoints = 50;

    public enum CostMetric {
        DISTANCE, DURATION, WEIGHTED
    }

    public enum CostStrategy {
        EUCLIDEAN, EUCLIDEAN_CORRECTED, HYBRID
    }

    /**
     * Carrega configurações a partir de variáveis de ambiente,
     * usando os valores padrão quando a variável não estiver definida.
     */
    public static RoutingConfig fromEnv() {
        RoutingConfig config = new RoutingConfig();

        config.orsApiKey = env("ORS_API_KEY", "");
        config.orsProfile = env("ORS_PROFILE", config.orsProfile);
        config.orsBaseUrl = env("ORS_BASE_URL", config.orsBaseUrl);

        String metric = env("COST_METRIC", "distance").toUpperCase();
        config.costMetric = CostMetric.valueOf(metric);
        config.costWeightDistance = Double.parseDouble(env("COST_WEIGHT_DISTANCE", "0.6"));

        config.ruralCorrectionFactor = Double.parseDouble(env("RURAL_CORRECTION_FACTOR", "1.3"));
        config.farmInternalCorrectionFactor = Double.parseDouble(env("FARM_INTERNAL_CORRECTION_FACTOR", "1.4"));
        config.offroadSpeedKmh = Double.parseDouble(env("OFFROAD_SPEED_KMH", "30"));

        config.snapRadiusMeters = Integer.parseInt(env("SNAP_RADIUS_METERS", "5000"));
        config.snapOffroadThresholdMeters = Integer.parseInt(env("SNAP_OFFROAD_THRESHOLD_METERS", "2000"));

        String strategy = env("COST_STRATEGY", "hybrid").toUpperCase().replace("-", "_");
        config.costStrategy = CostStrategy.valueOf(strategy);

        config.apiTimeoutMs = Integer.parseInt(env("API_TIMEOUT_MS", "10000"));
        config.apiMaxRetries = Integer.parseInt(env("API_MAX_RETRIES", "2"));
        config.matrixMaxPoints = Integer.parseInt(env("MATRIX_MAX_POINTS", "50"));

        return config;
    }

    /**
     * Lê o valor de uma variável de ambiente ou propriedade do sistema.
     * Retorna o valor padrão se a variável não estiver definida ou for vazia.
     *
     * @param key          nome da variável de ambiente
     * @param defaultValue valor padrão caso a variável não esteja definida
     * @return valor da variável ou o padrão
     */
    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) value = System.getProperty(key);
        return (value != null && !value.isBlank()) ? value : defaultValue;
    }

    // --- Getters ---

    /** @return chave de autenticação da API ORS */
    public String getOrsApiKey() { return orsApiKey; }

    /** @return profile de roteamento ORS (ex: "driving-car") */
    public String getOrsProfile() { return orsProfile; }

    /** @return URL base da API ORS */
    public String getOrsBaseUrl() { return orsBaseUrl; }

    /** @return métrica de custo utilizada (DISTANCE, DURATION ou WEIGHTED) */
    public CostMetric getCostMetric() { return costMetric; }

    /** @return peso da distância no custo ponderado (entre 0 e 1) */
    public double getCostWeightDistance() { return costWeightDistance; }

    /** @return fator de correção para vias rurais */
    public double getRuralCorrectionFactor() { return ruralCorrectionFactor; }

    /** @return fator de correção para vias internas de fazenda */
    public double getFarmInternalCorrectionFactor() { return farmInternalCorrectionFactor; }

    /** @return velocidade estimada em km/h para trechos off-road */
    public double getOffroadSpeedKmh() { return offroadSpeedKmh; }

    /** @return raio máximo em metros para snap de coordenadas à malha viária */
    public int getSnapRadiusMeters() { return snapRadiusMeters; }

    /** @return distância em metros acima da qual um ponto é considerado off-road */
    public int getSnapOffroadThresholdMeters() { return snapOffroadThresholdMeters; }

    /** @return estratégia de cálculo de custo (EUCLIDEAN, EUCLIDEAN_CORRECTED ou HYBRID) */
    public CostStrategy getCostStrategy() { return costStrategy; }

    /** @return timeout em milissegundos para chamadas à API */
    public int getApiTimeoutMs() { return apiTimeoutMs; }

    /** @return número máximo de retentativas em caso de falha na API */
    public int getApiMaxRetries() { return apiMaxRetries; }

    /** @return número máximo de pontos por requisição à API Matrix */
    public int getMatrixMaxPoints() { return matrixMaxPoints; }

    // --- Setters (para configuração programática e testes) ---

    /** @param orsApiKey chave de autenticação da API ORS */
    public void setOrsApiKey(String orsApiKey) { this.orsApiKey = orsApiKey; }

    /** @param orsProfile profile de roteamento ORS */
    public void setOrsProfile(String orsProfile) { this.orsProfile = orsProfile; }

    /** @param orsBaseUrl URL base da API ORS */
    public void setOrsBaseUrl(String orsBaseUrl) { this.orsBaseUrl = orsBaseUrl; }

    /** @param costMetric métrica de custo a utilizar */
    public void setCostMetric(CostMetric costMetric) { this.costMetric = costMetric; }

    /** @param costWeightDistance peso da distância no custo ponderado */
    public void setCostWeightDistance(double costWeightDistance) { this.costWeightDistance = costWeightDistance; }

    /** @param ruralCorrectionFactor fator de correção para vias rurais */
    public void setRuralCorrectionFactor(double ruralCorrectionFactor) { this.ruralCorrectionFactor = ruralCorrectionFactor; }

    /** @param farmInternalCorrectionFactor fator de correção para vias internas de fazenda */
    public void setFarmInternalCorrectionFactor(double farmInternalCorrectionFactor) { this.farmInternalCorrectionFactor = farmInternalCorrectionFactor; }

    /** @param offroadSpeedKmh velocidade estimada em km/h para trechos off-road */
    public void setOffroadSpeedKmh(double offroadSpeedKmh) { this.offroadSpeedKmh = offroadSpeedKmh; }

    /** @param snapRadiusMeters raio máximo em metros para snap à malha viária */
    public void setSnapRadiusMeters(int snapRadiusMeters) { this.snapRadiusMeters = snapRadiusMeters; }

    /** @param snapOffroadThresholdMeters distância em metros para classificar ponto como off-road */
    public void setSnapOffroadThresholdMeters(int snapOffroadThresholdMeters) { this.snapOffroadThresholdMeters = snapOffroadThresholdMeters; }

    /** @param costStrategy estratégia de cálculo de custo */
    public void setCostStrategy(CostStrategy costStrategy) { this.costStrategy = costStrategy; }

    /** @param apiTimeoutMs timeout em milissegundos para chamadas à API */
    public void setApiTimeoutMs(int apiTimeoutMs) { this.apiTimeoutMs = apiTimeoutMs; }

    /** @param apiMaxRetries número máximo de retentativas em falha na API */
    public void setApiMaxRetries(int apiMaxRetries) { this.apiMaxRetries = apiMaxRetries; }

    /** @param matrixMaxPoints número máximo de pontos por requisição à API Matrix */
    public void setMatrixMaxPoints(int matrixMaxPoints) { this.matrixMaxPoints = matrixMaxPoints; }
}
