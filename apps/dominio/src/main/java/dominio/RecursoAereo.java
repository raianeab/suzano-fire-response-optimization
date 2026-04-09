package dominio;

/**
 * Classe que representa um Recurso Aéreo utilizado em operações.
 *
 * RecursoAereo é uma especialização da classe Recurso,
 * herdando seus atributos básicos (tipo, status,
 * disponibilidade e necessidade) e adicionando
 * características específicas de aeronaves.
 *
 * Esse recurso possui informações como autonomia de voo,
 * capacidade de carga, tipo de aeronave e quantidade disponível.
 *
 * É utilizado em operações que exigem deslocamento aéreo,
 * combate a incêndios ou transporte de recursos.
 *
 * @author G02
 * @version 1.0
 */
public class RecursoAereo extends Recurso {

    private int autonomiaVoo;
    private Double capacidadeCarga;
    private String tipoAeronave;
    private int quantidade;

    /**
     * Construtor da classe RecursoAereo.
     *
     * Inicializa os atributos herdados da classe Recurso
     * e os atributos específicos da aeronave.
     *
     * @param tipo tipo do recurso
     * @param status status atual do recurso
     * @param disponibilidade indica se o recurso está disponível
     * @param necessidade nível ou descrição de necessidade do recurso
     * @param autonomiaVoo autonomia de voo da aeronave (em minutos ou quilômetros)
     * @param capacidadeCarga capacidade máxima de carga da aeronave
     * @param tipoAeronave modelo ou categoria da aeronave
     * @param quantidade quantidade disponível desse recurso aéreo
     */
    public RecursoAereo(String tipo, String status, Boolean disponibilidade, String necessidade,
                        int autonomiaVoo, Double capacidadeCarga,
                        String tipoAeronave, int quantidade) {
        super(tipo, status, disponibilidade, necessidade);
        this.autonomiaVoo = autonomiaVoo;
        this.capacidadeCarga = capacidadeCarga;
        this.tipoAeronave = tipoAeronave;
        this.quantidade = quantidade;
    }

    /**
     * Retorna a autonomia de voo da aeronave.
     *
     * @return autonomia de voo
     */
    public int getAutonomiaVoo() {
        return autonomiaVoo;
    }

    /**
     * Retorna a capacidade máxima de carga da aeronave.
     *
     * @return capacidade de carga
     */
    public Double getCapacidadeCarga() {
        return capacidadeCarga;
    }

    /**
     * Retorna o tipo ou modelo da aeronave.
     *
     * @return tipo da aeronave
     */
    public String getTipoAeronave() {
        return tipoAeronave;
    }

    /**
     * Retorna a quantidade disponível do recurso aéreo.
     *
     * @return quantidade disponível
     */
    public int getQuantidade() {
        return quantidade;
    }

    /**
     * Atualiza a autonomia de voo da aeronave.
     *
     * @param autonomiaVoo nova autonomia de voo
     */
    public void setAutonomiaVoo(int autonomiaVoo) {
        this.autonomiaVoo = autonomiaVoo;
    }

    /**
     * Atualiza a capacidade máxima de carga da aeronave.
     *
     * @param capacidadeCarga nova capacidade de carga
     */
    public void setCapacidadeCarga(Double capacidadeCarga) {
        this.capacidadeCarga = capacidadeCarga;
    }

    /**
     * Atualiza o tipo ou modelo da aeronave.
     *
     * @param tipoAeronave novo tipo de aeronave
     */
    public void setTipoAeronave(String tipoAeronave) {
        this.tipoAeronave = tipoAeronave;
    }

    /**
     * Atualiza a quantidade disponível do recurso aéreo.
     *
     * @param quantidade nova quantidade disponível
     */
    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }
}