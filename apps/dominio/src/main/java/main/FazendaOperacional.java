package main;

/**
 * Classe que representa uma Fazenda Operacional.
 *
 * Uma fazenda operacional possui identificação,
 * nome e status atual de funcionamento.
 *
 * Essa classe é responsável por armazenar
 * as informações básicas da fazenda dentro do sistema.
 *
 * @author G02
 * @version 1.0
 */
public class FazendaOperacional {

    private Long id;
    private String nome;
    private String status;

    /**
     * Construtor da classe FazendaOperacional.
     *
     * Inicializa a fazenda com nome e status.
     *
     * @param nome nome da fazenda operacional
     * @param status status atual da fazenda
     */
    public FazendaOperacional(String nome, String status) {
        this.nome = nome;
        this.status = status;
    }

    /**
     * Retorna o identificador único da fazenda.
     *
     * @return id da fazenda operacional
     */
    public Long getId() {
        return id;
    }

    /**
     * Retorna o nome da fazenda operacional.
     *
     * @return nome da fazenda
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna o status atual da fazenda operacional.
     *
     * @return status da fazenda
     */
    public String getStatus() {
        return status;
    }

    /**
     * Atualiza o nome da fazenda operacional.
     *
     * @param nome novo nome da fazenda
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Atualiza o status da fazenda operacional.
     *
     * @param status novo status da fazenda
     */
    public void setStatus(String status) {
        this.status = status;
    }
}