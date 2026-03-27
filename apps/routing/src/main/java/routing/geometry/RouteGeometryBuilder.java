package routing.geometry;

import routing.api.DirectionsService;
import routing.api.DirectionsService.DirectionsResult;
import routing.api.OrsApiException;
import routing.costmatrix.OffRoadCalculator;
import routing.config.RoutingConfig;
import routing.util.Coordenada;
import routing.util.Haversine;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Constrói a geometria híbrida de rotas alocadas para visualização no mapa.
 *
 * Para cada rota alocada, monta até 3 segmentos:
 * 1. Off-road origem (recurso → ponto snapped) — linha tracejada
 * 2. On-road (snapped origem → snapped destino) — polyline sólida via API
 * 3. Off-road destino (ponto snapped → UP) — linha tracejada
 */
public class RouteGeometryBuilder {

    private static final Logger LOG = Logger.getLogger(RouteGeometryBuilder.class.getName());

    private final DirectionsService directionsService;
    private final OffRoadCalculator offRoadCalculator;

    public RouteGeometryBuilder(DirectionsService directionsService, RoutingConfig config) {
        this.directionsService = directionsService;
        this.offRoadCalculator = new OffRoadCalculator(config);
    }

    /**
     * Constrói a geometria híbrida de uma rota alocada.
     *
     * @param recursoId   ID do recurso/cluster
     * @param upId        ID da UP/ocorrência
     * @param origem      coordenada original do recurso
     * @param destino     coordenada original da UP
     * @param snapMap     mapeamento de coordenadas originais → snapped
     * @param custoTotal  custo total calculado na alocação
     * @return rota híbrida com segmentos para visualização
     */
    public RotaHibrida construir(String recursoId, String upId,
                                  Coordenada origem, Coordenada destino,
                                  Map<String, Coordenada> snapMap, double custoTotal) {

        List<SegmentoRota> segmentos = new ArrayList<>();

        Coordenada snapOrigem = snapMap.get(origem.cacheKey());
        Coordenada snapDestino = snapMap.get(destino.cacheKey());

        // Sem snap disponível → rota inteira como off-road
        if (snapOrigem == null && snapDestino == null) {
            double dist = offRoadCalculator.distanciaCorrigidaMetros(origem, destino);
            segmentos.add(SegmentoRota.offRoad(origem, destino, dist));
            return new RotaHibrida(recursoId, upId, custoTotal, segmentos);
        }

        Coordenada efOrigem = snapOrigem != null ? snapOrigem : origem;
        Coordenada efDestino = snapDestino != null ? snapDestino : destino;

        // Segmento A: off-road origem (se houve snap)
        if (snapOrigem != null) {
            double distOffOrig = Haversine.distanciaMetros(origem, snapOrigem);
            if (distOffOrig > 1) { // evitar segmento de 0m
                segmentos.add(SegmentoRota.offRoad(origem, snapOrigem,
                        offRoadCalculator.corrigirDistanciaSnap(distOffOrig)));
            }
        }

        // Segmento B: on-road (polyline real via API)
        try {
            DirectionsResult directions = directionsService.consultar(efOrigem, efDestino);
            segmentos.add(SegmentoRota.onRoad(efOrigem, efDestino,
                    directions.getPolyline(), directions.getDistanceMeters()));
        } catch (OrsApiException e) {
            LOG.log(Level.WARNING, "Falha ao obter polyline, usando linha reta para on-road", e);
            double dist = Haversine.distanciaMetros(efOrigem, efDestino);
            segmentos.add(SegmentoRota.offRoad(efOrigem, efDestino, dist));
        }

        // Segmento C: off-road destino (se houve snap)
        if (snapDestino != null) {
            double distOffDest = Haversine.distanciaMetros(snapDestino, destino);
            if (distOffDest > 1) {
                segmentos.add(SegmentoRota.offRoad(snapDestino, destino,
                        offRoadCalculator.corrigirDistanciaSnap(distOffDest)));
            }
        }

        return new RotaHibrida(recursoId, upId, custoTotal, segmentos);
    }
}
