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

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) value = System.getProperty(key);
        return (value != null && !value.isBlank()) ? value : defaultValue;
    }

    // --- Getters ---

    public String getOrsApiKey() { return orsApiKey; }
    public String getOrsProfile() { return orsProfile; }
    public String getOrsBaseUrl() { return orsBaseUrl; }
    public CostMetric getCostMetric() { return costMetric; }
    public double getCostWeightDistance() { return costWeightDistance; }
    public double getRuralCorrectionFactor() { return ruralCorrectionFactor; }
    public double getFarmInternalCorrectionFactor() { return farmInternalCorrectionFactor; }
    public double getOffroadSpeedKmh() { return offroadSpeedKmh; }
    public int getSnapRadiusMeters() { return snapRadiusMeters; }
    public int getSnapOffroadThresholdMeters() { return snapOffroadThresholdMeters; }
    public CostStrategy getCostStrategy() { return costStrategy; }
    public int getApiTimeoutMs() { return apiTimeoutMs; }
    public int getApiMaxRetries() { return apiMaxRetries; }
    public int getMatrixMaxPoints() { return matrixMaxPoints; }

    // --- Setters (para configuração programática e testes) ---

    public void setOrsApiKey(String orsApiKey) { this.orsApiKey = orsApiKey; }
    public void setOrsProfile(String orsProfile) { this.orsProfile = orsProfile; }
    public void setOrsBaseUrl(String orsBaseUrl) { this.orsBaseUrl = orsBaseUrl; }
    public void setCostMetric(CostMetric costMetric) { this.costMetric = costMetric; }
    public void setCostWeightDistance(double costWeightDistance) { this.costWeightDistance = costWeightDistance; }
    public void setRuralCorrectionFactor(double ruralCorrectionFactor) { this.ruralCorrectionFactor = ruralCorrectionFactor; }
    public void setFarmInternalCorrectionFactor(double farmInternalCorrectionFactor) { this.farmInternalCorrectionFactor = farmInternalCorrectionFactor; }
    public void setOffroadSpeedKmh(double offroadSpeedKmh) { this.offroadSpeedKmh = offroadSpeedKmh; }
    public void setSnapRadiusMeters(int snapRadiusMeters) { this.snapRadiusMeters = snapRadiusMeters; }
    public void setSnapOffroadThresholdMeters(int snapOffroadThresholdMeters) { this.snapOffroadThresholdMeters = snapOffroadThresholdMeters; }
    public void setCostStrategy(CostStrategy costStrategy) { this.costStrategy = costStrategy; }
    public void setApiTimeoutMs(int apiTimeoutMs) { this.apiTimeoutMs = apiTimeoutMs; }
    public void setApiMaxRetries(int apiMaxRetries) { this.apiMaxRetries = apiMaxRetries; }
    public void setMatrixMaxPoints(int matrixMaxPoints) { this.matrixMaxPoints = matrixMaxPoints; }
}
