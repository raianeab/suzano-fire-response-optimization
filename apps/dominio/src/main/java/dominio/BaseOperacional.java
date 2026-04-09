package dominio;

/**
 * Classe que representa uma Base Operacional.
 *
 * Uma base operacional possui identificação, nome, descrição
 * e um status operacional que indica sua situação atual
 * (ex: Ativa, Inativa, Em manutenção).
 *
 * Essa classe é responsável apenas por armazenar e fornecer
 * acesso às informações da base.
 *
 * @author G02
 * @version 1.0
 */
public class BaseOperacional {

    private Long id;
    private String nome;
    private String statusOperacional;

    /**
     * Construtor da BaseOperacional.
     *
     * Inicializa a base com nome, descrição e status operacional.
     *
     * @param nome nome da base operacional

     * @param statusOperacional situação atual da base
     */
    public BaseOperacional( String nome, String statusOperacional) {
        this.nome = nome;
        this.statusOperacional = statusOperacional;
    }

    /**
     * Retorna o identificador único da base.
     *
     * @return id da base operacional
     */
    public Long getId() {
        return id;
    }

    /**
     * Retorna o nome da base operacional.
     *
     * @return nome da base
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna o status operacional da base.
     *
     * @return status atual da base
     */
    public String getStatusOperacional() {
        return statusOperacional;
    }

    /**
     * Atualiza o nome da base operacional.
     *
     * @param nome novo nome da base
     */
    public void setNome(String nome) {
        this.nome = nome;
    }


    /**
     * Atualiza o status operacional da base.
     *
     * @param statusOperacional novo status da base
     */
    public void setStatusOperacional(String statusOperacional) {
        this.statusOperacional = statusOperacional;
    }
}
