package grafo;

import java.util.ArrayList;
import java.util.List;

public class No {
    private long id;
    private boolean origem;
    private int demanda;
    private List<Aresta> arestas;

    // construtor para nó de origem (rastreador)
    public No(long id) {
        this.id = id;
        this.origem = true;
        this.demanda = 0;
        this.arestas = new ArrayList<>();
    }

    // construtor para nó de destino (UP)
    public No(long id, int demanda) {
        this.id = id;
        this.origem = false;
        this.demanda = demanda;
        this.arestas = new ArrayList<>();
    }

    public long getId()
    {
        return id;
    }
    public boolean isOrigem()
    {
        return origem;
    }
    public int getDemanda()
    {
        return demanda;
    }
    public void setDemanda(int demanda){
        this.demanda = demanda;
    }
    public List<Aresta> getArestas()
    {
        return arestas;
    }
    public void adicionarAresta(Aresta aresta)
    {
        arestas.add(aresta);
    }
}
