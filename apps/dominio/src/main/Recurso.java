package main;

public abstract class Recurso {
    private Long id;
    private String tipo;
    private String status;
    private Boolean disponibilidade;
    private String necessidade;

    public Recurso(String tipo, String status, Boolean disponibilidade, String necessidade) {
        this.tipo = tipo;
        this.status = status;
        this.disponibilidade = disponibilidade;
        this.necessidade = necessidade;
    }

    public Long getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public String getStatus() {
        return status;
    }

    public Boolean getDisponibilidade() {
        return disponibilidade;
    }

    public String getNecessidade() {
        return necessidade;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDisponibilidade(Boolean disponibilidade) {
        this.disponibilidade = disponibilidade;
    }

    public void setNecessidade(String necessidade) {
        this.necessidade = necessidade;
    }

    public boolean verificarDisponibilidade() {
        return this.disponibilidade;
    }

}
