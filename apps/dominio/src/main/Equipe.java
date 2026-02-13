package main;

public class Equipe {
    private Long id;
    private String tipo;
    private int quantidadeBrigadistas;
    private String disponibilidade;

    public Equipe(String tipo, int quantidadeBrigadistas, String disponibilidade) {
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

    public int getQuantidadeBrigadistas() {
        return quantidadeBrigadistas;
    }

    public String getDisponibilidade() {
        return disponibilidade;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setQuantidadeBrigadistas(int quantidadeBrigadistas) {
        this.quantidadeBrigadistas = quantidadeBrigadistas;
    }

    public void setDisponibilidade(String disponibilidade) {
        this.disponibilidade = disponibilidade;
    }

    public boolean verificarDisponibilidade() {
        return "Disponível".equals(this.disponibilidade);
    }

    public void atenderOcorrencia() {
        if (verificarDisponibilidade()) {
            this.disponibilidade = "Em Operação";
        }
    }



}
