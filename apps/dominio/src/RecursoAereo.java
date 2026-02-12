public class RecursoAereo extends Recurso {
    private Integer autonomiaVoo;
    private Double capacidadeCarga;
    private String tipoAeronave;

    public RecursoAereo(String tipo, String status, Boolean disponibilidade, String necessidade,
                        Integer autonomiaVoo, Double capacidadeCarga, String tipoAeronave) {
        super(tipo, status, disponibilidade, necessidade);
        this.autonomiaVoo = autonomiaVoo;
        this.capacidadeCarga = capacidadeCarga;
        this.tipoAeronave = tipoAeronave;
    }

    public Integer getAutonomiaVoo() {
        return autonomiaVoo;
    }

    public Double getCapacidadeCarga() {
        return capacidadeCarga;
    }

    public String getTipoAeronave() {
        return tipoAeronave;
    }

    public void setAutonomiaVoo(Integer autonomiaVoo) {
        this.autonomiaVoo = autonomiaVoo;
    }

    public void setCapacidadeCarga(Double capacidadeCarga) {
        this.capacidadeCarga = capacidadeCarga;
    }

    public void setTipoAeronave(String tipoAeronave) {
        this.tipoAeronave = tipoAeronave;
    }

}