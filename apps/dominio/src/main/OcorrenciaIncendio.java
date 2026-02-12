package main;

import java.time.LocalDateTime;

public class OcorrenciaIncendio {

    private Long id;
    private String severidade;
    private String tipoIncendio;
    private String status;
    private LocalDateTime dataHoraDeteccao;
    private Double latitude;
    private Double longitude;
    private UnidadeProdutiva unidadeProdutiva;

    public OcorrenciaIncendio(String severidade, String tipoIncendio, String status, LocalDateTime dataHoraDeteccao, Double latitude, Double longitude, UnidadeProdutiva unidadeProdutiva) {
        this.severidade = severidade;
        this.tipoIncendio = tipoIncendio;
        this.status = status;
        this.dataHoraDeteccao = dataHoraDeteccao;
        this.latitude = latitude;
        this.longitude = longitude;
        this.unidadeProdutiva = unidadeProdutiva;
    }

    public Long getId() {
        return id;
    }

    public String getSeveridade() {
        return severidade;
    }

    public String getTipoIncendio() {
        return tipoIncendio;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getDataHoraDeteccao() {
        return dataHoraDeteccao;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public UnidadeProdutiva getUnidadeProdutiva() {
        return unidadeProdutiva;
    }

    public void setSeveridade(String severidade) {
        this.severidade = severidade;
    }

    public void setTipoIncendio(String tipoIncendio) {
        this.tipoIncendio = tipoIncendio;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDataHoraDeteccao(LocalDateTime dataHoraDeteccao) {
        this.dataHoraDeteccao = dataHoraDeteccao;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public boolean registrarOcorrencia() {
        return true;
    }

    public int calcularTempoResposta() {
        return 30;
    }

    public String verificarMelhorRecurso() {
        return "RecursoTerrestre";
    }

    public String verificarMelhorRota() {
        return "RotaPrincipal";
    }
}
