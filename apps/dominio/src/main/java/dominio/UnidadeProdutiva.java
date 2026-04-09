package dominio;

/**
 * Classe que representa uma Unidade Produtiva.
 *
 * Uma unidade produtiva possui um código identificador,
 * uma área territorial associada, coordenadas geográficas
 * e a fazenda operacional à qual pertence.
 *
 * Essa entidade pode ser utilizada para representar áreas
 * operacionais, propriedades rurais ou regiões produtivas
 * que necessitam de monitoramento ou planejamento logístico.
 *
 * @author G02
 * @version 1.0
 */
public class UnidadeProdutiva {

    private Long id;
    private String codigo;
    private Double area;
    private Double latitude;
    private Double longitude;
    private FazendaOperacional fazenda;

    /**
     * Construtor da classe UnidadeProdutiva.
     *
     * Inicializa a unidade produtiva com seu código,
     * área, coordenadas geográficas e fazenda operacional associada.
     *
     * @param codigo código identificador da unidade
     * @param area área total da unidade em hectares
     * @param latitude coordenada geográfica de latitude
     * @param longitude coordenada geográfica de longitude
     * @param fazenda fazenda operacional à qual pertence
     */
    public UnidadeProdutiva(Long id,String codigo, Double area, Double latitude,
                            Double longitude, FazendaOperacional fazenda) {
        this.id = id;
        this.codigo = codigo;
        this.area = area;
        this.latitude = latitude;
        this.longitude = longitude;
        this.fazenda = fazenda;
    }

    /**
     * Retorna o identificador único da unidade produtiva.
     *
     * @return id da unidade
     */
    public Long getId() {
        return id;
    }

    /**
     * Retorna o código identificador da unidade produtiva.
     *
     * @return código da unidade
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Retorna a área da unidade produtiva.
     *
     * @return área da unidade em hectares
     */
    public Double getArea() {
        return area;
    }

    /**
     * Retorna a latitude da unidade produtiva.
     *
     * @return latitude da unidade
     */
    public Double getLatitude() {
        return latitude;
    }

    /**
     * Retorna a longitude da unidade produtiva.
     *
     * @return longitude da unidade
     */
    public Double getLongitude() {
        return longitude;
    }

    /**
     * Retorna a fazenda operacional associada à unidade produtiva.
     *
     * @return fazenda operacional
     */
    public FazendaOperacional getFazenda() {
        return fazenda;
    }

    /**
     * Atualiza o código identificador da unidade produtiva.
     *
     * @param codigo novo código
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * Atualiza a área da unidade produtiva.
     *
     * @param area nova área da unidade
     */
    public void setArea(Double area) {
        this.area = area;
    }

    /**
     * Atualiza a latitude da unidade produtiva.
     *
     * @param latitude nova latitude
     */
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    /**
     * Atualiza a longitude da unidade produtiva.
     *
     * @param longitude nova longitude
     */
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    /**
     * Atualiza a fazenda operacional associada.
     *
     * @param fazenda nova fazenda operacional
     */
    public void setFazenda(FazendaOperacional fazenda) {
        this.fazenda = fazenda;
    }

    /**
     * Calcula a distância estimada até a base operacional mais próxima.
     *
     * Atualmente retorna um valor fixo para fins de simulação.
     * Em uma implementação futura, esse cálculo poderá considerar
     * coordenadas geográficas e algoritmos de distância.
     *
     * @return distância estimada até a base mais próxima em quilômetros
     */
    public Double calcularDistanciaBaseProxima() {
        return 15.5;
    }
}
