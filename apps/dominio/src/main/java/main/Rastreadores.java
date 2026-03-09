package main;

/**
 * Classe que representa um Rastreador utilizado no monitoramento operacional.
 *
 * Um rastreador possui nome, status, capacidade operacional
 * e coordenadas geográficas (latitude e longitude).
 *
 * Essa classe é responsável por armazenar informações do dispositivo
 * e controlar sua capacidade disponível para alocação de equipes
 * ou recursos.
 *
 * @author G02
 * @version 1.0
 */
public class Rastreadores {

    private Long id;
    private String nome;
    private String status;
    private int capacidadeOperacional;
    private Double latitude;
    private Double longitude;

    /**
     * Construtor da classe Rastreadores.
     *
     * Inicializa o rastreador com suas informações básicas
     * e localização geográfica.
     *
     * @param nome nome identificador do rastreador
     * @param status status atual do rastreador
     * @param capacidadeOperacional capacidade disponível para operações
     * @param latitude coordenada geográfica de latitude
     * @param longitude coordenada geográfica de longitude
     */
    public Rastreadores(Long id,String nome, String status, int capacidadeOperacional,
                        Double latitude, Double longitude) {
        this.id = id;
        this.nome = nome;
        this.status = status;
        this.capacidadeOperacional = capacidadeOperacional;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * Retorna o identificador único do rastreador.
     *
     * @return id do rastreador
     */
    public Long getId() {
        return id;
    }

    /**
     * Retorna o nome do rastreador.
     *
     * @return nome do rastreador
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna o status atual do rastreador.
     *
     * @return status do rastreador
     */
    public String getStatus() {
        return status;
    }

    /**
     * Retorna a capacidade operacional disponível.
     *
     * @return capacidade operacional atual
     */
    public int getCapacidadeOperacional() {
        return capacidadeOperacional;
    }

    /**
     * Retorna a latitude do rastreador.
     *
     * @return latitude
     */
    public Double getLatitude() {
        return latitude;
    }

    /**
     * Retorna a longitude do rastreador.
     *
     * @return longitude
     */
    public Double getLongitude() {
        return longitude;
    }

    /**
     * Atualiza o nome do rastreador.
     *
     * @param nome novo nome do rastreador
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Atualiza o status do rastreador.
     *
     * @param status novo status
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Atualiza a capacidade operacional do rastreador.
     *
     * @param capacidadeOperacional nova capacidade disponível
     */
    public void setCapacidadeOperacional(int capacidadeOperacional) {
        this.capacidadeOperacional = capacidadeOperacional;
    }

    /**
     * Atualiza a latitude do rastreador.
     *
     * @param latitude nova latitude
     */
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    /**
     * Atualiza a longitude do rastreador.
     *
     * @param longitude nova longitude
     */
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    /**
     * Verifica se o rastreador possui capacidade operacional disponível.
     *
     * A capacidade é considerada disponível quando o valor
     * for maior que zero.
     *
     * @return true se houver capacidade disponível,
     *         false caso contrário
     */
    public boolean verificarCapacidade() {
        return this.capacidadeOperacional > 0;
    }

    /**
     * Aloca uma equipe ao rastreador.
     *
     * Caso exista capacidade operacional disponível,
     * o valor da capacidade é decrementado em uma unidade.
     */
    public void alocarEquipe() {
        if (verificarCapacidade()) {
            this.capacidadeOperacional--;
        }
    }

    /**
     * Aloca recursos ao rastreador.
     *
     * Caso exista capacidade operacional disponível,
     * o valor da capacidade é decrementado em uma unidade.
     */
    public void alocarRecursos() {
        if (verificarCapacidade()) {
            this.capacidadeOperacional--;
        }
    }
}
