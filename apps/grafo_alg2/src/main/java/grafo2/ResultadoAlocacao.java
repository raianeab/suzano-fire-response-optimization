package grafo2;

import main.UnidadeProdutiva;
import java.util.*;

/**
 * Classe responsável por armazenar e exibir os resultados da
 * alocação de recursos realizada pelo algoritmo logístico.
 *
 * O resultado mantém registros de:
 * - Alocações de recursos entre rastreadores e unidades produtivas
 * - Distâncias logísticas calculadas entre origem e destino
 * - Demanda original de cada ocorrência para classificação do atendimento
 *
 * Classifica cada ocorrência em três categorias:
 * - ATENDIDA: demanda totalmente satisfeita
 * - PARCIALMENTE ATENDIDA: recebeu recursos mas não o suficiente
 * - NAO ATENDIDA: não recebeu nenhum recurso
 *
 * Fornece métodos de agregação para consulta pelo front-end:
 * - Por UP, fazenda, núcleo e estado
 */
public class ResultadoAlocacao {

    /**
     * Mapa de alocações.
     * Estrutura: ID_Rastreador -> (ID_UP -> Quantidade Alocada)
     */
    private Map<Long, Map<Long, Integer>> alocacoes = new HashMap<>();

    /**
     * Mapa de distâncias logísticas.
     * Estrutura da chave: "ID_Rastreador-ID_UP"
     */
    private Map<String, Double> distancias = new HashMap<>();

    /**
     * Demanda original registrada por UP antes da execução do SSP.
     * Usado para classificar o nível de atendimento após a alocação.
     * Estrutura: ID_UP -> demanda original
     */
    private Map<Long, Integer> demandasOriginais = new HashMap<>();

    /**
     * Demanda restante não atendida por UP após a execução do SSP.
     * Estrutura: ID_UP -> quantidade que faltou
     */
    private Map<Long, Integer> demandasNaoAtendidas = new HashMap<>();

    // -------------------------------------------------------------------------
    // Registro de dados
    // -------------------------------------------------------------------------

    /**
     * Registra a demanda original de uma ocorrência antes da execução do SSP.
     * Deve ser chamado pelo SSP antes de iniciar a alocação.
     *
     * @param upId identificador da unidade produtiva
     * @param demandaOriginal demanda total solicitada
     */
    public void registrarDemandaOriginal(Long upId, int demandaOriginal) {
        demandasOriginais.put(upId, demandaOriginal);
    }

    /**
     * Registra demanda não atendida para uma UP após a execução do SSP.
     *
     * @param upId identificador da unidade produtiva
     * @param quantidadeFaltante quantidade que não pôde ser alocada
     */
    public void registrarDemandaNaoAtendida(Long upId, int quantidadeFaltante) {
        if (quantidadeFaltante > 0)
            demandasNaoAtendidas.put(upId, quantidadeFaltante);
    }

    /**
     * Registra uma nova alocação de recurso entre um rastreador e uma UP.
     *
     * @param rastreadorId identificador do rastreador
     * @param upId identificador da unidade produtiva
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
     * Registra a distância logística entre um rastreador e uma UP.
     *
     * @param rId identificador do rastreador
     * @param upId identificador da unidade produtiva
     * @param dist distância em quilômetros
     */
    public void registrarDistancia(Long rId, Long upId, double dist) {
        distancias.put(rId + "-" + upId, dist);
    }

    // -------------------------------------------------------------------------
    // Classificação de atendimento
    // -------------------------------------------------------------------------

    /**
     * Retorna as UPs com demanda totalmente atendida.
     *
     * @return lista de IDs das UPs atendidas completamente
     */
    public List<Long> getUPsAtendidas() {
        List<Long> result = new ArrayList<>();
        for (Long upId : demandasOriginais.keySet())
            if (!demandasNaoAtendidas.containsKey(upId) && totalAlocadoPorUP(upId) > 0)
                result.add(upId);
        return result;
    }

    /**
     * Retorna as UPs com demanda parcialmente atendida —
     * receberam recursos mas não o suficiente.
     *
     * @return lista de IDs das UPs parcialmente atendidas
     */
    public List<Long> getUPsParcialmenteAtendidas() {
        List<Long> result = new ArrayList<>();
        for (Long upId : demandasNaoAtendidas.keySet())
            if (totalAlocadoPorUP(upId) > 0)
                result.add(upId);
        return result;
    }

