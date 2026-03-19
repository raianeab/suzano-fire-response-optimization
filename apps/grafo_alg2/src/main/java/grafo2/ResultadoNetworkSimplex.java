package grafo2;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Encapsula o resultado da execução do Network Simplex para um tipo de recurso.
 *
 * Contém:
 *  - Status da solução (OTIMO, INFACTIVEL, ILIMITADO, ITERACOES_MAX)
 *  - Custo logístico total da alocação ótima
 *  - Mapa de alocação: rastreadorId → ocorrenciaId → quantidade alocada
 *  - Número de iterações realizadas
 *  - Tipo de recurso processado
 *  - Déficit: quantidade não alocada (se infactível)
 *
 * @author G02
 * @version 1.0
 */
public class ResultadoNetworkSimplex {

    /**
     * Status da solução retornada pelo Network Simplex.
     */
    public enum Status {
        /** Solução ótima encontrada. */
        OTIMO,
        /** Problema infactível — demanda não atendida completamente. */
        INFACTIVEL,
        /** Problema ilimitado. */
        ILIMITADO,
        /** Limite de iterações atingido sem convergência. */
        ITERACOES_MAX
    }

    private final Status status;
    private final String tipoRecurso;
    private final double custoTotal;
    private final int numIteracoes;

    /**
     * Mapa de alocação: rastreadorId → ocorrenciaId → quantidade alocada.
     * Contém apenas arestas reais com fluxo > 0.
     */
    private final Map<Long, Map<Long, Integer>> alocacao;

    /** Quantidade de recursos não alocados (somente para INFACTIVEL). */
    private final int deficit;

    // -------------------------------------------------------------------------
    // Construtor
    // -------------------------------------------------------------------------

    /**
     * Cria o resultado do Network Simplex.
     *
     * @param status             status da solução
     * @param tipoRecurso        tipo de recurso processado
     * @param custoTotal         custo logístico total
     * @param numIteracoes       número de iterações realizadas
     * @param arestas            todas as arestas do grafo
     * @param arestasArtificiais arestas artificiais (para calcular déficit)
     */
    public ResultadoNetworkSimplex(Status status, String tipoRecurso,
                                    double custoTotal, int numIteracoes,
                                    List<Aresta> arestas,
                                    List<Aresta> arestasArtificiais) {
        this.status = status;
        this.tipoRecurso = tipoRecurso;
        this.custoTotal = custoTotal;
        this.numIteracoes = numIteracoes;
        this.alocacao = new LinkedHashMap<>();

        // Extrai alocação real (arestas diretas, não artificiais, com fluxo > 0)
        for (Aresta a : arestas) {
            if (!a.isReversa()
                    && a.getCustoLogistico() < InicializadorRede.BIG_M
                    && a.getFluxo() > 0
                    && a.getOrigem().isOrigem()
                    && a.getDestino().isDestino()) {
                long rastreadorId = a.getOrigem().getId();
                long ocorrenciaId = a.getDestino().getId();
                alocacao
                    .computeIfAbsent(rastreadorId, k -> new LinkedHashMap<>())
                    .put(ocorrenciaId, a.getFluxo());
            }
        }

        // Calcula déficit (fluxo nas arestas artificiais que chegam ao destino)
        int def = 0;
        for (Aresta a : arestasArtificiais) {
            if (a.getDestino().isDestino() && a.getFluxo() > 0) {
                def += a.getFluxo();
            }
        }
        this.deficit = def;
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    /**
     * Retorna o status da solução.
     *
     * @return status
     */
    public Status getStatus() { return status; }

    /**
     * Retorna o tipo de recurso processado.
     *
     * @return tipo de recurso
     */
    public String getTipoRecurso() { return tipoRecurso; }

    /**
     * Retorna o custo logístico total da alocação.
     *
     * @return custo total
     */
    public double getCustoTotal() { return custoTotal; }

    /**
     * Retorna o número de iterações realizadas.
     *
     * @return número de iterações
     */
    public int getNumIteracoes() { return numIteracoes; }

    /**
     * Retorna o mapa de alocação: rastreadorId → ocorrenciaId → quantidade.
     *
     * @return mapa de alocação
     */
    public Map<Long, Map<Long, Integer>> getAlocacao() { return alocacao; }

    /**
     * Retorna o déficit de recursos não alocados.
     *
     * @return déficit
     */
    public int getDeficit() { return deficit; }

    /**
     * Verifica se a solução é ótima.
     *
     * @return true se status for OTIMO
     */
    public boolean isOtimo() { return status == Status.OTIMO; }

    // -------------------------------------------------------------------------
    // Apresentação
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════╗\n");
        sb.append("║  Resultado Network Simplex — ").append(tipoRecurso).append("\n");
        sb.append("╠══════════════════════════════════════════════╣\n");
        sb.append(String.format("  Status     : %s%n", status));
        sb.append(String.format("  Custo total: %.6f%n", custoTotal));
        sb.append(String.format("  Iterações  : %d%n", numIteracoes));
        if (deficit > 0) {
            sb.append(String.format("  Déficit    : %d unidade(s) não alocada(s)%n", deficit));
        }
        if (!alocacao.isEmpty()) {
            sb.append("\n  Alocação de recursos:\n");
            for (Map.Entry<Long, Map<Long, Integer>> er : alocacao.entrySet()) {
                for (Map.Entry<Long, Integer> eo : er.getValue().entrySet()) {
                    sb.append(String.format(
                            "    Rastreador %3d → Ocorrência %3d : %d unidade(s)%n",
                            er.getKey(), eo.getKey(), eo.getValue()));
                }
            }
        }
        sb.append("╚══════════════════════════════════════════════╝");
        return sb.toString();
    }
}