package main;

public class RecursoAereo extends Recurso {
    private int autonomiaVoo;
    private Double capacidadeCarga;
    private String tipoAeronave;
    private int quantidade;

    public RecursoAereo(String tipo, String status, Boolean disponibilidade, String necessidade,
                        int autonomiaVoo, Double capacidadeCarga, String tipoAeronave, int quantidade) {
        super(tipo, status, disponibilidade, necessidade);
        this.autonomiaVoo = autonomiaVoo;
        this.capacidadeCarga = capacidadeCarga;
        this.tipoAeronave = tipoAeronave;
        this.quantidade = quantidade;
    }

    public int getAutonomiaVoo() {
        return autonomiaVoo;
    }

    public Double getCapacidadeCarga() {
        return capacidadeCarga;
    }

    public String getTipoAeronave() {
        return tipoAeronave;
    }

    public int getQuantidade()
    {
        return quantidade;
    }

    public void setAutonomiaVoo(int autonomiaVoo) {
        this.autonomiaVoo = autonomiaVoo;
    }

    public void setCapacidadeCarga(Double capacidadeCarga) {
        this.capacidadeCarga = capacidadeCarga;
    }

    public void setTipoAeronave(String tipoAeronave) {
        this.tipoAeronave = tipoAeronave;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

}