    /**
     * Retorna as UPs que não receberam nenhum recurso.
     *
     * @return lista de IDs das UPs não atendidas
     */
    public List<Long> getUPsNaoAtendidas() {
        List<Long> result = new ArrayList<>();
        for (Long upId : demandasOriginais.keySet())
            if (totalAlocadoPorUP(upId) == 0)
                result.add(upId);
        return result;
    }

    /**
     * Retorna o total alocado para uma UP específica somando
     * todos os rastreadores que enviaram recursos para ela.
     *
     * @param upId identificador da unidade produtiva
     * @return total alocado para a UP
     */
    private int totalAlocadoPorUP(Long upId) {
        int total = 0;
        for (Map<Long, Integer> porUP : alocacoes.values())
            total += porUP.getOrDefault(upId, 0);
        return total;
    }

    // -------------------------------------------------------------------------
    // Métodos de agregação para o front-end
    // -------------------------------------------------------------------------

    /**
     * Retorna o total de recursos alocados por UP.
     *
     * @return mapa ID_UP -> total alocado
     */
    public Map<Long, Integer> agregarPorUP() {
        Map<Long, Integer> resultado = new HashMap<>();
        for (Map<Long, Integer> porUP : alocacoes.values())
            for (Map.Entry<Long, Integer> entrada : porUP.entrySet())
                resultado.merge(entrada.getKey(), entrada.getValue(), Integer::sum);
        return resultado;
    }

    /**
     * Retorna o total de recursos alocados por fazenda.
     *
     * @param upPorId mapa ID_UP -> UnidadeProdutiva
     * @return mapa nome_fazenda -> total alocado
     */
    public Map<String, Integer> agregarPorFazenda(Map<Long, UnidadeProdutiva> upPorId) {
        Map<String, Integer> resultado = new HashMap<>();
        for (Map<Long, Integer> porUP : alocacoes.values()) {
            for (Map.Entry<Long, Integer> entrada : porUP.entrySet()) {
                UnidadeProdutiva up = upPorId.get(entrada.getKey());
                if (up == null || up.getFazenda() == null) continue;
                resultado.merge(up.getFazenda().getNome(), entrada.getValue(), Integer::sum);
            }
        }
        return resultado;
    }

    /**
     * Retorna o total de recursos alocados por núcleo operacional.
     *
     * @param upPorId mapa ID_UP -> UnidadeProdutiva
     * @return mapa nome_nucleo -> total alocado
     */
    public Map<String, Integer> agregarPorNucleo(Map<Long, UnidadeProdutiva> upPorId) {
        Map<String, Integer> resultado = new HashMap<>();
        for (Map<Long, Integer> porUP : alocacoes.values()) {
            for (Map.Entry<Long, Integer> entrada : porUP.entrySet()) {
                UnidadeProdutiva up = upPorId.get(entrada.getKey());
                if (up == null || up.getFazenda() == null
                        || up.getFazenda().getNucleo() == null) continue;
                resultado.merge(up.getFazenda().getNucleo().getCodigo(),
                        entrada.getValue(), Integer::sum);
            }
        }
        return resultado;
    }

    /**
     * Retorna o total de recursos alocados por estado (base operacional).
     *
     * @param upPorId mapa ID_UP -> UnidadeProdutiva
     * @return mapa nome_estado -> total alocado
     */
    public Map<String, Integer> agregarPorEstado(Map<Long, UnidadeProdutiva> upPorId) {
        Map<String, Integer> resultado = new HashMap<>();
        for (Map<Long, Integer> porUP : alocacoes.values()) {
            for (Map.Entry<Long, Integer> entrada : porUP.entrySet()) {
                UnidadeProdutiva up = upPorId.get(entrada.getKey());
                if (up == null || up.getFazenda() == null
                        || up.getFazenda().getNucleo() == null
                        || up.getFazenda().getNucleo().getBase() == null) continue;
                resultado.merge(up.getFazenda().getNucleo().getBase().getNome(),
                        entrada.getValue(), Integer::sum);
            }
        }
        return resultado;
    }

    /**
     * Retorna as demandas não atendidas por UP.
     *
     * @return mapa ID_UP -> quantidade não atendida
     */
    public Map<Long, Integer> getDemandasNaoAtendidas() {
        return Collections.unmodifiableMap(demandasNaoAtendidas);
    }

