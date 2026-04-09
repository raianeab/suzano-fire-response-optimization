package dominio;

/**
 * Classe que representa uma Equipe operacional.
 *
 * Uma equipe é composta por brigadistas e possui um tipo
 * específico de atuação, além de um status de disponibilidade.
 *
 * Essa classe é responsável por armazenar as informações
 * da equipe e controlar sua disponibilidade para atendimento
 * de ocorrências.
 *
 * @author G02
 * @version 1.0
 */
public class Equipe {

    private Long id;
    private String tipo;
    private int quantidadeBrigadistas;
    private String disponibilidade;

    /**
     * Construtor da classe Equipe.
     *
     * Inicializa a equipe com seu tipo, quantidade de brigadistas
     * e status de disponibilidade.
     *
     * @param tipo tipo da equipe (ex: terrestre, resgate, especializada)
     * @param quantidadeBrigadistas número de brigadistas que compõem a equipe
     * @param disponibilidade status atual da equipe
     */
    public Equipe(String tipo, int quantidadeBrigadistas, String disponibilidade) {
        this.tipo = tipo;
        this.quantidadeBrigadistas = quantidadeBrigadistas;
        this.disponibilidade = disponibilidade;
    }

    /**
     * Retorna o identificador único da equipe.
     *
     * @return id da equipe
     */
    public Long getId() {
        return id;
    }

    /**
     * Retorna o tipo da equipe.
     *
     * @return tipo da equipe
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * Retorna a quantidade de brigadistas da equipe.
     *
     * @return número de brigadistas
     */
    public int getQuantidadeBrigadistas() {
        return quantidadeBrigadistas;
    }

    /**
     * Retorna o status de disponibilidade da equipe.
     *
     * @return disponibilidade atual da equipe
     */
    public String getDisponibilidade() {
        return disponibilidade;
    }

    /**
     * Atualiza o tipo da equipe.
     *
     * @param tipo novo tipo da equipe
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * Atualiza a quantidade de brigadistas da equipe.
     *
     * @param quantidadeBrigadistas nova quantidade de brigadistas
     */
    public void setQuantidadeBrigadistas(int quantidadeBrigadistas) {
        this.quantidadeBrigadistas = quantidadeBrigadistas;
    }

    /**
     * Atualiza o status de disponibilidade da equipe.
     *
     * @param disponibilidade novo status da equipe
     */
    public void setDisponibilidade(String disponibilidade) {
        this.disponibilidade = disponibilidade;
    }

    /**
     * Verifica se a equipe está disponível para atendimento.
     *
     * A equipe é considerada disponível quando o status
     * for igual a "Disponível".
     *
     * @return true se a equipe estiver disponível,
     *         false caso contrário
     */
    public boolean verificarDisponibilidade() {
        return "Disponível".equals(this.disponibilidade);
    }

    /**
     * Atualiza o status da equipe para "Em Operação"
     * caso esteja disponível.
     *
     * O método altera o estado interno da equipe apenas
     * se ela estiver apta para atendimento.
     */
    public void atenderOcorrencia() {
        if (verificarDisponibilidade()) {
            this.disponibilidade = "Em Operação";
        }
    }
}