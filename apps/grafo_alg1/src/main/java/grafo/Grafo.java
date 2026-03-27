package grafo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa um grafo direcionado utilizado para modelar a distribuição
 * de recursos entre clusters (origem) e ocorrências (destino).
 *
 * O grafo é composto por:
 * - Nós de origem: clusters com rastreadores disponíveis do tipo solicitado.
 * - Nós de destino: ocorrências com demanda ativa por um tipo de recurso.
 * - Arestas: rotas possíveis entre cluster e UP, com custo logístico
 *   ponderado por severidade (usado pelo Dijkstra) e distância real em km
 *   (usada no output e no custo total reportado).
 */
public class Grafo {

    private final List<No>      nosOrigem;
    private final List<No>      nosDestino;
    private final Map<Long, No> nosporId;

    /**
     * Cria um grafo vazio sem nós nem arestas.
     */
    public Grafo() {
        this.nosOrigem  = new ArrayList<>();
        this.nosDestino = new ArrayList<>();
        this.nosporId   = new HashMap<>();
    }

    /**
     * Adiciona um nó de origem (cluster).
     *
     * @param id id do cluster
     */
    public void adicionarNoOrigem(long id) {
        No no = new No(id);
        nosOrigem.add(no);
        nosporId.put(id, no);
    }

    /**
     * Adiciona um nó de destino (ocorrência).
     *
     * @param id     id da ocorrência
     * @param demanda quantidade de recursos necessária
     */
    public void adicionarNoDestino(long id, int demanda) {
        No no = new No(id, demanda);
        nosDestino.add(no);
        nosporId.put(id, no);
    }

    /**
     * Adiciona uma aresta entre cluster e UP com custo ponderado e
     * distância real separados.
     *
     * @param rastreadorId   id do cluster (origem)
     * @param upId           id da UP (destino)
     * @param custoLogistico dist × fatorSeveridade — usado pelo Dijkstra
     * @param distanciaReal  distância Haversine pura em km — usada no output
     * @param capacidade     capacidade máxima de fluxo
     */
    public void adicionarAresta(long rastreadorId, long upId,
                                double custoLogistico, double distanciaReal,
                                int capacidade) {
        No origem  = nosporId.get(rastreadorId);
        No destino = nosporId.get(upId);
        if (origem == null || destino == null) return;

        Aresta aresta = new Aresta(rastreadorId, upId,
                custoLogistico, distanciaReal, capacidade);
        origem.adicionarAresta(aresta);
    }

    /** @return nó pelo id, ou null se não existir */
    public No getNoPorId(long id) { return nosporId.get(id); }

    /** @return lista de nós de origem */
    public List<No> getNosOrigem() { return nosOrigem; }

    /** @return lista de nós de destino */
    public List<No> getNosDestino() { return nosDestino; }

    /** @return todos os nós (origem + destino) */
    public List<No> getTodosNos() {
        List<No> todos = new ArrayList<>();
        todos.addAll(nosOrigem);
        todos.addAll(nosDestino);
        return todos;
    }

    /** @return true se algum nó de destino ainda tem demanda > 0 */
    public boolean temDemandaInsatisfeita() {
        for (No no : nosDestino)
            if (no.getDemanda() > 0) return true;
        return false;
    }

    /** @return arestas que saem do nó informado */
    public List<Aresta> getArestasSaindoDe(No no) {
        return no.getArestas();
    }
}
