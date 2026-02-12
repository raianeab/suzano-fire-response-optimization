public class Equipamento extends Recurso {
    private String nome;
    private Integer quantidade;

    public Equipamento(String tipo, String status, Boolean disponibilidade, String necessidade,
                       String nome, Integer quantidade) {
        super(tipo, status, disponibilidade, necessidade);
        this.nome = nome;
        this.quantidade = quantidade;
    }

    public String getNome() {
        return nome;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

}