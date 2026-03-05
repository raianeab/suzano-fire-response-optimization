package grafo;

public class Aresta {
    private long rastreadorId;
    private long upId;
    private double custoLogistico;
    private int capacidade;
    private int fluxo;

    public Aresta(long rastreadorId, long upId, double custoLogistico, int capacidade) {
        this.rastreadorId = rastreadorId;
        this.upId = upId;
        this.custoLogistico = custoLogistico;
        this.capacidade = capacidade;
        this.fluxo = 0;
    }

    public long getRastreadorId()
    {
        return rastreadorId;
    }
    public long getUpId()
    {
        return upId;
    }
    public double getCustoLogistico()
    {
        return custoLogistico;
    }
    public int getCapacidade()
    {
        return capacidade;
    }
    public int getFluxo()
    {
        return fluxo;
    }
    public void setFluxo(int fluxo)
    {
        this.fluxo = fluxo;
    }
    public int getCapacidadeResidual()
    {
        return capacidade - fluxo;
    }
}
