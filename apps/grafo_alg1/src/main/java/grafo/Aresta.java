package grafo;

/**
 * Representa uma aresta em um grafo que conecta um cluster a uma
 * unidade produtiva (UP).
 *
 * O campo {@code custoLogistico} é usado pelo Dijkstra para decidir
 * qual cluster escolher — pode incluir fatores de prioridade como o
 * peso de severidade da ocorrência (dist × fatorSeveridade).
 *
 * O campo {@code distanciaReal} armazena a distância geográfica pura
 * em km (Haversine sem fator), usada exclusivamente no output e no
 * cálculo do custo total reportado — comparável diretamente com o NS.
 */
public class Aresta {

    private long   rastreadorId;
    private long   upId;
    private double custoLogistico; // dist * fatorSeveridade — usado pelo Dijkstra
    private double distanciaReal;  // distância Haversine pura — usado no output
    private int    capacidade;
    private int    fluxo;

    /**
     * Constrói uma aresta com custo ponderado e distância real separados.
     *
     * @param rastreadorId   id do cluster (nó de origem)
     * @param upId           id da UP (nó de destino)
     * @param custoLogistico custo usado pelo Dijkstra (dist × fatorSeveridade)
     * @param distanciaReal  distância Haversine pura em km
     * @param capacidade     capacidade máxima de fluxo
     */
    public Aresta(long rastreadorId, long upId,
                  double custoLogistico, double distanciaReal, int capacidade) {
        this.rastreadorId  = rastreadorId;
        this.upId          = upId;
        this.custoLogistico = custoLogistico;
        this.distanciaReal  = distanciaReal;
        this.capacidade    = capacidade;
        this.fluxo         = 0;
    }

    /** @return id do cluster (origem) */
    public long getRastreadorId() {
        return rastreadorId;
    }

    /** @return id da UP (destino) */
    public long getUpId() {
        return upId;
    }

    /** @return custo logístico ponderado — usado pelo Dijkstra */
    public double getCustoLogistico() {
        return custoLogistico;
    }

    /** @return distância real em km — usado no output e custo total */
    public double getDistanciaReal() {
        return distanciaReal;
    }

    /** @return capacidade máxima de fluxo */
    public int getCapacidade() {
        return capacidade;
    }

    /** @return fluxo atual */
    public int getFluxo() {
        return fluxo;
    }

    /** @param fluxo novo valor de fluxo */
    public void setFluxo(int fluxo) {
        this.fluxo = fluxo;
    }

    /** @return capacidade residual (capacidade - fluxo) */
    public int getCapacidadeResidual() {
        return capacidade - fluxo;
    }

    /**
     * Atualiza a capacidade máxima.
     * Usado pelo SSP para sincronizar com o estoque atual do cluster.
     *
     * @param capacidade nova capacidade máxima
     */
    public void setCapacidade(int capacidade) {
        this.capacidade = capacidade;
    }
}
