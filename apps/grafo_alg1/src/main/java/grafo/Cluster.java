package grafo;

import dominio.Rastreadores;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa um cluster de rastreadores geograficamente próximos,
 * formado pelo algoritmo DBSCAN.
 *
 * O cluster age como uma unidade de oferta no grafo bipartido —
 * equivalente ao rastreador do modelo anterior, mas agora representando
 * um agrupamento dinâmico de recursos próximos.
 *
 * O custo logístico de um cluster para uma UP é calculado pela
 * distância do seu centroide geográfico até a UP. Internamente,
 * qualquer rastreador disponível do tipo solicitado pode ser alocado.
 */
public class Cluster {

    private final long id;
    private final List<Rastreadores> rastreadores;
    private double centroideLatitude;
    private double centroideLongitude;

    /**
     * Constrói um cluster com um identificador único.
     *
     * @param id identificador único do cluster
     */
    public Cluster(long id) {
        this.id = id;
        this.rastreadores = new ArrayList<>();
    }

    /**
     * Adiciona um rastreador ao cluster e recalcula o centroide.
     *
     * @param rastreador rastreador a ser adicionado
     */
    public void adicionarRastreador(Rastreadores rastreador) {
        rastreadores.add(rastreador);
        recalcularCentroide();
    }

    /**
     * Recalcula o centroide geográfico do cluster como média
     * das coordenadas de todos os rastreadores.
     */
    private void recalcularCentroide() {
        double somaLat = 0;
        double somaLon = 0;
        for (Rastreadores r : rastreadores) {
            somaLat += r.getLatitude();
            somaLon += r.getLongitude();
        }
        this.centroideLatitude = somaLat / rastreadores.size();
        this.centroideLongitude = somaLon / rastreadores.size();
    }

    /**
     * Retorna a quantidade de rastreadores disponíveis do tipo solicitado.
     * Usado pelo ConstrutorGrafo para definir a capacidade da aresta.
     *
     * @param tipoRecurso tipo de recurso solicitado
     * @return quantidade disponível do tipo no cluster
     */
    public int getDisponibilidade(String tipoRecurso) {
        int count = 0;
        for (Rastreadores r : rastreadores)
            if (r.atendeRecurso(tipoRecurso))
                count++;
        return count;
    }

    /**
     * Aloca o primeiro rastreador disponível do tipo solicitado.
     * Marca o rastreador como indisponível e o retorna para registro
     * no resultado da alocação.
     *
     * @param tipoRecurso tipo de recurso a alocar
     * @return rastreador alocado, ou null se nenhum disponível
     */
    public Rastreadores alocarRastreador(String tipoRecurso) {
        for (Rastreadores r : rastreadores) {
            if (r.atendeRecurso(tipoRecurso)) {
                r.alocar();
                return r;
            }
        }
        return null;
    }

    /**
     * Libera todos os rastreadores do cluster que estavam alocados
     * para uma ocorrência encerrada.
     *
     * @param rastreadorIds conjunto de IDs de rastreadores a liberar
     */
    public void liberarRastreadores(java.util.Set<Long> rastreadorIds) {
        for (Rastreadores r : rastreadores)
            if (rastreadorIds.contains(r.getId()))
                r.liberar();
    }

    /** @return identificador único do cluster */
    public long getId() { return id; }

    /** @return latitude do centroide geográfico do cluster */
    public double getCentroideLatitude() { return centroideLatitude; }

    /** @return longitude do centroide geográfico do cluster */
    public double getCentroideLongitude() { return centroideLongitude; }

    /** @return lista de rastreadores pertencentes ao cluster */
    public List<Rastreadores> getRastreadores() { return rastreadores; }
}
