package grafo2;

/**
 * Representa uma aresta dirigida no grafo de fluxo de custo mínimo.
 *
 * Cada aresta conecta um Rastreador (origem) a uma OcorrenciaIncendio (destino)
 * e carrega o custo logístico calculado a partir de distância, tempo estimado
 * e dificuldade do terreno da RotaAcesso.
 *
 * Uma aresta pode estar em três estados na solução básica do Network Simplex:
 *  - ARVORE: aresta básica (pertence à árvore geradora)
 *  - LOWER:  não-básica com fluxo = capacidade inferior (normalmente 0)
 *  - UPPER:  não-básica com fluxo = capacidade superior (saturada)
 *
 * Para o grafo residual, cada aresta direta possui uma aresta reversa associada,
 * que permite desfazer fluxo durante o pivoteamento.
 *
 * @author G02
 * @version 1.0
 */
public class Aresta {

    /**
     * Estado da aresta na solução básica do Network Simplex.
     */
    public enum Estado {
        /** Aresta básica — pertence à árvore geradora. */
        ARVORE,
        /** Não-básica no limite inferior (fluxo = capacidadeInferior). */
        LOWER,
        /** Não-básica no limite superior (fluxo = capacidadeSuperior). */
        UPPER
    }

    private final long id;
    private final No origem;
    private final No destino;

    /**
     * Custo logístico da aresta — calculado a partir de distância (Haversine),
     * tempo estimado e dificuldade do terreno da RotaAcesso.
     */
    private final double custoLogistico;

    /** Capacidade inferior da aresta (lower bound). Normalmente 0. */
    private final int capacidadeInferior;

    /**
     * Capacidade superior da aresta (upper bound).
     * Quantidade máxima do tipo de recurso alocável por esta rota.
     */
    private final int capacidadeSuperior;

    /** Fluxo atual enviado por esta aresta. */
    private int fluxo;

    /** Estado atual na solução básica. */
    private Estado estado;

    /**
     * Indica se esta aresta é reversa (para o grafo residual).
     * Arestas reversas têm custo negativo e permitem desfazer fluxo.
     */
    private final boolean reversa;

    /**
     * Referência à aresta original correspondente (só preenchida se reversa=true).
     */
    private final Aresta arestaOriginal;

    // -------------------------------------------------------------------------
    // Construtores
    // -------------------------------------------------------------------------

    /**
     * Construtor para aresta direta com lower bound e upper bound explícitos.
     *
     * @param id                 identificador único da aresta
     * @param origem             nó de origem
     * @param destino            nó de destino
     * @param custoLogistico     custo logístico da rota
     * @param capacidadeInferior limite inferior de fluxo
     * @param capacidadeSuperior capacidade máxima
     */
    public Aresta(long id, No origem, No destino, double custoLogistico,
                  int capacidadeInferior, int capacidadeSuperior) {
        if (capacidadeInferior < 0)
            throw new IllegalArgumentException(
                    "Capacidade inferior não pode ser negativa. Aresta id=" + id);
        if (capacidadeSuperior < capacidadeInferior)
            throw new IllegalArgumentException(
                    "Capacidade superior deve ser >= inferior. Aresta id=" + id);
        this.id = id;
        this.origem = origem;
        this.destino = destino;
        this.custoLogistico = custoLogistico;
        this.capacidadeInferior = capacidadeInferior;
        this.capacidadeSuperior = capacidadeSuperior;
        this.fluxo = capacidadeInferior;
        this.estado = Estado.LOWER;
        this.reversa = false;
        this.arestaOriginal = null;
    }

    /**
     * Construtor simplificado com capacidade inferior = 0.
     *
     * @param id                 identificador único da aresta
     * @param origem             nó de origem
     * @param destino            nó de destino
     * @param custoLogistico     custo logístico da rota
     * @param capacidadeSuperior capacidade máxima
     */
    public Aresta(long id, No origem, No destino, double custoLogistico,
                  int capacidadeSuperior) {
        this(id, origem, destino, custoLogistico, 0, capacidadeSuperior);
    }

