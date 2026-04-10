package dominio;

/**
 * Classe que representa um Equipamento utilizado na base operacional.
 *
 * Equipamento é uma especialização da classe Recurso,
 * herdando suas características gerais (tipo, status,
 * disponibilidade e necessidade) e adicionando
 * nome e quantidade disponível.
 *
 * Essa classe é responsável por armazenar informações
 * específicas de equipamentos e verificar sua disponibilidade
 * quantitativa.
 *
 * @author G02
 * @version 1.0
 */
public class Equipamento extends Recurso {

    private String nome;
    private int quantidade;

    /**
     * Construtor da classe Equipamento.
     *
     * Inicializa os atributos herdados da classe Recurso
     * e os atributos específicos do equipamento.
     *
     * @param tipo tipo do recurso
     * @param status status atual do recurso
     * @param disponibilidade indica se o recurso está disponível
     * @param necessidade tipo de necessidade do recurso
     * @param nome nome do equipamento
     * @param quantidade quantidade disponível do equipamento
     */
    public Equipamento(String tipo, String status, Boolean disponibilidade, String necessidade,
                       String nome, int quantidade) {
        super(tipo, status, disponibilidade, necessidade);
        this.nome = nome;
        this.quantidade = quantidade;
    }

    /**
     * Retorna o nome do equipamento.
     *
     * @return nome do equipamento
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna a quantidade disponível do equipamento.
     *
     * @return quantidade disponível
     */
    public int getQuantidade() {
        return quantidade;
    }

    /**
     * Atualiza o nome do equipamento.
     *
     * @param nome novo nome do equipamento
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Atualiza a quantidade disponível do equipamento.
     *
     * @param quantidade nova quantidade disponível
     */
    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    /**
     * Verifica se há quantidade disponível do equipamento.
     *
     * O método retorna verdadeiro caso a quantidade seja
     * maior que zero.
     *
     * @return true se houver pelo menos uma unidade disponível,
     *         false caso contrário
     */
    public boolean verificarQuantidade() {
        return this.quantidade > 0;
    }
}