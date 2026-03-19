package grafo2;

import main.OcorrenciaIncendio;
import main.Rastreadores;
import main.UnidadeProdutiva;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ponto de entrada do algoritmo Network Simplex para alocação de recursos
 * de combate a incêndios (parceiro Suzano).
 *
 * Fluxo: Excel → Objetos de Domínio → Construção do Grafo → Network Simplex → Relatório
 *
 * As ocorrências utilizadas na validação são fixas e reprodutíveis —
 * qualquer execução com os mesmos arquivos de entrada produz o mesmo resultado.
 *
 * @author G02
 * @version 1.0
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

            // Caminho base relativo ao diretório de execução do projeto
            String basePath = System.getProperty("user.dir") + "/data/";

            // 1. Leitura dos dados do Excel
            List<UnidadeProdutiva> unidades = leitor.lerUnidadesProdutivas(basePath + "Fazendas_MS_com_ID.xlsx");

            // 2. Mapas auxiliares para o relatório (ID → Nome legível)
            Map<Long, String> mapaNomesRastreadores = new HashMap<>();
            Map<Long, String> mapaNomesUPs = new HashMap<>();

            List<Rastreadores> rastreatoresRef = leitor.lerRastreadores(basePath + "rastreadores.xlsx");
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
                List<Rastreadores> rastreadores = leitor.lerRastreadores(basePath + "rastreadores.xlsx");

                int qtdNecessaria;
                if (tipo.equals("Avião")) {
                    qtdNecessaria = 5;
                } else if (tipo.equals("Veículo 4x4")) {
                    qtdNecessaria = 10;
                } else {
                    qtdNecessaria = 8;
                }

                // Define a demanda do tipo atual nas ocorrências
                for (OcorrenciaIncendio oc : ocorrencias)
                    oc.adicionarRecurso(tipo, qtdNecessaria);

                System.out.println("\n--- Iniciando Alocação: " + tipo +
                        " (demanda por UP: " + qtdNecessaria + ") ---");
                long inicioCiclo = System.currentTimeMillis();

                // 4. Constrói o grafo para o tipo atual
                Grafo grafo = construtor.construirGrafo(rastreadores, ocorrencias, tipo);

                // 5. Execução do Network Simplex — minimiza custo logístico total
                NetworkSimplex ns = new NetworkSimplex(grafo);
                ResultadoNetworkSimplex resultado = ns.resolver();

                // 6. Relatório com nomes legíveis
                resultado.imprimirComNomes(tipo, mapaNomesRastreadores, mapaNomesUPs);

                long fimCiclo = System.currentTimeMillis();
                System.out.println("Tempo de execução (" + tipo + "): " +
                        (fimCiclo - inicioCiclo) + " ms");
            }

            long fimTotal = System.currentTimeMillis();
            System.out.println("\nTempo total de execução: " + (fimTotal - inicioTotal) + " ms");

        } catch (Exception e) {
            System.err.println("Erro na execução: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // =========================================================================
    // Geração de ocorrências fixas
    // =========================================================================

    /**
     * Gera ocorrências fixas a partir de códigos de UP pré-definidos.
     * Garante reprodutibilidade — o mesmo conjunto de ocorrências é usado
     * em toda execução, permitindo validação e comparação com o SSP (grafo_alg1).
     *
     * @param unidades lista de unidades produtivas lidas do Excel
     * @return lista de ocorrências fixas para validação
     */
    private static List<OcorrenciaIncendio> gerarOcorrenciasFixas(List<UnidadeProdutiva> unidades) {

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