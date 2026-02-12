public class Equipe {
    private Long id;
    private String tipo;
    private Integer quantidadeBrigadistas;
    private String disponibilidade;

    public Equipe(String tipo, Integer quantidadeBrigadistas, String disponibilidade) {
        this.tipo = tipo;
        this.quantidadeBrigadistas = quantidadeBrigadistas;
        this.disponibilidade = disponibilidade;
    }

    public Long getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public Integer getQuantidadeBrigadistas() {
        return quantidadeBrigadistas;
    }

    public String getDisponibilidade() {
        return disponibilidade;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setQuantidadeBrigadistas(Integer quantidadeBrigadistas) {
        this.quantidadeBrigadistas = quantidadeBrigadistas;
    }

    public void setDisponibilidade(String disponibilidade) {
        this.disponibilidade = disponibilidade;
    }


    
}