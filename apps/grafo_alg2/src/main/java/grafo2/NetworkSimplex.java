package grafo2;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementação do algoritmo Network Simplex para o problema de
 * Fluxo de Custo Mínimo aplicado à alocação de recursos de combate a incêndios.
 *
 * @author G02
 * @version 1.1
 */
public class NetworkSimplex {

    private static final double EPS = 1e-9;
    private static final int MAX_ITERACOES = 100_000;

    private final Grafo grafo;
    private boolean debug = false;

    /**
     * Cria uma instância do Network Simplex para o grafo fornecido.
     *
     * @param grafo grafo de fluxo de custo mínimo a ser resolvido
     */
    public NetworkSimplex(Grafo grafo) {
        this.grafo = grafo;
    }

    /**
     * Habilita ou desabilita a impressão de log de cada iteração.
     *
     * @param debug true para ativar logs de depuração
     */
    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    // =========================================================================
    // Método principal
    // =========================================================================

    /**
     * Executa o algoritmo Network Simplex e retorna o resultado da alocação.
     * Itera até convergência ou até atingir o limite máximo de iterações.
     *
     * @return resultado contendo status, custo total, alocação e número de iterações
     */
    public ResultadoNetworkSimplex resolver() {

        InicializadorRede inicializador = new InicializadorRede(grafo);
        ArvoreBase arvore = inicializador.inicializar();

        int iter = 0;

        while (iter < MAX_ITERACOES) {

            Aresta entrante = selecionarArestaEntrante(arvore);

            if (entrante == null) break;

            if (debug) {
                System.out.printf(
                        "[Iter %4d] Entrante: aresta(%d→%d)  c̄=%.6f%n",
                        iter + 1,
                        entrante.getOrigem().getId(),
                        entrante.getDestino().getId(),
                        entrante.custoReduzido());
            }

            ResultadoPivo rp = determinarPivo(arvore, entrante);

            if (rp == null) {
                return new ResultadoNetworkSimplex(
                        ResultadoNetworkSimplex.Status.ILIMITADO,
                        grafo.getTipoRecurso(),
                        Double.NEGATIVE_INFINITY,
                        iter,
                        new ArrayList<>(grafo.getArestas()),
                        inicializador.getArestasArtificiais());
            }

            if (debug) {
                System.out.printf(
                        "           Sainte:   aresta(%d→%d)  delta=%d%n",
                        rp.arestaSaindo.getOrigem().getId(),
                        rp.arestaSaindo.getDestino().getId(),
                        rp.delta);
            }

            arvore.pivotar(entrante, rp.arestaSaindo, rp.delta);
            iter++;
        }

        if (iter >= MAX_ITERACOES) {
            return new ResultadoNetworkSimplex(
                    ResultadoNetworkSimplex.Status.ITERACOES_MAX,
                    grafo.getTipoRecurso(),
                    grafo.custoTotal(),
                    iter,
                    new ArrayList<>(grafo.getArestas()),
                    inicializador.getArestasArtificiais());
        }

        if (inicializador.solucaoUsaArtificiais()) {
            return new ResultadoNetworkSimplex(
                    ResultadoNetworkSimplex.Status.OTIMO,
                    grafo.getTipoRecurso(),
                    grafo.custoTotal(),
                    iter,
                    new ArrayList<>(grafo.getArestas()),
                    inicializador.getArestasArtificiais());
        }

        return new ResultadoNetworkSimplex(
                ResultadoNetworkSimplex.Status.OTIMO,
                grafo.getTipoRecurso(),
                grafo.custoTotal(),
                iter,
                new ArrayList<>(grafo.getArestas()),
                inicializador.getArestasArtificiais());
    }

    // =========================================================================
    // Seleção da aresta entrante — Regra de Dantzig
    // =========================================================================

    /**
     * Seleciona a aresta entrante usando a Regra de Dantzig:
     * escolhe a aresta não-básica com maior violação do custo reduzido.
     *
     * @param arvore estrutura atual da árvore geradora básica
     * @return aresta com maior violação de otimalidade, ou null se ótimo
     */
    private Aresta selecionarArestaEntrante(ArvoreBase arvore) {
        Aresta melhor = null;
        double maiorViolacao = EPS;

        for (Aresta a : arvore.getArestasNaoBasicas()) {
            if (a.isReversa()) continue;

            double cr = a.custoReduzido();
            double violacao = 0;

            switch (a.getEstado()) {
                case LOWER: violacao = -cr; break;
                case UPPER: violacao =  cr; break;
                default: break;
            }

            if (violacao > maiorViolacao) {
                maiorViolacao = violacao;
                melhor = a;
            }
        }

        return melhor;
    }

