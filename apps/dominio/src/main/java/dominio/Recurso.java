package dominio;

/**
 * Classe abstrata que representa um Recurso genérico do sistema.
 *
 * Um recurso possui atributos básicos como identificador,
 * tipo, status, disponibilidade e nível de necessidade.
 *
 * Essa classe serve como base para especializações,
 * como Equipamento ou outros tipos de recursos,
 * promovendo reutilização e organização por herança.
 *
 * Não pode ser instanciada diretamente, apenas por meio
 * de subclasses concretas.
 *
 * @author G02
 * @version 1.0
 */
public abstract class Recurso {

    private Long id;
    private String tipo;
    private String status;
    private Boolean disponibilidade;
    private String necessidade;

    /**
     * Construtor da classe Recurso.
     *
     * Inicializa os atributos fundamentais de um recurso.
     *
     * @param tipo tipo do recurso
     * @param status status atual do recurso
     * @param disponibilidade indica se o recurso está disponível
     * @param necessidade nível ou descrição de necessidade do recurso
     */
    public Recurso(String tipo, String status, Boolean disponibilidade, String necessidade) {
        this.tipo = tipo;
        this.status = status;
        this.disponibilidade = disponibilidade;
        this.necessidade = necessidade;
    }

    /**
     * Retorna o identificador único do recurso.
     *
     * @return id do recurso
     */
    public Long getId() {
        return id;
    }

    /**
     * Retorna o tipo do recurso.
     *
     * @return tipo do recurso
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * Retorna o status atual do recurso.
     *
     * @return status do recurso
     */
    public String getStatus() {
        return status;
    }

    /**
     * Retorna a disponibilidade do recurso.
     *
     * @return true se o recurso estiver disponível,
     *         false caso contrário
     */
    public Boolean getDisponibilidade() {
        return disponibilidade;
    }

    /**
     * Retorna o nível ou descrição de necessidade do recurso.
     *
     * @return necessidade do recurso
     */
    public String getNecessidade() {
        return necessidade;
    }

    /**
     * Atualiza o tipo do recurso.
     *
     * @param tipo novo tipo do recurso
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * Atualiza o status do recurso.
     *
     * @param status novo status do recurso
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Atualiza a disponibilidade do recurso.
     *
     * @param disponibilidade nova disponibilidade do recurso
     */
    public void setDisponibilidade(Boolean disponibilidade) {
        this.disponibilidade = disponibilidade;
    }

    /**
     * Atualiza o nível ou descrição de necessidade do recurso.
     *
     * @param necessidade nova necessidade do recurso
     */
    public void setNecessidade(String necessidade) {
        this.necessidade = necessidade;
    }

    /**
     * Verifica se o recurso está disponível.
     *
     * O método retorna o valor atual do atributo disponibilidade.
     *
     * @return true se o recurso estiver disponível,
     *         false caso contrário
     */
    public boolean verificarDisponibilidade() {
        return this.disponibilidade;
    }
}