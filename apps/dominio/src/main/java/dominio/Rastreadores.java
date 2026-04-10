package dominio;

/**
 * Classe que representa um Rastreador instalado em um veículo ou equipamento.
 *
 * No modelo atual, cada rastreador é uma unidade indivisível de um tipo
 * específico de recurso (Avião, Veículo 4x4, etc.). Um rastreador pode
 * estar disponível para alocação ou já estar alocado para uma ocorrência.
 *
 * @author G02
 * @version 2.0
 */
public class Rastreadores {

    private Long id;
    private String nome;
    private Double latitude;
    private Double longitude;
    private String tipoRecurso;
    private boolean disponivel;

    /**
     * Construtor da classe Rastreadores.
     *
     * @param id identificador único do rastreador
     * @param nome nome identificador do rastreador
     * @param latitude coordenada geográfica de latitude
     * @param longitude coordenada geográfica de longitude
     * @param tipoRecurso tipo de recurso que este rastreador representa
     */
    public Rastreadores(Long id, String nome, Double latitude,
                        Double longitude, String tipoRecurso) {
        this.id = id;
        this.nome = nome;
        this.latitude = latitude;
        this.longitude = longitude;
        this.tipoRecurso = tipoRecurso;
        this.disponivel = true;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getTipoRecurso() { return tipoRecurso; }
    public boolean isDisponivel() { return disponivel; }

    public void setNome(String nome) { this.nome = nome; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    /**
     * Marca o rastreador como alocado para uma ocorrência.
     * Impede que seja alocado para outra ocorrência simultaneamente.
     */
    public void alocar() {
        this.disponivel = false;
    }

    /**
     * Libera o rastreador ao encerrar a ocorrência.
     * Torna-o disponível para novas alocações.
     */
    public void liberar() {
        this.disponivel = true;
    }

    /**
     * Verifica se este rastreador é do tipo de recurso solicitado
     * e está disponível para alocação.
     *
     * @param tipo tipo de recurso solicitado
     * @return true se disponível e do tipo correto
     */
    public boolean atendeRecurso(String tipo) {
        return disponivel && tipoRecurso.equals(tipo);
    }
}
