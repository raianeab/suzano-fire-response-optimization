package routing.costmatrix;

import routing.config.RoutingConfig;
import routing.util.Coordenada;
import routing.util.Haversine;

/**
 * Calcula distâncias e durações estimadas para trechos off-road,
 * aplicando fatores de correção rural.
 */
public class OffRoadCalculator {

    private final RoutingConfig config;

    public OffRoadCalculator(RoutingConfig config) {
        this.config = config;
    }

    /**
     * Calcula a distância off-road corrigida em metros.
     * Usa distância euclidiana (Haversine) × fator de correção rural.
     */
    public double distanciaCorrigidaMetros(Coordenada a, Coordenada b) {
        double distanciaReal = Haversine.distanciaMetros(a, b);
        return distanciaReal * config.getRuralCorrectionFactor();
    }

    /**
     * Calcula a distância off-road corrigida em quilômetros.
     */
    public double distanciaCorrigidaKm(Coordenada a, Coordenada b) {
        double distanciaReal = Haversine.distanciaKm(a, b);
        return distanciaReal * config.getRuralCorrectionFactor();
    }

    /**
     * Calcula a duração estimada do trecho off-road em segundos.
     * Usa a velocidade média off-road configurada.
     */
    public double duracaoEstimadaSegundos(Coordenada a, Coordenada b) {
        double distanciaKm = distanciaCorrigidaKm(a, b);
        double horasEstimadas = distanciaKm / config.getOffroadSpeedKmh();
        return horasEstimadas * 3600.0;
    }

    /**
     * Calcula a distância off-road corrigida usando a distância de snap
     * já fornecida pela API (em metros).
     */
    public double corrigirDistanciaSnap(double snapDistanceMeters) {
        return snapDistanceMeters * config.getRuralCorrectionFactor();
    }

    /**
     * Calcula a duração estimada para um trecho off-road dado em metros.
     */
    public double duracaoEstimadaSegundos(double distanciaMetros) {
        double distanciaKm = distanciaMetros / 1000.0;
        double horasEstimadas = distanciaKm / config.getOffroadSpeedKmh();
        return horasEstimadas * 3600.0;
    }
}
