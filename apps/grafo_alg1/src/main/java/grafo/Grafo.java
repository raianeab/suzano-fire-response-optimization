package grafo;

import java.util.List;
import java.util.ArrayList;

public class Grafo {

    private int numeroNos;
    private List<List<Aresta>> adj;

    public Grafo(int numeroNos) {
        this.numeroNos = numeroNos;
        adj = new ArrayList<>();

        for (int i = 0; i < numeroNos; i++) {
            adj.add(new ArrayList<>());
        }
    }

    public int tamanho() {
        return numeroNos;
    }

    public List<Aresta> adj(int u) {
        validarNo(u);
        return adj.get(u);
    }

    public void adicionarAresta(int origem, int destino, double custo, int capacidade) {
        validarNo(origem);
        validarNo(destino);

        if (capacidade < 0) {
            throw new IllegalArgumentException("capacidade < 0");
        }

        Aresta ida = new Aresta(origem, destino, custo, capacidade);
        Aresta volta = new Aresta(destino, origem, -custo, 0);

        ida.setReversa(volta);
        volta.setReversa(ida);

        adj.get(origem).add(ida);
        adj.get(destino).add(volta);
    }

    private void validarNo(int u) {
        if (u < 0 || u >= numeroNos) {
            throw new IllegalArgumentException("Nó inválido: " + u);
        }
    }

    public List<Aresta> arestas() {
        List<Aresta> lista = new ArrayList<>();

        for (int u = 0; u < numeroNos; u++) {
            lista.addAll(adj.get(u));
        }

        return lista;
    }
}
