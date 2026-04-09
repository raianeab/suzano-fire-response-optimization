package grafo;

import dominio.UnidadeProdutiva;
import java.util.*;

/**
 * Armazena e classifica os resultados da alocação de recursos.
 *
 * Classifica cada ocorrência em:
 * - ATENDIDA: demanda totalmente satisfeita
 * - PARCIALMENTE ATENDIDA: recebeu recursos mas não o suficiente
 * - NAO ATENDIDA: não recebeu nenhum recurso
 *
 * @author G02
 */
public class ResultadoAlocacao {

    /** ID_Rastreador -> (ID_UP -> Quantidade Alocada) */
    private final Map<Long, Map<Long, Integer>> alocacoes = new HashMap<>();

    /** "ID_Rastreador-ID_UP" -> distância em km */
    private final Map<String, Double> distancias = new HashMap<>();

    /** ID_UP -> demanda original */
    private final Map<Long, Integer> demandasOriginais = new HashMap<>();

    /** ID_UP -> quantidade não atendida */
    private final Map<Long, Integer> demandasNaoAtendidas = new HashMap<>();

    // -------------------------------------------------------------------------
    // Registro
    // -------------------------------------------------------------------------

    /**
     * Registra a demanda original de uma UP antes do início da alocação.
     * Necessário para classificar o atendimento ao final.
     *
     * @param upId           id da unidade produtiva
     * @param demandaOriginal quantidade total de recursos solicitados
     */
    public void registrarDemandaOriginal(Long upId, int demandaOriginal) {
        demandasOriginais.put(upId, demandaOriginal);
    }

    /**
     * Registra a quantidade de recursos que não foram alocados para uma UP.
     * Apenas registra se a quantidade for positiva.
     *
     * @param upId               id da unidade produtiva
     * @param quantidadeFaltante quantidade de recursos não atendidos
     */
    public void registrarDemandaNaoAtendida(Long upId, int quantidadeFaltante) {
        if (quantidadeFaltante > 0)
            demandasNaoAtendidas.put(upId, quantidadeFaltante);
    }

    /**
     * Registra uma alocação de recursos de um rastreador/cluster para uma UP.
     * Acumula a quantidade se já houver uma alocação prévia entre o mesmo par.
     *
     * @param rastreadorId id do rastreador ou cluster de origem
     * @param upId         id da unidade produtiva de destino
     * @param quantidade   quantidade de recursos alocados
     */
    public void adicionarAlocacao(Long rastreadorId, Long upId, int quantidade) {
        if (quantidade > 0)
            alocacoes.computeIfAbsent(rastreadorId, k -> new HashMap<>())
                    .merge(upId, quantidade, Integer::sum);
    }

    /**
     * Registra a distância entre um rastreador/cluster e uma UP.
     *
     * @param rId  id do rastreador ou cluster
     * @param upId id da unidade produtiva
     * @param dist distância em km entre o par
     */
    public void registrarDistancia(Long rId, Long upId, double dist) {
        distancias.put(rId + "-" + upId, dist);
    }

    // -------------------------------------------------------------------------
    // Consultas
    // -------------------------------------------------------------------------

    /**
     * Retorna a distância registrada entre um rastreador/cluster e uma UP.
     *
     * @param rId  id do rastreador ou cluster
     * @param upId id da UP
     * @return distância em km, ou 0.0 se não registrada
     */
    public double getDistancia(Long rId, Long upId) {
        return distancias.getOrDefault(rId + "-" + upId, 0.0);
    }

    /**
     * Calcula o custo total da alocação: soma(distância × quantidade).
     * Usa as distâncias registradas via {@link #registrarDistancia}.
     */
    public double getCustoTotal() {
        double total = 0;
        for (var eR : alocacoes.entrySet()) {
            long rId = eR.getKey();
            for (var eUP : eR.getValue().entrySet()) {
                long upId = eUP.getKey();
                int  qtd  = eUP.getValue();
                total += getDistancia(rId, upId) * qtd;
            }
        }
        return total;
    }

