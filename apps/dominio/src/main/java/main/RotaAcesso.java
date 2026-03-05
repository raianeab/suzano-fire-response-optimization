package main;

import java.time.LocalDateTime;

/**
 * Classe que representa uma Rota de Acesso utilizada em operações.
 *
 * Uma rota de acesso contém informações sobre distância,
 * tempo estimado de deslocamento, tipo de acesso,
 * dificuldade do terreno, status atual da rota
 * e data da última atualização das informações.
 *
 * Essa classe é utilizada para apoiar o planejamento logístico
 * e a tomada de decisão em operações que envolvem deslocamento
 * de equipes e recursos.
 *
 * @author G02
 * @version 1.0
 */
public class RotaAcesso {

    private Long id;
    private Long rastreadorId;
    private Long upId;
    private Double distanciaKm;
    private int tempoEstimadoMinutos;
    private String tipoAcesso;
    private String dificuldadeTerreno;
    private String statusRota;
    private LocalDateTime dataUltimaAtualizacao;

    /**
     * Construtor da classe RotaAcesso.
     *
     * Inicializa a rota com suas características operacionais
     * e informações de atualização.
     *
     * @param distanciaKm distância da rota em quilômetros
     * @param tempoEstimadoMinutos tempo estimado de deslocamento em minutos
     * @param tipoAcesso tipo de acesso (ex: terrestre, aéreo)
     * @param dificuldadeTerreno nível de dificuldade do terreno
     * @param statusRota status atual da rota (ex: Transitável, Bloqueada)
     * @param dataUltimaAtualizacao data e hora da última atualização
     */
    public RotaAcesso(Double distanciaKm, int tempoEstimadoMinutos,
                      String tipoAcesso, String dificuldadeTerreno,
                      String statusRota, LocalDateTime dataUltimaAtualizacao) {
        this.distanciaKm = distanciaKm;
        this.tempoEstimadoMinutos = tempoEstimadoMinutos;
        this.tipoAcesso = tipoAcesso;
        this.dificuldadeTerreno = dificuldadeTerreno;
        this.statusRota = statusRota;
        this.dataUltimaAtualizacao = dataUltimaAtualizacao;
    }

    /**
     * Retorna o identificador único da rota.
     *
     * @return id da rota
     */
    public Long getId() {
        return id;
    }

    /**
     * Retorna o identificador do rastreador associado à rota.
     *
     * @return id do rastreador
     */
    public Long getRastreadorId() {
        return rastreadorId;
    }

    /**
     * Retorna o identificador da unidade produtiva associada à rota.
     *
     * @return id da UP
     */
    public Long getUpId() {
        return upId;
    }

    /**
     * Retorna a distância da rota em quilômetros.
     *
     * @return distância em km
     */
    public Double getDistanciaKm() {
        return distanciaKm;
    }

    /**
     * Retorna o tempo estimado de deslocamento.
     *
     * @return tempo estimado em minutos
     */
    public int getTempoEstimadoMinutos() {
        return tempoEstimadoMinutos;
    }

    /**
     * Retorna o tipo de acesso da rota.
     *
     * @return tipo de acesso
     */
    public String getTipoAcesso() {
        return tipoAcesso;
    }

    /**
     * Retorna o nível de dificuldade do terreno.
     *
     * @return dificuldade do terreno
     */
    public String getDificuldadeTerreno() {
        return dificuldadeTerreno;
    }

    /**
     * Retorna o status atual da rota.
     *
     * @return status da rota
     */
    public String getStatusRota() {
        return statusRota;
    }

    /**
     * Retorna a data e hora da última atualização da rota.
     *
     * @return data da última atualização
     */
    public LocalDateTime getDataUltimaAtualizacao() {
        return dataUltimaAtualizacao;
    }

    /**
     * Atualiza o identificador do rastreador associado à rota.
     *
     * @param rastreadorId id do rastreador
     */
    public void setRastreadorId(Long rastreadorId) {
        this.rastreadorId = rastreadorId;
    }

    /**
     * Atualiza o identificador da unidade produtiva associada à rota.
     *
     * @param upId id da UP
     */
    public void setUpId(Long upId) {
        this.upId = upId;
    }

    /**
     * Atualiza a distância da rota.
     *
     * @param distanciaKm nova distância em quilômetros
     */
    public void setDistanciaKm(Double distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    /**
     * Atualiza o tempo estimado de deslocamento.
     *
     * @param tempoEstimadoMinutos novo tempo estimado em minutos
     */
    public void setTempoEstimadoMinutos(int tempoEstimadoMinutos) {
        this.tempoEstimadoMinutos = tempoEstimadoMinutos;
    }

    /**
     * Atualiza o tipo de acesso da rota.
     *
     * @param tipoAcesso novo tipo de acesso
     */
    public void setTipoAcesso(String tipoAcesso) {
        this.tipoAcesso = tipoAcesso;
    }

    /**
     * Atualiza a dificuldade do terreno.
     *
     * @param dificuldadeTerreno nova dificuldade do terreno
     */
    public void setDificuldadeTerreno(String dificuldadeTerreno) {
        this.dificuldadeTerreno = dificuldadeTerreno;
    }

    /**
     * Atualiza o status da rota.
     *
     * @param statusRota novo status da rota
     */
    public void setStatusRota(String statusRota) {
        this.statusRota = statusRota;
    }

    /**
     * Atualiza a data da última modificação da rota.
     *
     * @param dataUltimaAtualizacao nova data de atualização
     */
    public void setDataUltimaAtualizacao(LocalDateTime dataUltimaAtualizacao) {
        this.dataUltimaAtualizacao = dataUltimaAtualizacao;
    }

    /**
     * Verifica se a rota está acessível.
     *
     * A rota é considerada acessível quando seu status
     * for igual a "Transitável".
     *
     * @return true se a rota estiver transitável,
     *         false caso contrário
     */
    public boolean verificarAcessibilidade() {
        return "Transitável".equals(this.statusRota);
    }
}
