package dominio;

/**
 * Classe que representa um Veículo Terrestre utilizado em operações.
 *
 * VeiculoTerrestre é uma especialização da classe Recurso,
 * herdando seus atributos básicos (tipo, status,
 * disponibilidade e necessidade) e adicionando
 * características específicas de veículos terrestres.
 *
 * Esse recurso pode ser utilizado em operações de combate,
 * transporte de equipes, abastecimento de água
 * ou apoio logístico em áreas de difícil acesso.
 *
 * @author G02
 * @version 1.0
 */
public class VeiculoTerrestre extends Recurso {

    private String tipoVeiculo;
    private Double capacidadeAgua;
    private String tracao;
    private int quantidade;

    /**
     * Construtor da classe VeiculoTerrestre.
     *
     * Inicializa os atributos herdados da classe Recurso
     * e os atributos específicos do veículo terrestre.
     *
     * @param tipo tipo do recurso
     * @param status status atual do recurso
     * @param disponibilidade indica se o recurso está disponível
     * @param necessidade nível ou descrição da necessidade do recurso
     * @param tipoVeiculo categoria do veículo (ex: caminhão-pipa, viatura)
     * @param capacidadeAgua capacidade máxima de armazenamento de água
     * @param tracao tipo de tração do veículo (ex: 4x2, 4x4)
     * @param quantidade quantidade disponível desse veículo
     */
    public VeiculoTerrestre(String tipo, String status, Boolean disponibilidade,
                            String necessidade, String tipoVeiculo,
                            Double capacidadeAgua, String tracao, int quantidade) {
        super(tipo, status, disponibilidade, necessidade);
        this.tipoVeiculo = tipoVeiculo;
        this.capacidadeAgua = capacidadeAgua;
        this.tracao = tracao;
        this.quantidade = quantidade;
    }

    /**
     * Retorna o tipo ou categoria do veículo.
     *
     * @return tipo do veículo
     */
    public String getTipoVeiculo() {
        return tipoVeiculo;
    }

    /**
     * Retorna a capacidade de armazenamento de água do veículo.
     *
     * @return capacidade de água
     */
    public Double getCapacidadeAgua() {
        return capacidadeAgua;
    }

    /**
     * Retorna o tipo de tração do veículo.
     *
     * @return tipo de tração
     */
    public String getTracao() {
        return tracao;
    }

    /**
     * Retorna a quantidade disponível do veículo terrestre.
     *
     * @return quantidade disponível
     */
    public int getQuantidade() {
        return quantidade;
    }

    /**
     * Atualiza o tipo ou categoria do veículo.
     *
     * @param tipoVeiculo novo tipo de veículo
     */
    public void setTipoVeiculo(String tipoVeiculo) {
        this.tipoVeiculo = tipoVeiculo;
    }

    /**
     * Atualiza a capacidade de armazenamento de água.
     *
     * @param capacidadeAgua nova capacidade de água
     */
    public void setCapacidadeAgua(Double capacidadeAgua) {
        this.capacidadeAgua = capacidadeAgua;
    }

    /**
     * Atualiza o tipo de tração do veículo.
     *
     * @param tracao novo tipo de tração
     */
    public void setTracao(String tracao) {
        this.tracao = tracao;
    }

    /**
     * Atualiza a quantidade disponível do veículo.
     *
     * @param quantidade nova quantidade disponível
     */
    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }
}