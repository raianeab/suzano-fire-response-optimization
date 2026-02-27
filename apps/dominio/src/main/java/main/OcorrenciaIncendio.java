package main;

import java.time.LocalDateTime;

/**
 * Classe que representa uma ocorrência de incêndio registrada no sistema.
 *
 * Uma ocorrência possui informações como severidade,
 * tipo do incêndio, status atual, data e hora de detecção,
 * coordenadas geográficas (latitude e longitude) e a
 * unidade produtiva associada.
 *
 * Essa classe é responsável por armazenar os dados da ocorrência
 * e fornecer métodos relacionados à análise inicial do evento,
 * como cálculo estimado de tempo de resposta e sugestão
 * de melhor recurso e rota.
 *
 * @author G02
 * @version 1.0
 */
public class OcorrenciaIncendio {

    private Long id;
    private String severidade;
    private String tipoIncendio;
    private String status;
    private LocalDateTime dataHoraDeteccao;
    private Double latitude;
    private Double longitude;
    private UnidadeProdutiva unidadeProdutiva;

    /**
     * Construtor da classe OcorrenciaIncendio.
     *
     * Inicializa a ocorrência com suas principais
     * características e localização.
     *
     * @param severidade nível de severidade do incêndio
     * @param tipoIncendio tipo do incêndio identificado
     * @param status status atual da ocorrência
     * @param dataHoraDeteccao data e hora em que o incêndio foi detectado
     * @param latitude coordenada geográfica de latitude
     * @param longitude coordenada geográfica de longitude
     * @param unidadeProdutiva unidade produtiva associada à ocorrência
     */
    public OcorrenciaIncendio(String severidade, String tipoIncendio, String status,
                              LocalDateTime dataHoraDeteccao, Double latitude,
                              Double longitude, UnidadeProdutiva unidadeProdutiva) {
        this.severidade = severidade;
        this.tipoIncendio = tipoIncendio;
        this.status = status;
        this.dataHoraDeteccao = dataHoraDeteccao;
        this.latitude = latitude;
        this.longitude = longitude;
        this.unidadeProdutiva = unidadeProdutiva;
    }

    /**
     * Retorna o identificador único da ocorrência.
     *
     * @return id da ocorrência
     */
    public Long getId() {
        return id;
    }

    /**
     * Retorna o nível de severidade do incêndio.
     *
     * @return severidade da ocorrência
     */
    public String getSeveridade() {
        return severidade;
    }

    /**
     * Retorna o tipo do incêndio.
     *
     * @return tipo do incêndio
     */
    public String getTipoIncendio() {
        return tipoIncendio;
    }

    /**
     * Retorna o status atual da ocorrência.
     *
     * @return status da ocorrência
     */
    public String getStatus() {
        return status;
    }

    /**
     * Retorna a data e hora de detecção do incêndio.
     *
     * @return data e hora da detecção
     */
    public LocalDateTime getDataHoraDeteccao() {
        return dataHoraDeteccao;
    }

    /**
     * Retorna a latitude da ocorrência.
     *
     * @return latitude da ocorrência
     */
    public Double getLatitude() {
        return latitude;
    }

    /**
     * Retorna a longitude da ocorrência.
     *
     * @return longitude da ocorrência
     */
    public Double getLongitude() {
        return longitude;
    }

    /**
     * Retorna a unidade produtiva associada à ocorrência.
     *
     * @return unidade produtiva vinculada
     */
    public UnidadeProdutiva getUnidadeProdutiva() {
        return unidadeProdutiva;
    }

    /**
     * Atualiza o nível de severidade da ocorrência.
     *
     * @param severidade nova severidade
     */
    public void setSeveridade(String severidade) {
        this.severidade = severidade;
    }

    /**
     * Atualiza o tipo do incêndio.
     *
     * @param tipoIncendio novo tipo de incêndio
     */
    public void setTipoIncendio(String tipoIncendio) {
        this.tipoIncendio = tipoIncendio;
    }

    /**
     * Atualiza o status da ocorrência.
     *
     * @param status novo status
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Atualiza a data e hora de detecção.
     *
     * @param dataHoraDeteccao nova data e hora
     */
    public void setDataHoraDeteccao(LocalDateTime dataHoraDeteccao) {
        this.dataHoraDeteccao = dataHoraDeteccao;
    }

    /**
     * Atualiza a latitude da ocorrência.
     *
     * @param latitude nova latitude
     */
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    /**
     * Atualiza a longitude da ocorrência.
     *
     * @param longitude nova longitude
     */
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    /**
     * Registra a ocorrência no sistema.
     *
     * Atualmente, o método retorna verdadeiro
     * indicando sucesso no registro.
     *
     * @return true se o registro for realizado com sucesso
     */
    public boolean registrarOcorrencia() {
        return true;
    }

    /**
     * Calcula o tempo estimado de resposta para a ocorrência.
     *
     * Atualmente, retorna um valor fixo de 30 minutos.
     *
     * @return tempo estimado de resposta em minutos
     */
    public int calcularTempoResposta() {
        return 30;
    }

    /**
     * Determina o recurso mais adequado para atender a ocorrência.
     *
     * Atualmente, retorna um valor fixo representando
     * um recurso terrestre.
     *
     * @return identificação do recurso recomendado
     */
    public String verificarMelhorRecurso() {
        return "RecursoTerrestre";
    }

    /**
     * Determina a melhor rota para atendimento da ocorrência.
     *
     * Atualmente, retorna uma rota padrão.
     *
     * @return identificação da rota recomendada
     */
    public String verificarMelhorRota() {
        return "RotaPrincipal";
    }
}