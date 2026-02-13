package main;

public class UnidadeProdutiva{
    private Long id;
    private String codigo;
    private Double area;

    public UnidadeProdutiva(String codigo, Double area)
    {
        this.codigo = codigo;
        this.area = area;
    }

    public Long getId()
    {
        return id;
    }

    public String getCodigo()
    {
        return codigo;
    }

    public Double getArea()
    {
        return area;
    }

    public void setCodigo(String codigo)
    {
        this.codigo = codigo;
    }

    public void setArea(Double area)
    {
        this.area = area;
    }

    public Double calcularDistanciaBaseProxima() {
        return 15.5;
    }
}