    // -------------------------------------------------------------------------
    // Impressão do relatório
    // -------------------------------------------------------------------------

    /**
     * Imprime o relatório completo de alocações com classificação
     * de atendimento por ocorrência.
     *
     * @param recurso nome do recurso analisado
     * @param nomesRastreadores mapa ID -> nome do rastreador
     * @param tradutorCodigosUP mapa ID -> código da UP
     */
    public void imprimirComNomes(
            String recurso,
            Map<Long, String> nomesRastreadores,
            Map<Long, String> tradutorCodigosUP) {

        System.out.println("\n----------------------------------------------------------------------------------");
        System.out.println("   RELATORIO DE LOGISTICA - RECURSO: " + recurso.toUpperCase());
        System.out.println("----------------------------------------------------------------------------------");

        if (alocacoes.isEmpty()) {
            System.out.println("  Nenhuma alocacao realizada.");
        } else {
            List<String[]> linhas = new ArrayList<>();
            for (var entradaR : alocacoes.entrySet()) {
                Long rId = entradaR.getKey();
                String nomeRastreador = nomesRastreadores.getOrDefault(rId, "Rastreador #" + rId);
                for (var entradaUP : entradaR.getValue().entrySet()) {
                    Long upId = entradaUP.getKey();
                    String codigoUP = tradutorCodigosUP.getOrDefault(upId, "ID: " + upId);
                    double dist = distancias.getOrDefault(rId + "-" + upId, 0.0);
                    int qtd = entradaUP.getValue();
                    linhas.add(new String[]{
                            codigoUP,
                            String.valueOf(dist),
                            String.format(" %-18s  ->  CODIGO UP: %-10s | Qtd: %d | Dist: %.2f km",
                                    nomeRastreador, codigoUP, qtd, dist)
                    });
                }
            }
            linhas.sort(Comparator
                    .comparing((String[] l) -> l[0])
                    .thenComparingDouble(l -> Double.parseDouble(l[1])));
            for (String[] linha : linhas)
                System.out.println(linha[2]);
        }

        System.out.println("----------------------------------------------------------------------------------");

        // Classificação de atendimento
        List<Long> atendidas = getUPsAtendidas();
        List<Long> parciais  = getUPsParcialmenteAtendidas();
        List<Long> naoAtend  = getUPsNaoAtendidas();

        System.out.println("\n  STATUS DE ATENDIMENTO:");

        if (!atendidas.isEmpty()) {
            System.out.println("\n  [OK] Ocorrencias totalmente atendidas (" + atendidas.size() + "):");
            for (Long upId : atendidas) {
                String codigo = tradutorCodigosUP.getOrDefault(upId, "ID: " + upId);
                int total = totalAlocadoPorUP(upId);
                System.out.println("    " + codigo
                        + " — demanda: " + demandasOriginais.getOrDefault(upId, 0)
                        + " | alocado: " + total);
            }
        }

        if (!parciais.isEmpty()) {
            System.out.println("\n  [PARCIAL] Ocorrencias parcialmente atendidas (" + parciais.size() + "):");
            for (Long upId : parciais) {
                String codigo = tradutorCodigosUP.getOrDefault(upId, "ID: " + upId);
                int total = totalAlocadoPorUP(upId);
                int faltou = demandasNaoAtendidas.getOrDefault(upId, 0);
                System.out.println("    " + codigo
                        + " — demanda: " + demandasOriginais.getOrDefault(upId, 0)
                        + " | alocado: " + total
                        + " | faltaram: " + faltou);
            }
        }

        if (!naoAtend.isEmpty()) {
            System.out.println("\n  [ALERTA] Ocorrencias sem recursos (" + naoAtend.size() + "):");
            for (Long upId : naoAtend) {
                String codigo = tradutorCodigosUP.getOrDefault(upId, "ID: " + upId);
                System.out.println("    " + codigo
                        + " — demanda: " + demandasOriginais.getOrDefault(upId, 0)
                        + " | nenhum recurso alocado");
            }
        }
    }

    public int getQuantidadeAlocada(Long rastreadorId, Long upId) {
        return alocacoes
                .getOrDefault(rastreadorId, Collections.emptyMap())
                .getOrDefault(upId, 0);
    }

    public Map<Long, Map<Long, Integer>> getAlocacoes() {
        return alocacoes;
    }
}
