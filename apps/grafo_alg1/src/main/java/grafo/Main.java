package grafo;

import main.UnidadeProdutiva;
import main.Rastreadores;
import main.OcorrenciaIncendio;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Classe principal responsável por iniciar e coordenar a execução
 * do sistema de alocação de recursos para combate a incêndios.
 *
 * Fluxo: Excel → Objetos de Domínio → Construção do Grafo → SSP → Relatório
 *
 * As ocorrências utilizadas na validação são fixas e reprodutíveis —
 * qualquer execução com os mesmos arquivos de entrada produz o mesmo resultado.
 *
 * @author G02
 */
public class Main {

    /**
     * Códigos das UPs utilizadas na validação documentada.
     * Fixados para garantir reprodutibilidade do experimento.
     */
    private static final String[] CODIGOS_UPS_VALIDACAO = {
            "C1CH", "T1CE", "T2AC", "T3BB", "T3BH", "T6A1", "T6CN", "T6CV", "T8BC", "T8BI"
    };

    public static void main(String[] args) {
        try {
            LeitorDados leitor = new LeitorDados();

            // 1. Leitura dos dados do Excel
            List<UnidadeProdutiva> unidades = leitor.lerUnidadesProdutivas("data/Fazendas_MS_com_ID.xlsx");

            // 2. Mapas auxiliares para o relatório (ID → Nome legível)
            Map<Long, String> mapaNomesRastreadores = new HashMap<>();
            Map<Long, String> mapaNomesUPs = new HashMap<>();

            // Lê rastreadores uma vez só para montar o mapa de nomes
            List<Rastreadores> rastreatoresRef = leitor.lerRastreadores("data/rastreadores.xlsx");
            for (Rastreadores r : rastreatoresRef)
                mapaNomesRastreadores.put(r.getId(), r.getNome());

            for (UnidadeProdutiva up : unidades)
                mapaNomesUPs.put(up.getId(), "UP: " + up.getCodigo());

            // 3. Ocorrências fixas para validação reprodutível
            List<OcorrenciaIncendio> ocorrencias = gerarOcorrenciasFixas(unidades);

            String[] tiposParaProcessar = {"Avião", "Veículo 4x4", "Veículo 4x2"};
            ConstrutorGrafo construtor = new ConstrutorGrafo();
            long inicioTotal = System.currentTimeMillis();

            for (String tipo : tiposParaProcessar) {

                // Relê os rastreadores a cada tipo para garantir estoque independente por recurso
                // Avião zerado não deve afetar Veículo 4x4 — cada tipo tem seu próprio ciclo
                List<Rastreadores> rastreadores = leitor.lerRastreadores("data/rastreadores.xlsx");

                // 4. Demanda configurada para forçar complementação entre rastreadores:
                // Avião: demanda 5, estoque total disponível = 19 para 10 ocorrências (total necessário: 50)
                // Veículo 4x4: demanda 10, maior estoque individual é 8 → requer complementação
                // Veículo 4x2: demanda 8, maior estoque individual é 7 → requer complementação
                int qtdNecessaria;
                if (tipo.equals("Avião")) {
                    qtdNecessaria = 5;
                } else if (tipo.equals("Veículo 4x4")) {
                    qtdNecessaria = 10;
                } else {
                    qtdNecessaria = 8;
                }

                for (OcorrenciaIncendio oc : ocorrencias)
                    oc.adicionarRecurso(tipo, qtdNecessaria);

                System.out.println("\n--- Iniciando Alocação: " + tipo + " (demanda por UP: " + qtdNecessaria + ") ---");
                long inicioCiclo = System.currentTimeMillis();

                // 5. Construção do grafo — um por tipo de recurso
                List<Grafo> grafos = construtor.construirGrafos(rastreadores, ocorrencias);

                if (grafos != null && !grafos.isEmpty()) {
                    // 6. Execução do SSP — minimiza custo logístico total
                    SSP ssp = new SSP();
                    ResultadoAlocacao resultado = ssp.executar(grafos.get(0), rastreadores, tipo);

                    // 7. Relatório com nomes legíveis
                    resultado.imprimirComNomes(tipo, mapaNomesRastreadores, mapaNomesUPs);
                } else {
                    System.out.println("Aviso: Nenhum grafo gerado para " + tipo + ". Verifique o estoque no Excel.");
                }

                long fimCiclo = System.currentTimeMillis();
                System.out.println("Tempo de execução (" + tipo + "): " + (fimCiclo - inicioCiclo) + " ms");
            }

            long fimTotal = System.currentTimeMillis();
            System.out.println("\nTempo total de execução: " + (fimTotal - inicioTotal) + " ms");

        } catch (Exception e) {
            System.err.println("Erro na execução: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gera ocorrências fixas a partir de códigos de UP pré-definidos.
     * Garante reprodutibilidade — o mesmo conjunto de ocorrências é usado
     * em toda execução, permitindo validação e comparação de resultados.
     *
     * @param unidades lista de unidades produtivas disponíveis
     * @return lista de ocorrências fixas para validação
     */
    private static List<OcorrenciaIncendio> gerarOcorrenciasFixas(List<UnidadeProdutiva> unidades) {

        // Índice de UPs por código para busca eficiente
        Map<String, UnidadeProdutiva> upPorCodigo = new HashMap<>();
        for (UnidadeProdutiva up : unidades)
            upPorCodigo.put(up.getCodigo(), up);

        List<OcorrenciaIncendio> ocorrencias = new ArrayList<>();
        for (String codigo : CODIGOS_UPS_VALIDACAO) {
            UnidadeProdutiva up = upPorCodigo.get(codigo);
            if (up == null) {
                System.err.println("Aviso: UP com código '" + codigo + "' não encontrada no Excel.");
                continue;
            }
            ocorrencias.add(new OcorrenciaIncendio(
                    up.getId(),
                    "Alta",
                    "Florestal",
                    "Ativo",
                    LocalDateTime.of(2026, 3, 12, 10, 0),
                    up.getLatitude(),
                    up.getLongitude(),
                    up
            ));
        }
        return ocorrencias;
    }
}
