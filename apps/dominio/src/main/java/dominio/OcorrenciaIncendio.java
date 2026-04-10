package dominio;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Classe que representa uma ocorrência de incêndio registrada no sistema.
 *
 * Uma ocorrência possui informações como severidade,
 * tipo do incêndio, status atual, data e hora de detecção,
 * coordenadas geográficas (latitude e longitude),
 * a unidade produtiva associada e os recursos necessários
 * para o combate ao incêndio.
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
    private Map<String, Integer> recursosNecessarios;

    // Mapeamento de grupos para subtipos de recurso
    private static final Map<String, List<String>> GRUPOS_RECURSO = new HashMap<>();
    static {
        GRUPOS_RECURSO.put("aereo", Arrays.asList(
                "Aviao", "Helicoptero"
        ));
        GRUPOS_RECURSO.put("terrestre", Arrays.asList(
                "Veiculo4x4", "Veiculo4x2", "VeiculoPipaFixo", "VeiculoPipaSpot",
                "VeiculoMultiUso", "BrigadistaFixo", "BrigadistaSpot"
        ));
    }

    /**
     * Construtor da classe OcorrenciaIncendio.
     *
     * @param id identificador único da ocorrência
     * @param severidade nível de severidade do incêndio
     * @param tipoIncendio tipo do incêndio identificado
     * @param status status atual da ocorrência
     * @param dataHoraDeteccao data e hora em que o incêndio foi detectado
     * @param latitude coordenada geográfica de latitude
     * @param longitude coordenada geográfica de longitude
     * @param unidadeProdutiva unidade produtiva associada à ocorrência
     */
    public OcorrenciaIncendio(Long id, String severidade, String tipoIncendio, String status,
                              LocalDateTime dataHoraDeteccao, Double latitude,
                              Double longitude, UnidadeProdutiva unidadeProdutiva) {
        this.id = id;
        this.severidade = severidade;
        this.tipoIncendio = tipoIncendio;
        this.status = status;
        this.dataHoraDeteccao = dataHoraDeteccao;
        this.latitude = latitude;
        this.longitude = longitude;
        this.unidadeProdutiva = unidadeProdutiva;
        this.recursosNecessarios = new HashMap<>();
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
     * Retorna o mapa de recursos necessários para o combate ao incêndio.
     *
     * @return mapa com tipo de recurso e quantidade necessária
     */
    public Map<String, Integer> getRecursosNecessarios() {
        return recursosNecessarios;
    }

    /**
     * Retorna a quantidade necessária de um tipo específico de recurso.
     *
     * @param tipoRecurso tipo do recurso
     * @return quantidade necessária, ou 0 se não houver demanda
     */
    public int getDemanda(String tipoRecurso) {
        return recursosNecessarios.getOrDefault(tipoRecurso, 0);
    }

    /**
     * Adiciona ou atualiza a quantidade necessária de um tipo de recurso.
     *
     * @param tipoRecurso tipo do recurso
     * @param quantidade quantidade necessária
     */
    public void adicionarRecurso(String tipoRecurso, int quantidade) {
        recursosNecessarios.put(tipoRecurso, quantidade);
    }

    /**
     * Adiciona recursos necessários para todos os subtipos de um grupo.
     * Usado quando o operador escolhe "aereo" ou "terrestre" na interface.
     *
     * @param grupo grupo de recurso ("aereo" ou "terrestre")
     * @param quantidade quantidade necessária para cada subtipo do grupo
     */
    public void adicionarRecursosPorGrupo(String grupo, int quantidade) {
        List<String> subtipos = GRUPOS_RECURSO.getOrDefault(grupo.toLowerCase(), Collections.emptyList());
        for (String subtipo : subtipos)
            recursosNecessarios.put(subtipo, quantidade);
    }

    /**
     * Retorna os subtipos de recurso de um grupo.
     *
     * @param grupo grupo de recurso ("aereo" ou "terrestre")
     * @return lista de subtipos do grupo
     */
    public List<String> getSubtiposPorGrupo(String grupo) {
        return GRUPOS_RECURSO.getOrDefault(grupo.toLowerCase(), Collections.emptyList());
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
     * @return true se o registro for realizado com sucesso
     */
    public boolean registrarOcorrencia() {
        return true;
    }

    /**
     * Calcula o tempo estimado de resposta para a ocorrência.
     *
     * @return tempo estimado de resposta em minutos
     */
    public int calcularTempoResposta() {
        return 30;
    }
}