    /**
     * Construtor para aresta reversa (grafo residual).
     *
     * @param id             id da aresta reversa
     * @param origem         nó de origem (destino da aresta original)
     * @param destino        nó de destino (origem da aresta original)
     * @param arestaOriginal aresta direta correspondente
     */
    public Aresta(long id, No origem, No destino, Aresta arestaOriginal) {
        this.id = id;
        this.origem = origem;
        this.destino = destino;
        this.custoLogistico = -arestaOriginal.getCustoLogistico();
        this.capacidadeInferior = 0;
        this.capacidadeSuperior = arestaOriginal.getCapacidadeSuperior();
        this.fluxo = 0;
        this.estado = Estado.LOWER;
        this.reversa = true;
        this.arestaOriginal = arestaOriginal;
    }

    // -------------------------------------------------------------------------
    // Métodos de fluxo e residual
    // -------------------------------------------------------------------------

    /**
     * Retorna a capacidade residual na direção direta (origem → destino).
     *
     * @return capacidade residual direta
     */
    public int capacidadeResidualDireta() {
        return capacidadeSuperior - fluxo;
    }

    /**
     * Retorna a capacidade residual na direção reversa (destino → origem).
     *
     * @return capacidade residual reversa
     */
    public int capacidadeResidualReversa() {
        return fluxo - capacidadeInferior;
    }

    /**
     * Calcula o custo reduzido da aresta: c̄ij = cij − πi + πj.
     *
     * @return custo reduzido
     */
    public double custoReduzido() {
        return custoLogistico
                - origem.getPotencial()
                + destino.getPotencial();
    }

    /**
     * Adiciona delta ao fluxo atual.
     *
     * @param delta variação de fluxo
     */
    public void adicionarFluxo(int delta) {
        int novoFluxo = this.fluxo + delta;
        if (novoFluxo < capacidadeInferior || novoFluxo > capacidadeSuperior) {
            throw new IllegalArgumentException(
                    "Fluxo " + novoFluxo + " fora dos limites [" +
                    capacidadeInferior + ", " + capacidadeSuperior +
                    "] na aresta id=" + id);
        }
        this.fluxo = novoFluxo;
    }

    /**
     * Verifica se a aresta pertence à árvore geradora básica.
     *
     * @return true se for aresta básica
     */
    public boolean isBasica() {
        return estado == Estado.ARVORE;
    }

    // -------------------------------------------------------------------------
    // Getters e Setters
    // -------------------------------------------------------------------------

    /** @return id da aresta */
    public long getId() { return id; }

    /** @return nó de origem */
    public No getOrigem() { return origem; }

    /** @return nó de destino */
    public No getDestino() { return destino; }

    /** @return custo logístico */
    public double getCustoLogistico() { return custoLogistico; }

    /** @return capacidade inferior */
    public int getCapacidadeInferior() { return capacidadeInferior; }

    /** @return capacidade superior */
    public int getCapacidadeSuperior() { return capacidadeSuperior; }

    /** @return fluxo atual */
    public int getFluxo() { return fluxo; }

    /** @param fluxo novo fluxo */
    public void setFluxo(int fluxo) { this.fluxo = fluxo; }

    /** @return estado atual */
    public Estado getEstado() { return estado; }

    /** @param estado novo estado */
    public void setEstado(Estado estado) { this.estado = estado; }

    /** @return true se aresta reversa */
    public boolean isReversa() { return reversa; }

    /** @return aresta original (se reversa) */
    public Aresta getArestaOriginal() { return arestaOriginal; }

    @Override
    public String toString() {
        return "Aresta{id=" + id +
               ", " + origem.getId() + "->" + destino.getId() +
               ", custo=" + String.format("%.4f", custoLogistico) +
               ", cap=[" + capacidadeInferior + "," + capacidadeSuperior + "]" +
               ", fluxo=" + fluxo +
               ", estado=" + estado +
               (reversa ? ", REVERSA" : "") + "}";
    }
}