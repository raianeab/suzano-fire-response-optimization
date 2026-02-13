package main;

public class BaseOperacional{
    private Long id;
    private String nome;
    private String descricao;
    private String statusOperacional;

    public BaseOperacional(String nome, String descricao, String statusOperacional)
    {
        this.nome = nome;
        this.descricao = descricao;
        this.statusOperacional = statusOperacional;
    }

    public Long getId()
    {
        return id;
    }

    public String getNome()
    {
        return nome;
    }
    public String getDescricao()
    {
        return descricao;
    }
    public String getStatusOperacional()
    {
        return statusOperacional;
    }
    public void setNome(String nome)
    {
        this.nome = nome;
    }
    public void setDescricao(String descricao)
    {
        this.descricao = descricao;
    }public void setStatusOperacional(String statusOperacional)
    {
        this.statusOperacional = statusOperacional;
    }
}