    // =========================================================================
    // Determinação do ciclo e aresta sainte
    // =========================================================================

    /**
     * Determina o ciclo criado pela entrada de {@code entrante} na árvore,
     * calcula o delta máximo e identifica a aresta sainte.
     *
     * A lógica de capacidade residual DEVE ser idêntica à de enviarFluxoCiclo
     * em ArvoreBase — mesma orientação, mesma comparação origem/destino.
     *
     * Ciclo orientado (aumentando=true): u →(entrante)→ v → lca → u
     *
     * Lado u (ciclo desce lca→u):
     *   ap.getOrigem()==pai (aresta pai→atual): ciclo DIRETO → cap residual direta
     *   ap.getOrigem()==atual (aresta atual→pai): ciclo REVERSO → cap residual reversa
     *
     * Lado v (ciclo sobe v→lca):
     *   ap.getOrigem()==atual (aresta atual→pai): ciclo DIRETO → cap residual direta
     *   ap.getOrigem()==pai (aresta pai→atual): ciclo REVERSO → cap residual reversa
     */
    private ResultadoPivo determinarPivo(ArvoreBase arvore, Aresta entrante) {
        No u = entrante.getOrigem();
        No v = entrante.getDestino();
        boolean aumentando = (entrante.getEstado() == Aresta.Estado.LOWER);

        List<No> caminhoU = arvore.caminhoAteRaiz(u);
        List<No> caminhoV = arvore.caminhoAteRaiz(v);
        No lca = arvore.encontrarLCA(caminhoU, caminhoV);

        int delta = Integer.MAX_VALUE;
        Aresta saindo = null;

        // Lado u: ciclo desce lca→u, comparamos com PAI
        No atual = u;
        while (atual != null && !atual.equals(lca)) {
            Aresta ap = atual.getArestaPai();
            if (ap == null) break;
            No pai = atual.getPai();

            int cap;
            if (ap.getOrigem().equals(pai)) {
                // aresta pai→atual: ciclo DIRETO
                cap = aumentando ? ap.capacidadeResidualDireta()
                        : ap.capacidadeResidualReversa();
            } else {
                // aresta atual→pai: ciclo REVERSO
                cap = aumentando ? ap.capacidadeResidualReversa()
                        : ap.capacidadeResidualDireta();
            }

            if (cap < delta) {
                delta = cap;
                saindo = ap;
            }
            atual = pai;
        }

        // Lado v: ciclo sobe v→lca, comparamos com ATUAL
        atual = v;
        while (atual != null && !atual.equals(lca)) {
            Aresta ap = atual.getArestaPai();
            if (ap == null) break;
            No pai = atual.getPai();

            int cap;
            if (ap.getOrigem().equals(atual)) {
                // aresta atual→pai: ciclo DIRETO
                cap = aumentando ? ap.capacidadeResidualDireta()
                        : ap.capacidadeResidualReversa();
            } else {
                // aresta pai→atual: ciclo REVERSO
                cap = aumentando ? ap.capacidadeResidualReversa()
                        : ap.capacidadeResidualDireta();
            }

            if (cap < delta) {
                delta = cap;
                saindo = ap;
            }
            atual = pai;
        }

        // Capacidade da própria aresta entrante
        int capEntrante = aumentando
                ? entrante.capacidadeResidualDireta()
                : entrante.capacidadeResidualReversa();
        if (capEntrante < delta) {
            delta = capEntrante;
            saindo = entrante;
        }

        if (saindo == null || delta == Integer.MAX_VALUE) return null;

        return new ResultadoPivo(saindo, delta, aumentando);
    }

    // =========================================================================
    // Classe interna
    // =========================================================================

    private static class ResultadoPivo {
        final Aresta arestaSaindo;
        final int delta;
        final boolean aumentando;

        ResultadoPivo(Aresta arestaSaindo, int delta, boolean aumentando) {
            this.arestaSaindo = arestaSaindo;
            this.delta = delta;
            this.aumentando = aumentando;
        }
    }
}
