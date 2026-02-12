package main;

public class VeiculoTerrestre extends Recurso {
    private String tipoVeiculo;
    private Double capacidadeAgua;
    private String tracao;
    private int quantidade;

    public VeiculoTerrestre(String tipo, String status, Boolean disponibilidade, String necessidade,
                            String tipoVeiculo, Double capacidadeAgua, String tracao, int quantidade) {
        super(tipo, status, disponibilidade, necessidade);
        this.tipoVeiculo = tipoVeiculo;
        this.capacidadeAgua = capacidadeAgua;
        this.tracao = tracao;
        this.quantidade = quantidade;
    }

    public String getTipoVeiculo() {
        return tipoVeiculo;
    }

    public Double getCapacidadeAgua() {
        return capacidadeAgua;
    }

    public String getTracao() {
        return tracao;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setTipoVeiculo(String tipoVeiculo) {
        this.tipoVeiculo = tipoVeiculo;
    }

    public void setCapacidadeAgua(Double capacidadeAgua) {
        this.capacidadeAgua = capacidadeAgua;
    }

    public void setTracao(String tracao) {
        this.tracao = tracao;
    }

    public void getQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

}
