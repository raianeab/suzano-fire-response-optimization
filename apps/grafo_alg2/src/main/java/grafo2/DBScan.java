package grafo2;

import dominio.Rastreadores;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Implementação do algoritmo DBScan (Density-Based Spatial Clustering
 * of Applications with Noise) adaptado para agrupamento geográfico
 * de rastreadores.
 *
 * O DBScan agrupa rastreadores que estão dentro de um raio máximo
 * entre si, formando clusters de recursos geograficamente próximos.
 * Rastreadores que não pertencem a nenhum cluster (isolados) são
 * tratados como clusters individuais de tamanho 1.
 *
 * Parâmetros utilizados:
 * - raioKm: distância máxima em km entre dois rastreadores para
 *   serem considerados vizinhos (padrão: 5 km)
 * - minPts: número mínimo de rastreadores para formar um cluster
 *   (padrão: 2)
 *
 * O algoritmo é executado uma única vez ao iniciar o sistema,
 * com base nos rastreadores cadastrados no xlsx.
 */
public class DBScan {

    private final double raioKm;
    private final int minPts;

    /**
     * Constrói o DBSCAN com os parâmetros padrão:
     * raio de 5 km e mínimo de 2 rastreadores por cluster.
     */
    public DBScan() {
        this.raioKm = 5.0;
        this.minPts = 2;
    }

    /**
     * Constrói o DBSCAN com parâmetros personalizados.
     *
     * @param raioKm distância máxima em km entre vizinhos
     * @param minPts número mínimo de pontos para formar um cluster
     */
    public DBScan(double raioKm, int minPts) {
        this.raioKm = raioKm;
        this.minPts = minPts;
    }

    /**
     * Executa o DBSCAN sobre a lista de rastreadores e retorna
     * os clusters formados.
     *
     * Rastreadores isolados (ruído) são encapsulados em clusters
     * individuais de tamanho 1, garantindo que nenhum rastreador
     * seja descartado do processo de alocação.
     *
     * @param rastreadores lista de rastreadores a agrupar
     * @return lista de clusters formados
     */
    public List<Cluster> executar(List<Rastreadores> rastreadores) {
        List<Cluster> clusters = new ArrayList<>();
        Set<Long> visitados = new HashSet<>();
        Set<Long> ruido = new HashSet<>();
        long proximoId = 1;

        for (Rastreadores r : rastreadores) {
            if (visitados.contains(r.getId()))
                continue;

            visitados.add(r.getId());

            List<Rastreadores> vizinhos = buscarVizinhos(r, rastreadores);

            if (vizinhos.size() < minPts) {
                // Rastreador isolado — será tratado como cluster individual
                ruido.add(r.getId());
                continue;
            }

            // Forma um novo cluster
            Cluster cluster = new Cluster(proximoId++);
            cluster.adicionarRastreador(r);

            // Expande o cluster para todos os vizinhos alcançáveis
            List<Rastreadores> fila = new ArrayList<>(vizinhos);
            Set<Long> noCluster = new HashSet<>();
            noCluster.add(r.getId());

            for (int i = 0; i < fila.size(); i++) {
                Rastreadores vizinho = fila.get(i);

                if (ruido.contains(vizinho.getId())) {
                    // Rastreador que era ruído agora entra no cluster
                    ruido.remove(vizinho.getId());
                    if (!noCluster.contains(vizinho.getId())) {
                        cluster.adicionarRastreador(vizinho);
                        noCluster.add(vizinho.getId());
                    }
                    visitados.add(vizinho.getId());
                    continue;
                }

                if (!visitados.contains(vizinho.getId())) {
                    visitados.add(vizinho.getId());
                    List<Rastreadores> vizinhosDoVizinho = buscarVizinhos(vizinho, rastreadores);
                    if (vizinhosDoVizinho.size() >= minPts)
                        fila.addAll(vizinhosDoVizinho);
                }

                if (!noCluster.contains(vizinho.getId())) {
                    cluster.adicionarRastreador(vizinho);
                    noCluster.add(vizinho.getId());
                }
            }

            clusters.add(cluster);
        }

        // Rastreadores isolados viram clusters individuais
        for (Rastreadores r : rastreadores) {
            if (ruido.contains(r.getId())) {
                Cluster individual = new Cluster(proximoId++);
                individual.adicionarRastreador(r);
                clusters.add(individual);
            }
        }

        return clusters;
    }

    /**
     * Retorna todos os rastreadores dentro do raio definido
     * a partir do rastreador de referência.
     *
     * @param referencia rastreador de referência
     * @param todos lista completa de rastreadores
     * @return lista de vizinhos dentro do raio
     */
    private List<Rastreadores> buscarVizinhos(Rastreadores referencia,
                                              List<Rastreadores> todos) {
        List<Rastreadores> vizinhos = new ArrayList<>();
        for (Rastreadores candidato : todos) {
            if (candidato.getId().equals(referencia.getId()))
                continue;
            double dist = calcularHaversine(
                    referencia.getLatitude(), referencia.getLongitude(),
                    candidato.getLatitude(), candidato.getLongitude()
            );
            if (dist <= raioKm)
                vizinhos.add(candidato);
        }
        return vizinhos;
    }

    /**
     * Calcula a distância geográfica entre dois pontos
     * utilizando a fórmula de Haversine.
     *
     * @param lat1 latitude do primeiro ponto
     * @param lon1 longitude do primeiro ponto
     * @param lat2 latitude do segundo ponto
     * @param lon2 longitude do segundo ponto
     * @return distância em quilômetros
     */
    private double calcularHaversine(double lat1, double lon1,
                                     double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) *
                        Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
