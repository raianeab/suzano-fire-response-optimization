package main;

public class NucleoOperacional{
    private Long id;
    private String codigo;
    private String nome;
    private String status;

    public NucleoOperacional(String codigo, String nome, String status)
    {
        this.codigo = codigo;
        this.nome = nome;
        this.status = status;
    }

    public Long getId()
    {
        return id;
    }

    public String getCodigo()
    {
        return codigo;
    }

    public String getNome()
    {
        return nome;
    }

    public String getStatus()
    {
        return status;
    }

    public void setCodigo(String codigo)
    {
        this.codigo = codigo;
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
