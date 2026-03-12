package grafo;

import java.util.*;

/**
 * Armazena e exibe os resultados da alocação de recursos.
 */
public class ResultadoAlocacao {
    // Mapa: ID do Rastreador -> (ID da UP -> Quantidade Alocada)
    private Map<Long, Map<Long, Integer>> alocacoes = new HashMap<>();

    // Mapa: "ID_Rastreador-ID_UP" -> Distância em km
    private Map<String, Double> distancias = new HashMap<>();

    /**
     * Registra uma alocação de recurso no sistema.
     */
    public void adicionarAlocacao(Long rastreadorId, Long upId, int quantidade) {
        if (quantidade > 0) {
            alocacoes.computeIfAbsent(rastreadorId, k -> new HashMap<>())
                     .merge(upId, quantidade, Integer::sum);
        }
    }

    /**
     * Registra a distância calculada entre o rastreador e a unidade produtiva.
     */
    public void registrarDistancia(Long rId, Long upId, double dist) {
        distancias.put(rId + "-" + upId, dist);
    }

    /**
     * Imprime o relatório final de logística com nomes legíveis e códigos das UPs.
     */
    public void imprimirComNomes(String recurso, Map<Long, String> nomesRastreadores, Map<Long, String> tradutorCodigosUP) {
    if (alocacoes.isEmpty()) {
        System.out.println("⚠️  Nenhuma alocação para: " + recurso);
        return;
    }



    System.out.println("\n----------------------------------------------------------------------------------");
    System.out.println("   RELATÓRIO DE LOGÍSTICA - RECURSO: " + recurso.toUpperCase());
    System.out.println("----------------------------------------------------------------------------------");

    for (var entradaR : alocacoes.entrySet()) {
        Long rId = entradaR.getKey();
        String nomeRastreador = nomesRastreadores.getOrDefault(rId, "Rastreador #" + rId);

        for (var entradaUP : entradaR.getValue().entrySet()) {
            Long upId = entradaUP.getKey();

            // Aqui ele busca o up.getCodigo() que você mapeou na Main
            String codigoUP = tradutorCodigosUP.get(upId);

            if (codigoUP == null) {
                codigoUP = "ID: " + upId; // Caso o ID não bata
            }

            double dist = distancias.getOrDefault(rId + "-" + upId, 0.0);
            int qtd = entradaUP.getValue();

            System.out.printf("🚛 %-18s  ➔  📍 CÓDIGO UP: %-10s | Qtd: %d | Dist: %.2f km%n",
                    nomeRastreador, codigoUP, qtd, dist);
        }
    }
    System.out.println("----------------------------------------------------------------------------------\n");
    }

    public int getQuantidadeAlocada(Long rastreadorId, Long upId) {
        return alocacoes
                .getOrDefault(rastreadorId, Collections.emptyMap())
                .getOrDefault(upId, 0);
    }

}
