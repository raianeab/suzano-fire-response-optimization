package grafo;

/**
 * Representa uma aresta em um grafo que conecta um rastreador a uma
 * unidade produtiva (UP). A aresta possui um custo logístico associado
 * e uma capacidade máxima de fluxo.
 *
 * Essa estrutura pode ser utilizada em algoritmos de fluxo em rede
 * e otimização logística.
 */
public class Aresta {

    private long rastreadorId;
    private long upId;
    private double custoLogistico;
    private int capacidade;
    private int fluxo;

    /**
     * Constrói uma nova aresta do grafo.
     *
     * @param rastreadorId identificador do rastreador (origem da aresta)
     * @param upId identificador da unidade produtiva (destino da aresta)
     * @param custoLogistico custo logístico associado ao transporte
     * @param capacidade capacidade máxima de fluxo da aresta
     */
    public Aresta(long rastreadorId, long upId, double custoLogistico, int capacidade) {
        this.rastreadorId = rastreadorId;
        this.upId = upId;
        this.custoLogistico = custoLogistico;
        this.capacidade = capacidade;
        this.fluxo = 0;
    }

    /**
     * Retorna o identificador do rastreador associado à aresta.
     *
     * @return id do rastreador
     */
    public long getRastreadorId() {
        return rastreadorId;
    }

    /**
     * Retorna o identificador da unidade produtiva conectada à aresta.
     *
     * @return id da unidade produtiva
     */
    public long getUpId() {
        return upId;
    }

    /**
     * Retorna o custo logístico associado a esta aresta.
     *
     * @return custo logístico
     */
    public double getCustoLogistico() {
        return custoLogistico;
    }

    /**
     * Retorna a capacidade máxima de fluxo da aresta.
     *
     * @return capacidade máxima
     */
    public int getCapacidade() {
        return capacidade;
    }

    /**
     * Retorna o fluxo atual que está passando pela aresta.
     *
     * @return fluxo atual
     */
    public int getFluxo() {
        return fluxo;
    }

    /**
     * Define o fluxo atual da aresta.
     *
     * @param fluxo novo valor de fluxo
     */
    public void setFluxo(int fluxo) {
        this.fluxo = fluxo;
    }

    /**
     * Calcula a capacidade residual da aresta.
     * A capacidade residual representa quanto fluxo adicional
     * ainda pode passar pela aresta.
     *
     * @return capacidade residual (capacidade - fluxo)
     */
    public int getCapacidadeResidual() {
        return capacidade - fluxo;
    }

    /**
     * Atualiza a capacidade máxima da aresta.
     * Usado pelo SSP para sincronizar o teto com o estoque atual do rastreador.
     *
     * @param capacidade nova capacidade máxima
     */
    public void setCapacidade(int capacidade) {
        this.capacidade = capacidade;
    }
}

