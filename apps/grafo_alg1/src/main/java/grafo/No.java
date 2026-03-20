package grafo;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa um nó (vértice) no grafo logístico utilizado para alocação
 * de recursos no sistema.
 *
 * Um nó pode representar dois tipos de entidades:
 *
 * - Origem: normalmente um rastreador ou recurso disponível.
 * - Destino: uma unidade produtiva que possui demanda por recursos.
 *
 * Cada nó pode possuir múltiplas arestas que representam possíveis
 * conexões logísticas entre origem e destino.
 */
public class No {

    /** Identificador único do nó */
    private long id;

    /** Indica se o nó é uma origem (true) ou destino (false) */
    private boolean origem;

    /** Demanda de recursos associada ao nó (utilizada apenas em destinos) */
    private int demanda;

    /** Lista de arestas que saem deste nó */
    private List<Aresta> arestas;

    /**
     * Construtor para criar um nó de origem.
     *
     * Normalmente representa um rastreador ou recurso disponível.
     *
     * @param id identificador do nó
     */
    public No(long id) {
        this.id = id;
        this.origem = true;
        this.demanda = 0;
        this.arestas = new ArrayList<>();
    }

    /**
     * Construtor para criar um nó de destino.
     *
     * Normalmente representa uma unidade produtiva que possui
     * uma demanda por recursos.
     *
     * @param id identificador do nó
     * @param demanda quantidade de recursos necessários
     */
    public No(long id, int demanda) {
        this.id = id;
        this.origem = false;
        this.demanda = demanda;
        this.arestas = new ArrayList<>();
    }

    /**
     * Retorna o identificador do nó.
     *
     * @return id do nó
     */
    public long getId() {
        return id;
    }

    /**
     * Indica se o nó é uma origem no grafo.
     *
     * @return true se for origem, false caso contrário
     */
    public boolean isOrigem() {
        return origem;
    }

    /**
     * Retorna a demanda de recursos associada ao nó.
     *
     * @return quantidade de recursos necessários
     */
    public int getDemanda() {
        return demanda;
    }

    /**
     * Define a demanda de recursos do nó.
     *
     * @param demanda nova demanda
     */
    public void setDemanda(int demanda) {
        this.demanda = demanda;
    }

    /**
     * Retorna a lista de arestas que saem deste nó.
     *
     * @return lista de arestas
     */
    public List<Aresta> getArestas() {
        return arestas;
    }

    /**
     * Adiciona uma nova aresta saindo deste nó.
     *
     * @param aresta aresta a ser adicionada
     */
    public void adicionarAresta(Aresta aresta) {
        arestas.add(aresta);
    }


}
