public class Rastreadores {
    private Long id;
    private String nome;
    private String status;
    private Integer capacidadeOperacional;
    private Double latitude;
    private Double longitude;

    public Rastreadores(String nome, String status, Integer capacidadeOperacional, 
                        Double latitude, Double longitude) {
        this.nome = nome;
        this.status = status;
        this.capacidadeOperacional = capacidadeOperacional;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getStatus() {
        return status;
    }

    public Integer getCapacidadeOperacional() {
        return capacidadeOperacional;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCapacidadeOperacional(Integer capacidadeOperacional) {
        this.capacidadeOperacional = capacidadeOperacional;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }


}