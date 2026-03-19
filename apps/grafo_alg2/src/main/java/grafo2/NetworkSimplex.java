package grafo2;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementação do algoritmo Network Simplex para o problema de
 * Fluxo de Custo Mínimo aplicado à alocação de recursos de combate a incêndios.
 *
 * O algoritmo aloca recursos de Rastreadores às OcorrenciasIncendio com o
 * menor custo logístico total, respeitando:
 *  - Oferta disponível de cada Rastreador
 *  - Demanda de recursos de cada OcorrenciaIncendio
 *  - Capacidade das RotaAcesso entre cada par (Rastreador, Ocorrência)
 *
 * Etapas do algoritmo:
 *  1. Inicialização via Big-M (InicializadorRede) — gera solução básica viável
 *  2. Seleção da aresta entrante — regra de Dantzig (maior custo reduzido violado)
 *  3. Determinação do ciclo e da aresta sainte — percorre a árvore até o LCA
 *  4. Pivoteamento — envia delta de fluxo e atualiza a árvore
 *  5. Critério de parada — nenhuma aresta viola a condição de otimalidade
 *
 * Condições de otimalidade (custo reduzido c̄ij = cij − πi + πj):
 *  - c̄ij ≥ 0 para arestas LOWER
 *  - c̄ij ≤ 0 para arestas UPPER
 *  - c̄ij = 0 para arestas ARVORE (garantido pelo cálculo de potenciais)
 *
 * @author G02
 * @version 1.0
 */
public class NetworkSimplex {

    /** Tolerância numérica para verificação de otimalidade. */
    private static final double EPS = 1e-9;

    /** Número máximo de iterações antes de encerrar por ITERACOES_MAX. */
    private static final int MAX_ITERACOES = 100_000;

    private final Grafo grafo;

    /** Modo de depuração: imprime informações por iteração se true. */
    private boolean debug = false;

    // -------------------------------------------------------------------------
    // Construtor
    // -------------------------------------------------------------------------

    /**
     * Cria o algoritmo para o grafo informado.
     *
     * @param grafo grafo de fluxo já construído
     */
    public NetworkSimplex(Grafo grafo) {
        this.grafo = grafo;
    }

    /**
     * Ativa ou desativa o modo de depuração.
     *
     * @param debug true para ativar
     */
    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    // =========================================================================
    // Método principal
    // =========================================================================

