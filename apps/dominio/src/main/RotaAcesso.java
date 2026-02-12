package main;

import java.time.LocalDateTime;

public class RotaAcesso {
    private Long id;
    private Double distanciaKm;
    private int tempoEstimadoMinutos;
    private String tipoAcesso;
    private String dificuldadeTerreno;
    private String statusRota;
    private LocalDateTime dataUltimaAtualizacao;

    public RotaAcesso(Double distanciaKm, int tempoEstimadoMinutos, String tipoAcesso, String dificuldadeTerreno,
                      String statusRota, LocalDateTime dataUltimaAtualizacao)
    {
        this.distanciaKm = distanciaKm;
        this.tempoEstimadoMinutos = tempoEstimadoMinutos;
        this.tipoAcesso = tipoAcesso;
        this.dificuldadeTerreno = dificuldadeTerreno;
        this.statusRota = statusRota;
        this.dataUltimaAtualizacao = dataUltimaAtualizacao;
    }

    public Long getId()
    {
        return id;
    }

    public Double getDistanciaKm()
    {
        return distanciaKm;
    }

    public int getTempoEstimadoMinutos()
    {
        return tempoEstimadoMinutos;
    }
    public String getTipoAcesso()
    {
        return tipoAcesso;
    }
    public String getDificuldadeTerreno()
    {
        return dificuldadeTerreno;
    }
    public String getStatusRota()
    {
        return statusRota;
    }
    public LocalDateTime getDataUltimaAtualizacao()
    {
        return dataUltimaAtualizacao;
    }


   public void setDistanciaKm(Double distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    public void setTempoEstimadoMinutos(int tempoEstimadoMinutos) {
        this.tempoEstimadoMinutos = tempoEstimadoMinutos;
    }

    public void setTipoAcesso(String tipoAcesso) {
        this.tipoAcesso = tipoAcesso;
    }

    public void setDificuldadeTerreno(String dificuldadeTerreno) {
        this.dificuldadeTerreno = dificuldadeTerreno;
    }

    public void setStatusRota(String statusRota) {
        this.statusRota = statusRota;
    }

    public void setDataUltimaAtualizacao(LocalDateTime dataUltimaAtualizacao) {
        this.dataUltimaAtualizacao = dataUltimaAtualizacao;
    }

    public boolean verificarAcessibilidade() {
        return "Transitável".equals(this.statusRota);
    }

}

