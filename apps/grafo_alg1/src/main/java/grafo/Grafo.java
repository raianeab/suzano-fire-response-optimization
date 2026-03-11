package grafo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Grafo {
    private List<No> nosOrigem;
    private List<No> nosDestino;
    private Map<Long, No> nosporId;

    public Grafo() {
        this.nosOrigem = new ArrayList<>();
        this.nosDestino = new ArrayList<>();
        this.nosporId = new HashMap<>();
    }

    public void adicionarNoOrigem(long id) {
        No no = new No(id);
        nosOrigem.add(no);
        nosporId.put(id, no);
    }

    public void adicionarNoDestino(long id, int demanda) {
        No no = new No(id, demanda);
        nosDestino.add(no);
        nosporId.put(id, no);
    }

    public void adicionarAresta(long rastreadorId, long upId, double custoLogistico, int capacidade) {
        No origem = nosporId.get(rastreadorId);
        No destino = nosporId.get(upId);
        if (origem != null && destino != null) {
            Aresta aresta = new Aresta(rastreadorId, upId, custoLogistico, capacidade);
            origem.adicionarAresta(aresta);
        }
    }

    public No getNoPorId(long id)
    {
        return nosporId.get(id);
    }
    public List<No> getNosOrigem()
    {
        return nosOrigem;
    }
    public List<No> getNosDestino()
    {
        return nosDestino;
    }
    public List<No> getTodosNos()
    {
        List<No> todos = new ArrayList<>();
        todos.addAll(nosOrigem);
        todos.addAll(nosDestino);
        return todos;
    }

    public boolean temDemandaInsatisfeita() {
        for (No no : nosDestino)
            if (no.getDemanda() > 0)
                return true;
        return false;
    }
    public List<Aresta> getArestasSaindoDe(No no) {
        return no.getArestas();
    }
}