    /**
     * Executa o Network Simplex e retorna o resultado da alocação.
     *
     * @return resultado com status, custo total, alocação e número de iterações
     */
    public ResultadoNetworkSimplex resolver() {

        // ── Fase 1: Inicialização ─────────────────────────────────────────────
        InicializadorRede inicializador = new InicializadorRede(grafo);
        ArvoreBase arvore = inicializador.inicializar();

        int iter = 0;

        // ── Fase 2: Iterações do Network Simplex ──────────────────────────────
        while (iter < MAX_ITERACOES) {

            // 2a. Seleciona a aresta entrante pela regra de Dantzig
            Aresta entrante = selecionarArestaEntrante(arvore);

            if (entrante == null) {
                // Nenhuma violação — solução ótima
                break;
            }

            if (debug) {
                System.out.printf(
                        "[Iter %4d] Entrante: aresta(%d→%d)  c̄=%.6f%n",
                        iter + 1,
                        entrante.getOrigem().getId(),
                        entrante.getDestino().getId(),
                        entrante.custoReduzido());
            }

            // 2b. Determina o ciclo, delta e aresta sainte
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

            // 2c. Pivô
            arvore.pivotar(entrante, rp.arestaSaindo, rp.delta);
            iter++;
        }

        // ── Fase 3: Verificações finais ───────────────────────────────────────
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
                    ResultadoNetworkSimplex.Status.INFACTIVEL,
                    grafo.getTipoRecurso(),
                    Double.POSITIVE_INFINITY,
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
     * Seleciona a aresta não-básica com maior violação da condição de otimalidade.
     *
     * Regra de Dantzig:
     *  - Aresta LOWER: viola se c̄ij < −EPS
     *  - Aresta UPPER: viola se c̄ij > +EPS
     *
     * Arestas reversas são excluídas da seleção.
     *
     * @param arvore árvore base atual
     * @return aresta entrante, ou null se a solução já for ótima
     */
    private Aresta selecionarArestaEntrante(ArvoreBase arvore) {
        Aresta melhor = null;
        double maiorViolacao = EPS;

        for (Aresta a : arvore.getArestasNaoBasicas()) {
            if (a.isReversa()) continue;

            double cr = a.custoReduzido();
            double violacao = 0;

            switch (a.getEstado()) {
                case LOWER:
                    violacao = -cr;
                    break;
                case UPPER:
                    violacao = cr;
                    break;
                default:
                    break;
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
     * calcula o delta máximo de fluxo e identifica a aresta sainte.
     *
     * @param arvore   árvore base atual
     * @param entrante aresta que vai entrar na base
     * @return resultado do pivô, ou null se ilimitado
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

        // Percorre u → lca
        No atual = u;
        while (atual != null && !atual.equals(lca)) {
            Aresta ap = atual.getArestaPai();
            if (ap == null) break;
            No pai = atual.getPai();
            int cap = calcularCapResidual(ap, pai, aumentando, true);
            if (cap < delta) {
                delta = cap;
                saindo = ap;
            }
            atual = pai;
        }

        // Percorre v → lca
        atual = v;
        while (atual != null && !atual.equals(lca)) {
            Aresta ap = atual.getArestaPai();
            if (ap == null) break;
            No pai = atual.getPai();
            int cap = calcularCapResidual(ap, pai, aumentando, false);
            if (cap < delta) {
                delta = cap;
                saindo = ap;
            }
            atual = pai;
        }

        // Considera a própria aresta entrante
        int capEntrante = aumentando
                ? entrante.capacidadeResidualDireta()
                : entrante.capacidadeResidualReversa();
        if (capEntrante < delta) {
            delta = capEntrante;
            saindo = entrante;
        }

        if (saindo == null) return null;

        return new ResultadoPivo(saindo, delta, aumentando);
    }

    /**
     * Calcula a capacidade residual de uma aresta da árvore no sentido do ciclo.
     *
     * @param ap         aresta-pai sendo avaliada
     * @param pai        nó pai
     * @param aumentando true se o fluxo está aumentando
     * @param ladoU      true se lado u, false se lado v
     * @return capacidade residual
     */
    private int calcularCapResidual(Aresta ap, No pai,
                                     boolean aumentando, boolean ladoU) {
        boolean arestaPaiDireta = ap.getOrigem().equals(pai);
        if (ladoU) {
            return arestaPaiDireta
                    ? (aumentando ? ap.capacidadeResidualReversa() : ap.capacidadeResidualDireta())
                    : (aumentando ? ap.capacidadeResidualDireta()  : ap.capacidadeResidualReversa());
        } else {
            return arestaPaiDireta
                    ? (aumentando ? ap.capacidadeResidualDireta()  : ap.capacidadeResidualReversa())
                    : (aumentando ? ap.capacidadeResidualReversa() : ap.capacidadeResidualDireta());
        }
    }

    // =========================================================================
    // Classe interna: resultado do pivô
    // =========================================================================

    /**
     * Armazena a aresta sainte, o delta e a direção do fluxo para um pivô.
     */
    private static class ResultadoPivo {

        /** Aresta que vai sair da base. */
        final Aresta arestaSaindo;

        /** Quantidade de fluxo a ser enviada no ciclo. */
        final int delta;

        /** true se o fluxo está aumentando (entrante era LOWER). */
        final boolean aumentando;

        ResultadoPivo(Aresta arestaSaindo, int delta, boolean aumentando) {
            this.arestaSaindo = arestaSaindo;
            this.delta = delta;
            this.aumentando = aumentando;
        }
    }
}