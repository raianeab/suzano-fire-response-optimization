package dominio;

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
    private String status;
    private BaseOperacional base;

    /**
     * Construtor da classe NucleoOperacional.
     *
     * Inicializa o núcleo com código, nome e status.
     *
     * @param codigo código identificador do núcleo
     * @param status status atual do núcleo
     */
    public NucleoOperacional(String codigo,  String status, BaseOperacional base) {
        this.codigo = codigo;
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
     * Retorna o status atual do núcleo operacional.
     *
     * @return status do núcleo
     */
    public String getStatus() {
        return status;
    }

    /**
     * Retorna a base operacional à qual este núcleo pertence.
     *
     * @return base operacional associada
     */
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
     * Atualiza o status do núcleo operacional.
     *
     * @param status novo status do núcleo
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Define a base operacional à qual este núcleo pertence.
     *
     * @param base nova base operacional
     */
    public void setBase(BaseOperacional base)
    {
        this.base = base;
    }
}
