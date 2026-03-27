package grafo2;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * Mantém a estrutura da árvore geradora básica (Spanning Tree Basis)
 * usada pelo Network Simplex.
 *
 * @author G02
 * @version 1.2
 */
public class ArvoreBase {

    private final Grafo grafo;
    private final long raizId;
    private final List<Aresta> arestasBasicas;
    private final List<Aresta> arestasNaoBasicas;

    /**
     * Cria a estrutura da árvore geradora básica para o grafo informado.
     *
     * @param grafo  grafo de fluxo de custo mínimo
     * @param raizId id do nó raiz da árvore (normalmente o nó artificial)
     */
    public ArvoreBase(Grafo grafo, long raizId) {
        this.grafo = grafo;
        this.raizId = raizId;
        this.arestasBasicas = new ArrayList<>();
        this.arestasNaoBasicas = new ArrayList<>();
    }

    // -------------------------------------------------------------------------
    // Inicialização
    // -------------------------------------------------------------------------

    /**
     * Inicializa as listas de arestas básicas e não-básicas a partir do estado
     * atual do grafo e reconstrói a estrutura pai/filho da árvore.
     */
    public void inicializar() {
        arestasBasicas.clear();
        arestasNaoBasicas.clear();

        for (Aresta a : grafo.getArestas()) {
            if (a.isBasica()) {
                arestasBasicas.add(a);
            } else {
                arestasNaoBasicas.add(a);
            }
        }

        reconstruirPais();
    }

    // -------------------------------------------------------------------------
    // Cálculo de potenciais
    // -------------------------------------------------------------------------

