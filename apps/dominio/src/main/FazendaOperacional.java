package main;

public class FazendaOperacional{
    private Long id;
    private String nome;
    private String status;

    public FazendaOperacional(String nome, String status)
    {
        this.nome = nome;
        this.status = status;
    }

    public Long getId()
    {
        return id;
    }

    public String getNome()
    {
        return nome;
    }

    public String getStatus()
    {
        return status;
    }

    public void setNome(String nome)
    {
        this.nome = nome;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }
}
