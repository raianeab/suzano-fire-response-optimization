package grafo2;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa um nó (vértice) no grafo de fluxo de custo mínimo.
 *
 * Um nó pode ser:
 *  - Nó de origem: representa um Rastreador ativo (oferta de recursos)
 *  - Nó de destino: representa uma OcorrenciaIncendio (demanda de recursos)
 *  - Nó artificial: criado pelo InicializadorRede para gerar solução básica inicial
 *
 * O nó é independente do package dominio — guarda apenas id, tipo e demanda.
 * O mapeamento entre id e objetos do domínio fica no Main.
 *
 * @author G02
 * @version 1.0
 */
public class No {

    /** Tipo do nó no grafo. */
    public enum Tipo {
        ORIGEM,     // Rastreador (nó de oferta)
        DESTINO,    // OcorrenciaIncendio (nó de demanda)
        ARTIFICIAL  // Nó auxiliar da inicialização Big-M
    }

    private final long id;
    private final Tipo tipo;

    /**
     * Demanda do nó:
     *  - ORIGEM:     negativo (oferta = quantidade disponível de recursos)
     *  - DESTINO:    positivo (demanda = quantidade necessária de recursos)
     *  - ARTIFICIAL: zero
     */
    private int demanda;

    /** Lista de arestas que saem deste nó (lista de adjacência). */
    private final List<Aresta> arestas;

    // -------------------------------------------------------------------------
    // Campos usados pelo Network Simplex (árvore geradora básica)
    // -------------------------------------------------------------------------

    /** Nó pai na árvore geradora. */
    private No pai;

    /** Aresta que conecta este nó ao seu pai na árvore. */
    private Aresta arestaPai;

    /** Potencial (preço dual) π do nó — usado para calcular custo reduzido. */
    private double potencial;

    /** Profundidade na árvore geradora. */
    private int profundidade;

    /** Filho mais à esquerda na estrutura de encadeamento da árvore. */
    private No filhoEsq;

    /** Irmão à direita na estrutura de encadeamento da árvore. */
    private No irmaoDir;

    // -------------------------------------------------------------------------
    // Construtores
    // -------------------------------------------------------------------------

    /**
     * Construtor para nó de origem (Rastreador).
     * Demanda é definida depois via {@link #setDemanda(int)}.
     *
     * @param id id do rastreador no domínio
     */
    public No(long id) {
        this.id = id;
        this.tipo = Tipo.ORIGEM;
        this.demanda = 0;
        this.arestas = new ArrayList<>();
    }

    /**
     * Construtor para nó de destino (OcorrenciaIncendio) ou artificial.
     *
     * @param id      id da ocorrência ou id artificial
     * @param demanda quantidade de recursos necessária (positivo para destino)
     * @param tipo    {@link Tipo#DESTINO} ou {@link Tipo#ARTIFICIAL}
     */
    public No(long id, int demanda, Tipo tipo) {
        this.id = id;
        this.tipo = tipo;
        this.demanda = demanda;
        this.arestas = new ArrayList<>();
    }

    // -------------------------------------------------------------------------
    // Métodos de lista de adjacência
    // -------------------------------------------------------------------------

    /**
     * Adiciona uma aresta que parte deste nó.
     *
     * @param aresta aresta a ser adicionada
     */
    public void adicionarAresta(Aresta aresta) {
        arestas.add(aresta);
    }

    // -------------------------------------------------------------------------
    // Getters e Setters
    // -------------------------------------------------------------------------

    /**
     * Retorna o identificador do nó.
     *
     * @return id do nó
     */
    public long getId() {
        return id;
    }

    /**
     * Retorna o tipo do nó (ORIGEM, DESTINO ou ARTIFICIAL).
     *
     * @return tipo do nó
     */
    public Tipo getTipo() {
        return tipo;
    }

    /**
     * Retorna a demanda do nó.
     * Positivo para destino, negativo para origem, zero para artificial.
     *
     * @return demanda do nó
     */
    public int getDemanda() {
        return demanda;
    }

    /**
     * Atualiza a demanda do nó.
     *
     * @param demanda novo valor de demanda
     */
    public void setDemanda(int demanda) {
        this.demanda = demanda;
    }

    /**
     * Retorna a lista de arestas que partem deste nó.
     *
     * @return lista de arestas de saída
     */
    public List<Aresta> getArestas() {
        return arestas;
    }

    /**
     * Verifica se este nó é de origem (Rastreador).
     *
     * @return true se for nó de origem
     */
    public boolean isOrigem() {
        return tipo == Tipo.ORIGEM;
    }

    /**
     * Verifica se este nó é de destino (OcorrenciaIncendio).
     *
     * @return true se for nó de destino
     */
    public boolean isDestino() {
        return tipo == Tipo.DESTINO;
    }

    /**
     * Verifica se este nó é artificial (criado pelo InicializadorRede).
     *
     * @return true se for nó artificial
     */
    public boolean isArtificial() {
        return tipo == Tipo.ARTIFICIAL;
    }

    /**
     * Retorna o nó pai na árvore geradora básica.
     *
     * @return nó pai
     */
    public No getPai() {
        return pai;
    }

    /**
     * Define o nó pai na árvore geradora básica.
     *
     * @param pai nó pai
     */
    public void setPai(No pai) {
        this.pai = pai;
    }

    /**
     * Retorna a aresta que conecta este nó ao seu pai.
     *
     * @return aresta-pai
     */
    public Aresta getArestaPai() {
        return arestaPai;
    }

    /**
     * Define a aresta que conecta este nó ao seu pai.
     *
     * @param arestaPai aresta-pai
     */
    public void setArestaPai(Aresta arestaPai) {
        this.arestaPai = arestaPai;
    }

    /**
     * Retorna o potencial (preço dual) π do nó.
     *
     * @return potencial do nó
     */
    public double getPotencial() {
        return potencial;
    }

    /**
     * Define o potencial (preço dual) π do nó.
     *
     * @param potencial novo potencial
     */
    public void setPotencial(double potencial) {
        this.potencial = potencial;
    }

    /**
     * Retorna a profundidade do nó na árvore geradora.
     *
     * @return profundidade
     */
    public int getProfundidade() {
        return profundidade;
    }

    /**
     * Define a profundidade do nó na árvore geradora.
     *
     * @param profundidade nova profundidade
     */
    public void setProfundidade(int profundidade) {
        this.profundidade = profundidade;
    }

    /**
     * Retorna o filho mais à esquerda na árvore.
     *
     * @return filho esquerdo
     */
    public No getFilhoEsq() {
        return filhoEsq;
    }

    /**
     * Define o filho mais à esquerda na árvore.
     *
     * @param filhoEsq filho esquerdo
     */
    public void setFilhoEsq(No filhoEsq) {
        this.filhoEsq = filhoEsq;
    }

    /**
     * Retorna o irmão à direita na árvore.
     *
     * @return irmão direito
     */
    public No getIrmaoDir() {
        return irmaoDir;
    }

    /**
     * Define o irmão à direita na árvore.
     *
     * @param irmaoDir irmão direito
     */
    public void setIrmaoDir(No irmaoDir) {
        this.irmaoDir = irmaoDir;
    }

    @Override
    public String toString() {
        return "No{id=" + id + ", tipo=" + tipo +
               ", demanda=" + demanda + ", potencial=" + potencial + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof No)) return false;
        No no = (No) o;
        return id == no.id && tipo == no.tipo;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id) * 31 + tipo.hashCode();
    }
}