    /**
     * Calcula os potenciais (preços duais) de todos os nós da árvore a partir
     * da raiz usando BFS. O potencial da raiz é definido como 0.
     */
    public void calcularPotenciais() {
        No raiz = grafo.getNoPorId(raizId);
        if (raiz == null) return;

        raiz.setPotencial(0.0);

        Set<Long> visitado = new HashSet<>();
        visitado.add(raiz.getId());

        Queue<No> fila = new LinkedList<>();
        fila.add(raiz);

        while (!fila.isEmpty()) {
            No u = fila.poll();
            for (Aresta a : arestasBasicas) {
                No outro = null;
                boolean saiDeU = false;

                if (a.getOrigem().equals(u) && !visitado.contains(a.getDestino().getId())) {
                    outro = a.getDestino();
                    saiDeU = true;
                } else if (a.getDestino().equals(u) && !visitado.contains(a.getOrigem().getId())) {
                    outro = a.getOrigem();
                    saiDeU = false;
                }

                if (outro != null) {
                    if (saiDeU) {
                        outro.setPotencial(u.getPotencial() - a.getCustoLogistico());
                    } else {
                        outro.setPotencial(u.getPotencial() + a.getCustoLogistico());
                    }
                    visitado.add(outro.getId());
                    fila.add(outro);
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Pivoteamento
    // -------------------------------------------------------------------------

    /**
     * Realiza um passo de pivoteamento: envia delta unidades de fluxo no ciclo,
     * atualiza os estados das arestas e recalcula potenciais.
     *
     * @param aEntrando aresta que entra na base
     * @param aSaindo   aresta que sai da base
     * @param delta     quantidade de fluxo a enviar no ciclo
     */
    public void pivotar(Aresta aEntrando, Aresta aSaindo, int delta) {
        enviarFluxoCiclo(aEntrando, delta);

        aEntrando.setEstado(Aresta.Estado.ARVORE);
        if (aSaindo.getFluxo() <= aSaindo.getCapacidadeInferior()) {
            aSaindo.setEstado(Aresta.Estado.LOWER);
        } else {
            aSaindo.setEstado(Aresta.Estado.UPPER);
        }

        arestasBasicas.remove(aSaindo);
        arestasNaoBasicas.add(aSaindo);
        arestasNaoBasicas.remove(aEntrando);
        arestasBasicas.add(aEntrando);

        reconstruirPais();
        calcularPotenciais();
    }

    // -------------------------------------------------------------------------
    // Envio de fluxo no ciclo
    // -------------------------------------------------------------------------

    /**
     * Envia delta unidades de fluxo no ciclo formado pela aresta entrante u→v.
     *
     * O ciclo orientado quando aumentando=true (aresta LOWER) é:
     *   u →(entrante)→ v → lca → u
     *
     * Lado u (ciclo percorre lca → u, ou seja, DESCE da raiz para u):
     *   Percorremos de baixo para cima (u→lca). O ciclo vai no sentido oposto (lca→u).
     *   - aresta pai→atual (pai mais perto da raiz):
     *       sentido do ciclo = pai→atual = DIRETO → +delta
     *   - aresta atual→pai:
     *       sentido do ciclo = atual→pai = REVERSO → -delta
     *   Para aumentando=false: invertido.
     *
     * Lado v (ciclo percorre v → lca, ou seja, SOBE de v para lca):
     *   Percorremos de baixo para cima (v→lca). O ciclo vai no mesmo sentido (v→lca).
     *   - aresta atual→pai (vai de v subindo):
     *       sentido do ciclo = atual→pai = DIRETO → +delta
     *   - aresta pai→atual:
     *       sentido do ciclo = pai→atual = REVERSO → -delta
     *   Para aumentando=false: invertido.
     */
    private void enviarFluxoCiclo(Aresta aEntrando, int delta) {
        No u = aEntrando.getOrigem();
        No v = aEntrando.getDestino();
        boolean aumentando = (aEntrando.getEstado() == Aresta.Estado.LOWER);

        List<No> caminhoU = caminhoAteRaiz(u);
        List<No> caminhoV = caminhoAteRaiz(v);
        No lca = encontrarLCA(caminhoU, caminhoV);

        // Lado u: o ciclo desce de lca→u (sentido oposto ao que percorremos)
        No atual = u;
        while (atual != null && !atual.equals(lca)) {
            Aresta ap = atual.getArestaPai();
            if (ap == null) break;
            No pai = atual.getPai();

            if (ap.getOrigem().equals(pai)) {
                // aresta vai pai→atual: no ciclo (lca→u) é DIRETO
                ap.adicionarFluxo(aumentando ? delta : -delta);
            } else {
                // aresta vai atual→pai: no ciclo (lca→u) é REVERSO
                ap.adicionarFluxo(aumentando ? -delta : delta);
            }
            atual = pai;
        }

        // Lado v: o ciclo sobe v→lca (mesmo sentido que percorremos)
        atual = v;
        while (atual != null && !atual.equals(lca)) {
            Aresta ap = atual.getArestaPai();
            if (ap == null) break;
            No pai = atual.getPai();

            if (ap.getOrigem().equals(atual)) {
                // aresta vai atual→pai: no ciclo (v→lca) é DIRETO
                ap.adicionarFluxo(aumentando ? delta : -delta);
            } else {
                // aresta vai pai→atual: no ciclo (v→lca) é REVERSO
                ap.adicionarFluxo(aumentando ? -delta : delta);
            }
            atual = pai;
        }

        // A própria aresta entrante recebe delta no seu sentido
        aEntrando.adicionarFluxo(aumentando ? delta : -delta);
    }

    // -------------------------------------------------------------------------
    // Reconstrução da árvore
    // -------------------------------------------------------------------------

    /**
     * Reconstrói a estrutura de parentesco (pai, arestaPai, profundidade, filhoEsq, irmaoDir)
     * de todos os nós a partir das arestas básicas usando BFS a partir da raiz.
     */
    private void reconstruirPais() {
        for (No n : grafo.getTodosNos()) {
            n.setPai(null);
            n.setArestaPai(null);
            n.setProfundidade(0);
            n.setFilhoEsq(null);
            n.setIrmaoDir(null);
        }

        No raiz = grafo.getNoPorId(raizId);
        if (raiz == null) return;

        Set<Long> visitado = new HashSet<>();
        Queue<No> fila = new LinkedList<>();
        fila.add(raiz);
        visitado.add(raiz.getId());
        raiz.setProfundidade(0);

        while (!fila.isEmpty()) {
            No u = fila.poll();
            for (Aresta a : arestasBasicas) {
                No vizinho = null;
                if (a.getOrigem().equals(u) && !visitado.contains(a.getDestino().getId())) {
                    vizinho = a.getDestino();
                } else if (a.getDestino().equals(u) && !visitado.contains(a.getOrigem().getId())) {
                    vizinho = a.getOrigem();
                }
                if (vizinho != null) {
                    vizinho.setPai(u);
                    vizinho.setArestaPai(a);
                    vizinho.setProfundidade(u.getProfundidade() + 1);
                    vizinho.setIrmaoDir(u.getFilhoEsq());
                    u.setFilhoEsq(vizinho);
                    visitado.add(vizinho.getId());
                    fila.add(vizinho);
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Auxiliares de LCA
    // -------------------------------------------------------------------------

    /**
     * Retorna o caminho de um nó até a raiz da árvore.
     *
     * @param no nó de partida
     * @return lista de nós do nó informado até a raiz (inclusive)
     */
    public List<No> caminhoAteRaiz(No no) {
        List<No> caminho = new ArrayList<>();
        No atual = no;
        while (atual != null) {
            caminho.add(atual);
            atual = atual.getPai();
        }
        return caminho;
    }

    /**
     * Encontra o ancestral comum mais próximo (LCA) de dois caminhos até a raiz.
     *
     * @param caminhoU caminho do nó U até a raiz
     * @param caminhoV caminho do nó V até a raiz
     * @return nó LCA, ou a raiz se não encontrado
     */
    public No encontrarLCA(List<No> caminhoU, List<No> caminhoV) {
        Set<Long> conjU = new HashSet<>();
        for (No n : caminhoU) conjU.add(n.getId());
        for (No n : caminhoV) {
            if (conjU.contains(n.getId())) return n;
        }
        return grafo.getNoPorId(raizId);
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    /** @return lista de arestas pertencentes à árvore geradora básica */
    public List<Aresta> getArestasBasicas() { return arestasBasicas; }

    /** @return lista de arestas não-básicas (LOWER ou UPPER) */
    public List<Aresta> getArestasNaoBasicas() { return arestasNaoBasicas; }

    /** @return id do nó raiz da árvore */
    public long getRaizId() { return raizId; }
}