    /**
     * Retorna a quantidade alocada de um rastreador para uma UP.
     *
     * @param rastreadorId id do rastreador ou cluster
     * @param upId         id da unidade produtiva
     * @return quantidade alocada, ou 0 se não houver alocação
     */
    public int getQuantidadeAlocada(Long rastreadorId, Long upId) {
        return alocacoes.getOrDefault(rastreadorId, Collections.emptyMap())
                .getOrDefault(upId, 0);
    }

    /**
     * Retorna o mapa completo de alocações: rastreadorId → (upId → quantidade).
     *
     * @return mapa de alocações realizadas
     */
    public Map<Long, Map<Long, Integer>> getAlocacoes() {
        return alocacoes;
    }

    /**
     * Retorna o mapa de demandas não atendidas: upId → quantidade faltante.
     *
     * @return mapa imutável de demandas não atendidas
     */
    public Map<Long, Integer> getDemandasNaoAtendidas() {
        return Collections.unmodifiableMap(demandasNaoAtendidas);
    }

    // -------------------------------------------------------------------------
    // Classificação de atendimento
    // -------------------------------------------------------------------------

    public List<Long> getUPsAtendidas() {
        List<Long> result = new ArrayList<>();
        for (Long upId : demandasOriginais.keySet())
            if (!demandasNaoAtendidas.containsKey(upId) && totalAlocadoPorUP(upId) > 0)
                result.add(upId);
        return result;
    }

    public List<Long> getUPsParcialmenteAtendidas() {
        List<Long> result = new ArrayList<>();
        for (Long upId : demandasNaoAtendidas.keySet())
            if (totalAlocadoPorUP(upId) > 0)
                result.add(upId);
        return result;
    }

    public List<Long> getUPsNaoAtendidas() {
        List<Long> result = new ArrayList<>();
        for (Long upId : demandasOriginais.keySet())
            if (totalAlocadoPorUP(upId) == 0)
                result.add(upId);
        return result;
    }

    private int totalAlocadoPorUP(Long upId) {
        int total = 0;
        for (Map<Long, Integer> porUP : alocacoes.values())
            total += porUP.getOrDefault(upId, 0);
        return total;
    }

    // -------------------------------------------------------------------------
    // Agregações para o front-end
    // -------------------------------------------------------------------------

    public Map<Long, Integer> agregarPorUP() {
        Map<Long, Integer> resultado = new HashMap<>();
        for (Map<Long, Integer> porUP : alocacoes.values())
            for (var entrada : porUP.entrySet())
                resultado.merge(entrada.getKey(), entrada.getValue(), Integer::sum);
        return resultado;
    }

    public Map<String, Integer> agregarPorFazenda(Map<Long, UnidadeProdutiva> upPorId) {
        Map<String, Integer> resultado = new HashMap<>();
        for (Map<Long, Integer> porUP : alocacoes.values())
            for (var entrada : porUP.entrySet()) {
                UnidadeProdutiva up = upPorId.get(entrada.getKey());
                if (up == null || up.getFazenda() == null) continue;
                resultado.merge(up.getFazenda().getNome(), entrada.getValue(), Integer::sum);
            }
        return resultado;
    }

    public Map<String, Integer> agregarPorNucleo(Map<Long, UnidadeProdutiva> upPorId) {
        Map<String, Integer> resultado = new HashMap<>();
        for (Map<Long, Integer> porUP : alocacoes.values())
            for (var entrada : porUP.entrySet()) {
                UnidadeProdutiva up = upPorId.get(entrada.getKey());
                if (up == null || up.getFazenda() == null
                        || up.getFazenda().getNucleo() == null) continue;
                resultado.merge(up.getFazenda().getNucleo().getCodigo(),
                        entrada.getValue(), Integer::sum);
            }
        return resultado;
    }

