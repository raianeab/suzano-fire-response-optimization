package grafo;

import java.util.*;

public class ResultadoAlocacao {

    // rastreadorId -> upId -> quantidade alocada
    private Map<Long, Map<Long, Integer>> alocacoes;

    public ResultadoAlocacao() {
        this.alocacoes = new HashMap<>();
    }

    public void adicionarAlocacao(Long rastreadorId, Long upId, int quantidade) {
        alocacoes
                .computeIfAbsent(rastreadorId, k -> new HashMap<>())
                .merge(upId, quantidade, Integer::sum);
    }

    public Map<Long, Map<Long, Integer>> getAlocacoes() {
        return alocacoes;
    }

    public int getQuantidadeAlocada(Long rastreadorId, Long upId) {
        return alocacoes
                .getOrDefault(rastreadorId, Collections.emptyMap())
                .getOrDefault(upId, 0);
    }

    public void imprimir() {
        for (Map.Entry<Long, Map<Long, Integer>> entry : alocacoes.entrySet()) {
            Long rastreadorId = entry.getKey();
            for (Map.Entry<Long, Integer> alocacao : entry.getValue().entrySet()) {
                System.out.println("Rastreador " + rastreadorId +
                        " → UP " + alocacao.getKey() +
                        " : " + alocacao.getValue() + " unidades");
            }
        }
    }
}
