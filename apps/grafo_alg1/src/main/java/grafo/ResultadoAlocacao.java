package grafo;

import java.util.*;

/**
 * Classe responsável por armazenar e exibir os resultados da
 * alocação de recursos realizada pelo algoritmo logístico.
 *
 * O resultado mantém registros de:
 *
 * - Alocações de recursos entre rastreadores e unidades produtivas.
 * - Distâncias logísticas calculadas entre origem e destino.
 *
 * Esses dados são utilizados posteriormente para gerar
 * relatórios legíveis para o usuário.
 */
public class ResultadoAlocacao {

    /**
     * Mapa de alocações.
     *
     * Estrutura:
     *
     * ID_Rastreador -> (ID_UP -> Quantidade Alocada)
     */
    private Map<Long, Map<Long, Integer>> alocacoes = new HashMap<>();

    /**
     * Mapa de distâncias logísticas.
     *
     * Estrutura da chave:
     *
     * "ID_Rastreador-ID_UP"
     */
    private Map<String, Double> distancias = new HashMap<>();


    /**
     * Registra uma nova alocação de recurso entre um rastreador
     * e uma unidade produtiva.
     *
     * Caso já exista uma alocação entre os dois, o valor é somado.
     *
     * @param rastreadorId identificador do rastreador (origem)
     * @param upId identificador da unidade produtiva (destino)
     * @param quantidade quantidade de recursos alocados
     */
    public void adicionarAlocacao(Long rastreadorId, Long upId, int quantidade) {

        if (quantidade > 0) {

            alocacoes
                .computeIfAbsent(rastreadorId, k -> new HashMap<>())
                .merge(upId, quantidade, Integer::sum);
        }
    }


    /**
     * Registra a distância logística entre um rastreador
     * e uma unidade produtiva.
     *
     * @param rId identificador do rastreador
     * @param upId identificador da unidade produtiva
     * @param dist distância em quilômetros
     */
    public void registrarDistancia(Long rId, Long upId, double dist) {

        distancias.put(rId + "-" + upId, dist);
    }


    /**
     * Imprime no console um relatório detalhado das alocações
     * realizadas para um determinado tipo de recurso.
     *
     * O relatório inclui:
     *
     * - Nome do rastreador
     * - Código da unidade produtiva
     * - Quantidade alocada
     * - Distância logística
     *
     * @param recurso nome do recurso analisado
     * @param nomesRastreadores mapa de tradução de IDs de rastreadores para nomes
     * @param tradutorCodigosUP mapa de tradução de IDs de UPs para seus códigos
     */

    public void imprimirComNomes(
            String recurso,
            Map<Long, String> nomesRastreadores,
            Map<Long, String> tradutorCodigosUP) {

        if (alocacoes.isEmpty()) {
            System.out.println("⚠️  Nenhuma alocação para: " + recurso);
            return;
        }

        // Monta lista de linhas para ordenar
        List<String[]> linhas = new ArrayList<>();
        for (var entradaR : alocacoes.entrySet()) {
            Long rId = entradaR.getKey();
            String nomeRastreador = nomesRastreadores.getOrDefault(rId, "Rastreador #" + rId);
            for (var entradaUP : entradaR.getValue().entrySet()) {
                Long upId = entradaUP.getKey();
                String codigoUP = tradutorCodigosUP.getOrDefault(upId, "ID: " + upId);
                double dist = distancias.getOrDefault(rId + "-" + upId, 0.0);
                int qtd = entradaUP.getValue();
                // [0]=codigoUP, [1]=dist, [2]=linha formatada
                linhas.add(new String[]{
                        codigoUP,
                        String.valueOf(dist),
                        String.format("🚛 %-18s  ➔  📍 CÓDIGO UP: %-10s | Qtd: %d | Dist: %.2f km",
                                nomeRastreador, codigoUP, qtd, dist)
                });
            }
        }

        // Ordena por UP e depois por distância
        linhas.sort(Comparator
                .comparing((String[] l) -> l[0])
                .thenComparingDouble(l -> Double.parseDouble(l[1])));

        System.out.println("\n----------------------------------------------------------------------------------");
        System.out.println("   RELATÓRIO DE LOGÍSTICA - RECURSO: " + recurso.toUpperCase());
        System.out.println("----------------------------------------------------------------------------------");
        for (String[] linha : linhas)
            System.out.println(linha[2]);
        System.out.println("----------------------------------------------------------------------------------\n");
    }


    public int getQuantidadeAlocada(Long rastreadorId, Long upId) {
        return alocacoes
                .getOrDefault(rastreadorId, Collections.emptyMap())
                .getOrDefault(upId, 0);
    }

    /**
     * Retorna o mapa completo de alocações.
     * Usado pelo SSP para devolver recursos ao encerrar uma ocorrência.
     *
     * @return mapa rastreadorId -> (upId -> quantidade)
     */
    public Map<Long, Map<Long, Integer>> getAlocacoes() {
        return alocacoes;
    }

}
