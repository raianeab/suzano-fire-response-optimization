package main;

public class Equipamento extends Recurso {
    private String nome;
    private int quantidade;

    public Equipamento(String tipo, String status, Boolean disponibilidade, String necessidade,
                       String nome, int quantidade) {
        super(tipo, status, disponibilidade, necessidade);
        this.nome = nome;
        this.quantidade = quantidade;
    }

    public String getNome() {
        return nome;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public boolean verificarQuantidade() {
        return this.quantidade > 0;
    }

}
