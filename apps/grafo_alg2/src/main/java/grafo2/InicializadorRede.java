package grafo2;

import java.util.ArrayList;
import java.util.List;

/**
 * Gera a solução básica inicial viável para o Network Simplex
 * usando o método Big-M (nó artificial).
 *
 * Estratégia:
 *  1. Adiciona um nó artificial que será a raiz da árvore inicial.
 *  2. Para cada nó de origem (Rastreador com oferta), cria uma aresta artificial
 *     do nó para o artificial com custo Big-M e fluxo = oferta.
 *  3. Para cada nó de destino (OcorrenciaIncendio com demanda), cria uma aresta
 *     artificial do artificial para o nó com custo Big-M e fluxo = demanda.
 *  4. Essas arestas formam a árvore base inicial (todas marcadas como ARVORE).
 *  5. Todas as arestas reais começam como não-básicas (LOWER).
 *
 * Se ao final da otimização alguma aresta artificial ainda tiver fluxo > 0,
 * o problema é infactível (não há recursos suficientes para a demanda).
 *
 * @author G02
 * @version 1.0
 */
public class InicializadorRede {

    /**
     * Custo penalizador (Big-M) para arestas artificiais.
     * Maior que qualquer custo logístico real do problema.
     */
    public static final double BIG_M = 1e9;

    private final Grafo grafo;

    /** Nó artificial criado como raiz da árvore inicial. */
    private No noArtificial;

    /** Arestas artificiais criadas durante a inicialização. */
    private final List<Aresta> arestasArtificiais;

    // -------------------------------------------------------------------------
    // Construtor
    // -------------------------------------------------------------------------

    /**
     * Cria o inicializador para o grafo informado.
     *
     * @param grafo grafo de fluxo a ser inicializado
     */
    public InicializadorRede(Grafo grafo) {
        this.grafo = grafo;
        this.arestasArtificiais = new ArrayList<>();
    }

    // -------------------------------------------------------------------------
    // Inicialização
    // -------------------------------------------------------------------------

    /**
     * Configura a solução básica inicial e retorna a ArvoreBase pronta
     * com potenciais calculados.
     *
     * @return ArvoreBase inicializada com potenciais calculados
     * @throws IllegalStateException se o grafo não estiver balanceado
     */
    public ArvoreBase inicializar() {
        if (!grafo.isBalanceado()) {
            throw new IllegalStateException(
                    "Grafo não balanceado para o recurso '" +
                    grafo.getTipoRecurso() + "'. " +
                    "Verifique se a soma das demandas é zero.");
        }

        // 1. Cria o nó artificial (raiz)
        long idArtificial = gerarIdArtificial();
        noArtificial = grafo.adicionarNoArtificial(idArtificial);

        // 2. Arestas artificiais para nós de origem (Rastreadores)
        //    Rastreador → Artificial  |  fluxo = oferta (|demanda negativa|)
        for (No no : grafo.getNosOrigem()) {
            int oferta = Math.abs(no.getDemanda());
            Aresta art = grafo.adicionarArestaArtificial(
                    no, noArtificial, BIG_M, oferta + 1);
            art.setFluxo(oferta);
            art.setEstado(Aresta.Estado.ARVORE);
            arestasArtificiais.add(art);

            no.setPai(noArtificial);
            no.setArestaPai(art);
            no.setProfundidade(1);
        }

        // 3. Arestas artificiais para nós de destino (OcorrenciaIncendio)
        //    Artificial → OcorrenciaIncendio  |  fluxo = demanda
        for (No no : grafo.getNosDestino()) {
            int demanda = no.getDemanda();
            Aresta art = grafo.adicionarArestaArtificial(
                    noArtificial, no, BIG_M, demanda + 1);
            art.setFluxo(demanda);
            art.setEstado(Aresta.Estado.ARVORE);
            arestasArtificiais.add(art);

            no.setPai(noArtificial);
            no.setArestaPai(art);
            no.setProfundidade(1);
        }

        // 4. Arestas reais começam como LOWER (não-básicas)
        for (Aresta a : grafo.getArestas()) {
            if (!arestasArtificiais.contains(a)) {
                a.setEstado(Aresta.Estado.LOWER);
            }
        }

        // 5. Inicializa ArvoreBase e calcula potenciais
        ArvoreBase arvore = new ArvoreBase(grafo, idArtificial);
        arvore.inicializar();
        arvore.calcularPotenciais();

        return arvore;
    }

    // -------------------------------------------------------------------------
    // Verificações pós-otimização
    // -------------------------------------------------------------------------

    /**
     * Verifica se a solução final ainda utiliza arestas artificiais com fluxo > 0,
     * indicando que a demanda de recursos não pôde ser totalmente satisfeita.
     *
     * @return true se o problema for infactível
     */
    public boolean solucaoUsaArtificiais() {
        for (Aresta a : arestasArtificiais) {
            if (a.getFluxo() > 0 && a.isBasica()) {
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Auxiliares
    // -------------------------------------------------------------------------

    /**
     * Gera um id único para o nó artificial, maior que qualquer id existente.
     *
     * @return id único para o nó artificial
     */
    private long gerarIdArtificial() {
        long maxId = 0;
        for (No n : grafo.getNosOrigem()) maxId = Math.max(maxId, n.getId());
        for (No n : grafo.getNosDestino()) maxId = Math.max(maxId, n.getId());
        return maxId + 1;
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    /**
     * Retorna o nó artificial criado durante a inicialização.
     *
     * @return nó artificial
     */
    public No getNoArtificial() {
        return noArtificial;
    }

    /**
     * Retorna a lista de arestas artificiais criadas.
     *
     * @return lista de arestas artificiais
     */
    public List<Aresta> getArestasArtificiais() {
        return arestasArtificiais;
    }
}