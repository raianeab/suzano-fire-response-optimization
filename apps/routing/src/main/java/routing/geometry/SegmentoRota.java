package routing.geometry;

import routing.util.Coordenada;

import java.util.List;

/**
 * Representa um segmento de uma rota híbrida.
 * Pode ser on-road (com polyline real) ou off-road (linha reta).
 */
public class SegmentoRota {

    public enum Tipo {
        ON_ROAD, OFF_ROAD
    }

    public enum Estilo {
        SOLID, DASHED
    }

    private final Tipo tipo;
    private final Coordenada de;
    private final Coordenada ate;
    private final List<Coordenada> polyline; // não-nulo apenas para ON_ROAD
    private final double distanciaMetros;
    private final Estilo estilo;

    private SegmentoRota(Tipo tipo, Coordenada de, Coordenada ate,
                         List<Coordenada> polyline, double distanciaMetros, Estilo estilo) {
        this.tipo = tipo;
        this.de = de;
        this.ate = ate;
        this.polyline = polyline;
        this.distanciaMetros = distanciaMetros;
        this.estilo = estilo;
    }

    /**
     * Cria um segmento off-road (linha reta tracejada).
     */
    public static SegmentoRota offRoad(Coordenada de, Coordenada ate, double distanciaMetros) {
        return new SegmentoRota(Tipo.OFF_ROAD, de, ate, null, distanciaMetros, Estilo.DASHED);
    }

    /**
     * Cria um segmento on-road (polyline real, linha sólida).
     */
    public static SegmentoRota onRoad(Coordenada de, Coordenada ate,
                                       List<Coordenada> polyline, double distanciaMetros) {
        return new SegmentoRota(Tipo.ON_ROAD, de, ate, polyline, distanciaMetros, Estilo.SOLID);
    }

    public Tipo getTipo() { return tipo; }
    public Coordenada getDe() { return de; }
    public Coordenada getAte() { return ate; }
    public List<Coordenada> getPolyline() { return polyline; }
    public double getDistanciaMetros() { return distanciaMetros; }
    public Estilo getEstilo() { return estilo; }
}
