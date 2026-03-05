package main;

/**
 * Classe que representa um Núcleo Operacional.
 *
 * Um núcleo operacional é identificado por um código único,
 * possui um nome e um status que indica sua situação atual
 * dentro do sistema.
 *
 * Essa classe é responsável por armazenar as informações
 * estruturais básicas de um núcleo operacional.
 *
 * @author G02
 * @version 1.0
 */
public class NucleoOperacional {

    private Long id;
    private String codigo;
    private String nome;
    private String status;
    private BaseOperacional base;

    /**
     * Construtor da classe NucleoOperacional.
     *
     * Inicializa o núcleo com código, nome e status.
     *
     * @param codigo código identificador do núcleo
     * @param nome nome do núcleo operacional
     * @param status status atual do núcleo
     */
    public NucleoOperacional(String codigo, String nome, String status, BaseOperacional base) {
        this.codigo = codigo;
        this.nome = nome;
        this.status = status;
        this.base = base;
    }

    /**
     * Retorna o identificador único do núcleo.
     *
     * @return id do núcleo operacional
     */
    public Long getId() {
        return id;
    }

    /**
     * Retorna o código identificador do núcleo.
     *
     * @return código do núcleo
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Retorna o nome do núcleo operacional.
     *
     * @return nome do núcleo
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna o status atual do núcleo operacional.
     *
     * @return status do núcleo
     */
    public String getStatus() {
        return status;
    }

    public BaseOperacional getBase()
    {
        return base;
    }

    /**
     * Atualiza o código identificador do núcleo.
     *
     * @param codigo novo código do núcleo
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * Atualiza o nome do núcleo operacional.
     *
     * @param nome novo nome do núcleo
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Atualiza o status do núcleo operacional.
     *
     * @param status novo status do núcleo
     */
    public void setStatus(String status) {
        this.status = status;
    }

    public void setBase(BaseOperacional base)
    {
        this.base = base;
    }
}
