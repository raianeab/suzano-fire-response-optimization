package routing.geometry;

import java.util.List;

/**
 * Representa uma rota híbrida completa entre um recurso e uma UP,
 * composta por até 3 segmentos: off-road origem + on-road + off-road destino.
 */
public class RotaHibrida {

    private final String recursoId;
    private final String upId;
    private final double custoTotal;
    private final List<SegmentoRota> segmentos;

    public RotaHibrida(String recursoId, String upId, double custoTotal,
                       List<SegmentoRota> segmentos) {
        this.recursoId = recursoId;
        this.upId = upId;
        this.custoTotal = custoTotal;
        this.segmentos = segmentos;
    }

    public String getRecursoId() { return recursoId; }
    public String getUpId() { return upId; }
    public double getCustoTotal() { return custoTotal; }
    public List<SegmentoRota> getSegmentos() { return segmentos; }

    /**
     * Distância total da rota (soma de todos os segmentos).
     */
    public double getDistanciaTotal() {
        return segmentos.stream()
                .mapToDouble(SegmentoRota::getDistanciaMetros)
                .sum();
    }
}
