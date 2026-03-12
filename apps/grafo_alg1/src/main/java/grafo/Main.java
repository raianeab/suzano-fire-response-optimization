package grafo;
import main.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Classe principal da aplicação responsável por executar o processo
 * completo de alocação de recursos para ocorrências de incêndio.
 *
 * O fluxo de execução consiste em:
 *
 * 1. Leitura dos dados de entrada a partir de planilhas Excel
 *    (unidades produtivas e rastreadores).
 * 2. Construção de mapas auxiliares para geração de relatórios.
 * 3. Criação de ocorrências de incêndio com demandas de recursos.
 * 4. Construção de grafos logísticos representando possíveis alocações.
 * 5. Execução do algoritmo de otimização (SSP).
 * 6. Impressão de relatórios com os recursos alocados.
 *
 * A estrutura geral do sistema segue o modelo:
 *
 * Excel → Objetos de Domínio → Construção do Grafo → Algoritmo de Alocação → Relatório
 */
public class Main {

    /**
     * Método principal que inicia a execução da aplicação.
     *
     * O método realiza a leitura dos dados, constrói grafos para
     * diferentes tipos de recursos e executa o algoritmo de
     * alocação para cada cenário.
     *
     * @param args argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {

        try {

            LeitorDados leitor = new LeitorDados();

            // 1. Carregamento dos dados do Excel
            List<UnidadeProdutiva> unidades =
                    leitor.lerUnidadesProdutivas("data/Fazendas_MS_com_ID.xlsx");

            List<Rastreadores> rastreadores =
                    leitor.lerRastreadores("data/rastreadores.xlsx");

            // 2. Mapas auxiliares para geração de relatórios
            Map<Long, String> mapaNomesRastreadores = new HashMap<>();

            for (Rastreadores r : rastreadores) {
                mapaNomesRastreadores.put(r.getId(), r.getNome());
            }
            Map<Long, String> mapaNomesUPs = new HashMap<>();

            for (UnidadeProdutiva up : unidades) {
                mapaNomesUPs.put(up.getId(), "UP: " + up.getCodigo());
            }
            // 3. Tipos de recursos que serão processados
            String[] tiposParaProcessar = {
                    "Avião",
                    "Veículo 4x4",
                    "Veículo 4x2"
            };

            ConstrutorGrafo construtor = new ConstrutorGrafo();

            long inicioTotal = System.currentTimeMillis();

            for (String tipo : tiposParaProcessar) {

                List<OcorrenciaIncendio> ocorrenciasDestaRodada = new ArrayList<>();

                // Criação de uma ocorrência de exemplo
                if (!unidades.isEmpty()) {

                    UnidadeProdutiva up = unidades.get(200);

                    OcorrenciaIncendio oc = new OcorrenciaIncendio(
                            up.getId(),
                            "Alta",
                            "Subterrâneo",
                            "Ativo",
                            LocalDateTime.now(),
                            up.getLatitude(),
                            up.getLongitude(),
                            up
                    );

                    int qtdNecessaria = tipo.equals("Veículo 4x4") ? 2 : 1;

                    oc.adicionarRecurso(tipo, qtdNecessaria);

                    ocorrenciasDestaRodada.add(oc);
                }

                System.out.println("\n--- Iniciando Alocação: " + tipo + " ---");
                //long inicioCiclo = System.currentTimeMillis();

                // 4. Construção do grafo logístico
                List<Grafo> grafos =
                        construtor.construirGrafos(rastreadores, ocorrenciasDestaRodada);

                if (grafos != null && !grafos.isEmpty()) {

                    SSP ssp = new SSP();

                    // Executa o algoritmo no grafo do recurso atual
                    ResultadoAlocacao resultado =
                            ssp.executar(grafos.get(0));

                    // 5. Impressão do relatório de alocação
                    resultado.imprimirComNomes(
                            tipo,
                            mapaNomesRastreadores,
                            mapaNomesUPs
                    );

                } else {

                    System.out.println(
                        "Aviso: Nenhum grafo gerado para " + tipo +
                        ". Verifique o estoque no Excel."
                    );
                }
            }
            long fimTotal = System.currentTimeMillis();
            System.out.println("\nTempo total de execução: " + (fimTotal - inicioTotal) + " ms");
        } catch (Exception e) {

            System.err.println("Erro na execução: " + e.getMessage());

            e.printStackTrace();
        }
    }
}