    public Map<String, Integer> agregarPorEstado(Map<Long, UnidadeProdutiva> upPorId) {
        Map<String, Integer> resultado = new HashMap<>();
        for (Map<Long, Integer> porUP : alocacoes.values())
            for (var entrada : porUP.entrySet()) {
                UnidadeProdutiva up = upPorId.get(entrada.getKey());
                if (up == null || up.getFazenda() == null
                        || up.getFazenda().getNucleo() == null
                        || up.getFazenda().getNucleo().getBase() == null) continue;
                resultado.merge(up.getFazenda().getNucleo().getBase().getNome(),
                        entrada.getValue(), Integer::sum);
            }
        return resultado;
    }

    // -------------------------------------------------------------------------
    // Impressão
    // -------------------------------------------------------------------------

    public void imprimirComNomes(String recurso,
                                 Map<Long, String> nomesRastreadores,
                                 Map<Long, String> tradutorCodigosUP) {

        System.out.println("\n----------------------------------------------------------------------------------");
        System.out.println("   RELATORIO DE LOGISTICA - RECURSO: " + recurso.toUpperCase());
        System.out.println("----------------------------------------------------------------------------------");

        if (alocacoes.isEmpty()) {
            System.out.println("  Nenhuma alocacao realizada.");
        } else {
            List<String[]> linhas = new ArrayList<>();
            for (var eR : alocacoes.entrySet()) {
                Long rId = eR.getKey();
                String nomeR = nomesRastreadores.getOrDefault(rId, "Rastreador #" + rId);
                for (var eUP : eR.getValue().entrySet()) {
                    Long upId = eUP.getKey();
                    String codUP = tradutorCodigosUP.getOrDefault(upId, "ID: " + upId);
                    double dist = getDistancia(rId, upId);
                    int qtd = eUP.getValue();
                    linhas.add(new String[]{
                            codUP,
                            String.valueOf(dist),
                            String.format(" %-18s  ->  CODIGO UP: %-10s | Qtd: %d | Dist: %.2f km",
                                    nomeR, codUP, qtd, dist)
                    });
                }
            }
            linhas.sort(Comparator.comparing((String[] l) -> l[0])
                    .thenComparingDouble(l -> Double.parseDouble(l[1])));
            linhas.forEach(l -> System.out.println(l[2]));
        }

        System.out.println("----------------------------------------------------------------------------------");

        List<Long> atendidas = getUPsAtendidas();
        List<Long> parciais  = getUPsParcialmenteAtendidas();
        List<Long> naoAtend  = getUPsNaoAtendidas();

        System.out.println("\n  STATUS DE ATENDIMENTO:");

        if (!atendidas.isEmpty()) {
            System.out.println("\n  [OK] Ocorrencias totalmente atendidas (" + atendidas.size() + "):");
            atendidas.forEach(upId -> System.out.println("    "
                    + tradutorCodigosUP.getOrDefault(upId, "ID: " + upId)
                    + " — demanda: " + demandasOriginais.getOrDefault(upId, 0)
                    + " | alocado: " + totalAlocadoPorUP(upId)));
        }
        if (!parciais.isEmpty()) {
            System.out.println("\n  [PARCIAL] Ocorrencias parcialmente atendidas (" + parciais.size() + "):");
            parciais.forEach(upId -> System.out.println("    "
                    + tradutorCodigosUP.getOrDefault(upId, "ID: " + upId)
                    + " — demanda: " + demandasOriginais.getOrDefault(upId, 0)
                    + " | alocado: " + totalAlocadoPorUP(upId)
                    + " | faltaram: " + demandasNaoAtendidas.getOrDefault(upId, 0)));
        }
        if (!naoAtend.isEmpty()) {
            System.out.println("\n  [ALERTA] Ocorrencias sem recursos (" + naoAtend.size() + "):");
            naoAtend.forEach(upId -> System.out.println("    "
                    + tradutorCodigosUP.getOrDefault(upId, "ID: " + upId)
                    + " — demanda: " + demandasOriginais.getOrDefault(upId, 0)
                    + " | nenhum recurso alocado"));
        }
    }
}
