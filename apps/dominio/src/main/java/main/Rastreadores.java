package main;

import java.util.HashMap;
import java.util.Map;

/**
 * Classe que representa um Rastreador utilizado no monitoramento operacional.
 *
 * Um rastreador possui nome, id, status, coordenadas geográficas
 * e os recursos disponíveis para alocação.
 *
 * @author G02
 * @version 1.0
 */
public class Rastreadores {

    private Long id;
    private String nome;
    private String status;
    private Double latitude;
    private Double longitude;
    private Map<String, Integer> recursosDisponiveis;

    /**
     * Construtor da classe Rastreadores.
     *
     * @param id identificador único do rastreador
     * @param nome nome identificador do rastreador
     * @param status status atual do rastreador
     * @param latitude coordenada geográfica de latitude
     * @param longitude coordenada geográfica de longitude
     */
    public Rastreadores(Long id, String nome, String status,
                        Double latitude, Double longitude) {
        this.id = id;
        this.nome = nome;
        this.status = status;
        this.latitude = latitude;
        this.longitude = longitude;
        this.recursosDisponiveis = new HashMap<>();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getStatus() { return status; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public Map<String, Integer> getRecursosDisponiveis() { return recursosDisponiveis; }

    public void setNome(String nome) { this.nome = nome; }
    public void setStatus(String status) { this.status = status; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    /**
     * Adiciona ou atualiza a quantidade disponível de um tipo de recurso.
     *
     * @param tipoRecurso tipo do recurso
     * @param quantidade quantidade disponível
     */
    public void adicionarRecurso(String tipoRecurso, int quantidade) {
        recursosDisponiveis.put(tipoRecurso, quantidade);
    }

    /**
     * Retorna a quantidade disponível de um tipo de recurso.
     *
     * @param tipoRecurso tipo do recurso
     * @return quantidade disponível, ou 0 se não houver
     */
    public int getDisponibilidade(String tipoRecurso) {
        return recursosDisponiveis.getOrDefault(tipoRecurso, 0);
    }

    /**
     * Verifica se o rastreador possui algum recurso disponível.
     *
     * @return true se houver pelo menos um recurso com quantidade > 0
     */
    public boolean verificarCapacidade() {
        return recursosDisponiveis.values().stream().anyMatch(q -> q > 0);
    }
}
