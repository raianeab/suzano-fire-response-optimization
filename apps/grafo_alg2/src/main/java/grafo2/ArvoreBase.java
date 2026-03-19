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
 * Responsabilidades:
 *  - Separar arestas em básicas (ARVORE) e não-básicas (LOWER/UPPER)
 *  - Calcular potenciais (preços duais) π de todos os nós via BFS
 *  - Executar o pivô: enviar fluxo no ciclo e trocar aresta entrante/sainte
 *  - Reconstruir a relação pai/filho após cada pivô
 *
 * @author G02
 * @version 1.0
 */
public class ArvoreBase {

    private final Grafo grafo;

    /** Id do nó raiz da árvore (nó artificial criado pelo InicializadorRede). */
    private final long raizId;

    /** Arestas básicas (pertencem à árvore geradora). */
    private final List<Aresta> arestasBasicas;

    /** Arestas não-básicas (LOWER ou UPPER). */
    private final List<Aresta> arestasNaoBasicas;

    // -------------------------------------------------------------------------
    // Construtor
    // -------------------------------------------------------------------------

    /**
     * Cria a estrutura de árvore base para o grafo informado.
     *
     * @param grafo  grafo de fluxo
     * @param raizId id do nó artificial que serve de raiz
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
     * Classifica todas as arestas do grafo em básicas e não-básicas,
     * e reconstrói a estrutura de relações pai/filho da árvore.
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
     * Calcula os potenciais π de todos os nós percorrendo a árvore via BFS
     * a partir da raiz (π_raiz = 0).
     *
     * Regra de propagação para aresta básica (u, v):
     *  - Se u é pai de v via aresta direta (u→v): π(v) = π(u) − c(u,v)
     *  - Se u é pai de v via aresta reversa (v→u): π(v) = π(u) + c(v,u)
     */
    public void calcularPotenciais() {
        No raiz = grafo.getNoPorId(raizId);
        if (raiz == null) return;

        raiz.setPotencial(0.0);

        // Mapa de visitados por id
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
                        // aresta u → outro: π(outro) = π(u) − c
                        outro.setPotencial(u.getPotencial() - a.getCustoLogistico());
                    } else {
                        // aresta outro → u: π(outro) = π(u) + c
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
     * Executa o pivô do Network Simplex:
     *  1. Envia {@code delta} unidades de fluxo no ciclo
     *  2. Atualiza os estados de {@code aEntrando} e {@code aSaindo}
     *  3. Atualiza as listas de arestas básicas e não-básicas
     *  4. Reconstrói a relação pai/filho e recalcula os potenciais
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
     * Envia {@code delta} unidades de fluxo no ciclo formado pela adição de
     * {@code aEntrando} à árvore.
     *
     * @param aEntrando aresta que cria o ciclo
     * @param delta     quantidade de fluxo a enviar
     */
    private void enviarFluxoCiclo(Aresta aEntrando, int delta) {
        No u = aEntrando.getOrigem();
        No v = aEntrando.getDestino();
        boolean aumentando = (aEntrando.getEstado() == Aresta.Estado.LOWER);

        List<No> caminhoU = caminhoAteRaiz(u);
        List<No> caminhoV = caminhoAteRaiz(v);
        No lca = encontrarLCA(caminhoU, caminhoV);

        // Caminho de u até lca
        No atual = u;
        while (atual != null && !atual.equals(lca)) {
            Aresta ap = atual.getArestaPai();
            if (ap == null) break;
            No pai = atual.getPai();
            if (ap.getOrigem().equals(atual)) {
                ap.adicionarFluxo(aumentando ? -delta : delta);
            } else {
                ap.adicionarFluxo(aumentando ? delta : -delta);
            }
            atual = pai;
        }

        // Caminho de v até lca
        atual = v;
        while (atual != null && !atual.equals(lca)) {
            Aresta ap = atual.getArestaPai();
            if (ap == null) break;
            No pai = atual.getPai();
            if (ap.getOrigem().equals(pai)) {
                ap.adicionarFluxo(aumentando ? delta : -delta);
            } else {
                ap.adicionarFluxo(aumentando ? -delta : delta);
            }
            atual = pai;
        }

        // A própria aresta entrante recebe delta
        aEntrando.adicionarFluxo(aumentando ? delta : -delta);
    }

    // -------------------------------------------------------------------------
    // Reconstrução da árvore
    // -------------------------------------------------------------------------

    /**
     * Reconstrói as relações pai/filho da árvore a partir das arestas básicas
     * atuais, usando BFS a partir da raiz.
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
     * Retorna a lista de nós do caminho do nó até a raiz.
     *
     * @param no nó de partida
     * @return lista do nó até a raiz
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
     * Encontra o LCA (ancestral comum mais baixo) entre dois caminhos até a raiz.
     *
     * @param caminhoU caminho de um nó até a raiz
     * @param caminhoV caminho de outro nó até a raiz
     * @return nó LCA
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

    /**
     * Retorna a lista de arestas básicas (árvore geradora).
     *
     * @return lista de arestas básicas
     */
    public List<Aresta> getArestasBasicas() {
        return arestasBasicas;
    }

    /**
     * Retorna a lista de arestas não-básicas.
     *
     * @return lista de arestas não-básicas
     */
    public List<Aresta> getArestasNaoBasicas() {
        return arestasNaoBasicas;
    }

    /**
     * Retorna o id do nó raiz da árvore.
     *
     * @return id da raiz
     */
    public long getRaizId() {
        return raizId;
    }
}