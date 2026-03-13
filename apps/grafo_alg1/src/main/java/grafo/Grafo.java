package grafo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa um grafo direcionado utilizado para modelar a distribuição
 * de recursos entre rastreadores (origem) e ocorrências ou unidades
 * produtivas (destino).
 *
 * O grafo é composto por:
 * - Nós de origem: representam rastreadores que possuem recursos disponíveis.
 * - Nós de destino: representam ocorrências que demandam recursos.
 * - Arestas: representam possíveis rotas de envio de recursos, com custo
 *   logístico e capacidade máxima.
 *
 * Essa estrutura é utilizada por algoritmos de otimização para determinar
 * a melhor alocação de recursos.
 */
public class Grafo {

    private List<No> nosOrigem;
    private List<No> nosDestino;
    private Map<Long, No> nosporId;

    /**
     * Constrói um grafo vazio.
     */
    public Grafo() {
        this.nosOrigem = new ArrayList<>();
        this.nosDestino = new ArrayList<>();
        this.nosporId = new HashMap<>();
    }

    /**
     * Adiciona um novo nó de origem ao grafo.
     * Esse nó representa um rastreador com recursos disponíveis.
     *
     * @param id identificador único do rastreador
     */
    public void adicionarNoOrigem(long id) {
        No no = new No(id);
        nosOrigem.add(no);
        nosporId.put(id, no);
    }

    /**
     * Adiciona um novo nó de destino ao grafo.
     * Esse nó representa uma ocorrência que possui uma demanda
     * específica de recursos.
     *
     * @param id identificador da ocorrência
     * @param demanda quantidade de recursos necessários
     */
    public void adicionarNoDestino(long id, int demanda) {
        No no = new No(id, demanda);
        nosDestino.add(no);
        nosporId.put(id, no);
    }

    /**
     * Adiciona uma aresta entre um nó de origem e um nó de destino.
     *
     * A aresta representa a possibilidade de envio de recursos entre
     * os dois nós, com um custo logístico e uma capacidade máxima.
     *
     * @param rastreadorId identificador do nó de origem
     * @param upId identificador do nó de destino
     * @param custoLogistico custo associado ao transporte
     * @param capacidade capacidade máxima de envio de recursos
     */
    public void adicionarAresta(long rastreadorId, long upId,
                                double custoLogistico, int capacidade) {

        No origem = nosporId.get(rastreadorId);
        No destino = nosporId.get(upId);

        if (origem != null && destino != null) {
            Aresta aresta = new Aresta(rastreadorId, upId, custoLogistico, capacidade);
            origem.adicionarAresta(aresta);
        }
    }

    /**
     * Retorna o nó associado a um identificador específico.
     *
     * @param id identificador do nó
     * @return nó correspondente ou {@code null} caso não exista
     */
    public No getNoPorId(long id) {
        return nosporId.get(id);
    }

    /**
     * Retorna a lista de nós de origem do grafo.
     *
     * @return lista de nós de origem
     */
    public List<No> getNosOrigem() {
        return nosOrigem;
    }

    /**
     * Retorna a lista de nós de destino do grafo.
     *
     * @return lista de nós de destino
     */
    public List<No> getNosDestino() {
        return nosDestino;
    }

    /**
     * Retorna todos os nós do grafo (origem e destino).
     *
     * @return lista contendo todos os nós do grafo
     */
    public List<No> getTodosNos() {
        List<No> todos = new ArrayList<>();
        todos.addAll(nosOrigem);
        todos.addAll(nosDestino);
        return todos;
    }

    /**
     * Verifica se ainda existem nós de destino com demanda não atendida.
     *
     * @return {@code true} se houver demanda pendente, {@code false} caso contrário
     */
    public boolean temDemandaInsatisfeita() {
        for (No no : nosDestino)
            if (no.getDemanda() > 0)
                return true;

        return false;
    }

    /**
     * Retorna todas as arestas que saem de um determinado nó.
     *
     * @param no nó de origem
     * @return lista de arestas conectadas ao nó
     */
    public List<Aresta> getArestasSaindoDe(No no) {
        return no.getArestas();
    }
}