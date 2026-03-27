package grafo2;

import java.util.ArrayList;
import java.util.List;

/**
 * Gera a solução básica inicial viável para o Network Simplex usando Big-M.
 *
 * @author G02
 * @version 1.3
 */
public class InicializadorRede {

    public static final double BIG_M = 1e9;

    private final Grafo grafo;
    private No noArtificial;

    /** Arestas Big-M para nós de ORIGEM e DESTINO reais — indicam infactibilidade. */
    private final List<Aresta> arestasArtificiais;

    /** Arestas de conexão dos nós de balanceamento — NÃO indicam infactibilidade. */
    private final List<Aresta> arestasBalanceamento;

    /**
     * Cria o inicializador para o grafo fornecido.
     *
     * @param grafo grafo de fluxo de custo mínimo a ser inicializado
     */
    public InicializadorRede(Grafo grafo) {
        this.grafo = grafo;
        this.arestasArtificiais  = new ArrayList<>();
        this.arestasBalanceamento = new ArrayList<>();
    }

    /**
     * Gera a solução básica inicial viável usando Big-M: conecta todas as origens
     * e destinos ao nó artificial com arestas de custo BIG_M e fluxo pré-definido,
     * garantindo factibilidade inicial para o Network Simplex.
     *
     * @return árvore geradora básica inicializada com potenciais calculados
     */
    public ArvoreBase inicializar() {

        // 1. Descobre o maior ID entre todos os nós existentes (incluindo balanceamento)
        long idArtificial = gerarIdArtificial();
        noArtificial = grafo.adicionarNoArtificial(idArtificial);

        // 2. Origens reais (clusters) → Artificial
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

        // 3. Artificial → Destinos reais (ocorrências)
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

        // 4. Conecta nós artificiais de balanceamento (transbordo/fonte fictícia).
        //    Eles estão em getTodosNos() mas NÃO em nosOrigem/nosDestino.
        //    Sem conexão ficam com potencial 0 e distorcem todos os custos reduzidos.
        //    Armazenados em arestasBalanceamento — não indicam infactibilidade.
        for (No no : grafo.getTodosNos()) {
            if (no.getId() == idArtificial) continue;
            if (no.getPai() != null) continue; // já conectado acima

            int demanda = no.getDemanda();
            if (demanda > 0) {
                // Transbordo: Artificial → Transbordo  (absorve excesso de oferta)
                Aresta art = grafo.adicionarArestaArtificial(
                        noArtificial, no, BIG_M, demanda + 1);
                art.setFluxo(demanda);
                art.setEstado(Aresta.Estado.ARVORE);
                arestasBalanceamento.add(art); // <-- balanceamento, não infactibilidade
                no.setPai(noArtificial);
                no.setArestaPai(art);
                no.setProfundidade(1);
            } else if (demanda < 0) {
                // Fonte fictícia: Fonte → Artificial  (supre déficit)
                int oferta = Math.abs(demanda);
                Aresta art = grafo.adicionarArestaArtificial(
                        no, noArtificial, BIG_M, oferta + 1);
                art.setFluxo(oferta);
                art.setEstado(Aresta.Estado.ARVORE);
                arestasBalanceamento.add(art); // <-- balanceamento, não infactibilidade
                no.setPai(noArtificial);
                no.setArestaPai(art);
                no.setProfundidade(1);
            }
        }

        // 5. Arestas reais começam como LOWER
        for (Aresta a : grafo.getArestas()) {
            if (!arestasArtificiais.contains(a) && !arestasBalanceamento.contains(a)) {
                a.setEstado(Aresta.Estado.LOWER);
            }
        }

        // 6. Inicializa árvore e calcula potenciais
        ArvoreBase arvore = new ArvoreBase(grafo, idArtificial);
        arvore.inicializar();
        arvore.calcularPotenciais();

        return arvore;
    }

    /**
     * Verifica infactibilidade: só considera arestas de origens/destinos REAIS
     * com fluxo > 0 ao final. Arestas de balanceamento são ignoradas — elas
     * representam excesso/déficit estrutural, não infactibilidade.
     */
    public boolean solucaoUsaArtificiais() {
        for (Aresta a : arestasArtificiais) {
            if (a.getFluxo() > 0 && a.isBasica()) return true;
        }
        return false;
    }

    /**
     * Gera um id único para o nó artificial, garantindo que não colida
     * com nenhum id já existente no grafo.
     *
     * @return id para o nó artificial (max id existente + 1)
     */
    private long gerarIdArtificial() {
        long maxId = 0;
        for (No n : grafo.getTodosNos()) maxId = Math.max(maxId, n.getId());
        return maxId + 1;
    }

    /** @return nó artificial criado para a inicialização Big-M */
    public No getNoArtificial() { return noArtificial; }

    /**
     * Retorna todas as arestas artificiais criadas durante a inicialização,
     * incluindo as de balanceamento.
     *
     * @return lista de arestas artificiais e de balanceamento
     */
    public List<Aresta> getArestasArtificiais() {
        List<Aresta> todas = new ArrayList<>(arestasArtificiais);
        todas.addAll(arestasBalanceamento);
        return todas;
    }
}
