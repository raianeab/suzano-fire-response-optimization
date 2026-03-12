package grafo;

import main.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Classe principal responsável por iniciar e coordenar a execução
 * do sistema de alocação de recursos para combate a incêndios.
 *
 * <p>O programa realiza a leitura de dados logísticos a partir de
 * planilhas Excel, constrói grafos representando possíveis alocações
 * de recursos e executa um algoritmo de otimização para determinar
 * a melhor distribuição de recursos para cada ocorrência.</p>
 *
 * <p>Fluxo geral de execução do sistema:</p>
 *
 * <ol>
 *   <li>Leitura dos dados de entrada (unidades produtivas e rastreadores).</li>
 *   <li>Criação de estruturas auxiliares para geração de relatórios.</li>
 *   <li>Criação de ocorrências de incêndio com demanda de recursos.</li>
 *   <li>Construção de grafos logísticos representando as possíveis alocações.</li>
 *   <li>Execução do algoritmo de otimização (SSP - Successive Shortest Path).</li>
 *   <li>Geração e impressão de relatórios com os recursos alocados.</li>
 * </ol>
 *
 * <p>A arquitetura geral segue o fluxo:</p>
 *
 * <pre>
 * Excel → Objetos de Domínio → Construção do Grafo → Algoritmo de Alocação → Relatório
 * </pre>
 *
 * @author
 * Equipe de desenvolvimento
 */
public class Main {

    /**
     * Método principal que inicia a execução da aplicação.
     *
     * <p>O método executa todo o fluxo do sistema:</p>
     *
     * <ul>
     *   <li>Carrega dados de unidades produtivas e rastreadores.</li>
     *   <li>Cria mapas auxiliares para facilitar a geração de relatórios.</li>
     *   <li>Define os tipos de recursos que serão processados.</li>
     *   <li>Cria ocorrências de incêndio com demandas de recursos.</li>
     *   <li>Constrói grafos logísticos para cada tipo de recurso.</li>
     *   <li>Executa o algoritmo SSP para determinar a alocação ótima.</li>
     *   <li>Imprime o relatório de alocação com identificação nominal dos recursos.</li>
     * </ul>
     *
     * <p>Cada tipo de recurso (avião, veículos, etc.) é processado de forma
     * independente, permitindo simular diferentes cenários logísticos.</p>
     *
     * @param args argumentos de linha de comando (não utilizados nesta aplicação)
     */
    public static void main(String[] args) {

        try {

            // Responsável pela leitura dos dados a partir das planilhas Excel
            LeitorDados leitor = new LeitorDados();

            /**
             * 1. Carregamento dos dados do Excel
             *
             * São carregadas duas entidades principais do domínio:
             * - Unidades produtivas (locais onde podem ocorrer incêndios)
             * - Rastreadores (recursos disponíveis para alocação)
             */
            List<UnidadeProdutiva> unidades =
                    leitor.lerUnidadesProdutivas("data/Fazendas_MS_com_ID.xlsx");

            List<Rastreadores> rastreadores =
                    leitor.lerRastreadores("data/rastreadores.xlsx");

            /**
             * 2. Criação de mapas auxiliares
             *
             * Esses mapas permitem associar IDs aos nomes reais
             * durante a geração dos relatórios de alocação.
             */
            Map<Long, String> mapaNomesRastreadores = new HashMap<>();

            for (Rastreadores r : rastreadores) {
                mapaNomesRastreadores.put(r.getId(), r.getNome());
            }

            Map<Long, String> mapaNomesUPs = new HashMap<>();

            for (UnidadeProdutiva up : unidades) {
                mapaNomesUPs.put(up.getId(), "UP: " + up.getCodigo());
            }

            /**
             * 3. Tipos de recursos que serão processados
             *
             * Cada tipo será analisado separadamente pelo algoritmo
             * de alocação.
             */
            String[] tiposParaProcessar = {
                    "Avião",
                    "Veículo 4x4",
                    "Veículo 4x2"
            };

            // Responsável pela construção dos grafos logísticos
            ConstrutorGrafo construtor = new ConstrutorGrafo();

            long inicioTotal = System.currentTimeMillis();

            /**
             * Loop principal que executa a alocação para cada tipo de recurso.
             */
            for (String tipo : tiposParaProcessar) {

                List<OcorrenciaIncendio> ocorrenciasDestaRodada = new ArrayList<>();

                /**
                 * 4. Criação de uma ocorrência de incêndio de exemplo
                 *
                 * A ocorrência é associada a uma unidade produtiva e recebe
                 * uma demanda de recursos do tipo atualmente processado.
                 */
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

                /**
                 * 5. Construção do grafo logístico
                 *
                 * O grafo representa:
                 * - nós de origem (recursos disponíveis)
                 * - nós de destino (ocorrências de incêndio)
                 * - arestas representando possíveis alocações
                 */
                List<Grafo> grafos =
                        construtor.construirGrafos(rastreadores, ocorrenciasDestaRodada);

                if (grafos != null && !grafos.isEmpty()) {

                    // Instância do algoritmo SSP (Successive Shortest Path)
                    SSP ssp = new SSP();

                    /**
                     * 6. Execução do algoritmo de otimização
                     *
                     * O algoritmo calcula a melhor alocação considerando
                     * custos logísticos e restrições de capacidade.
                     */
                    ResultadoAlocacao resultado =
                            ssp.executar(grafos.get(0));

                    /**
                     * 7. Impressão do relatório de alocação
                     *
                     * O relatório apresenta quais recursos foram
                     * alocados para cada ocorrência.
                     */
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

            System.out.println(
                "\nTempo total de execução: " +
                (fimTotal - inicioTotal) + " ms"
            );

        } catch (Exception e) {

            /**
             * Tratamento de erros da aplicação.
             *
             * Caso ocorra alguma exceção durante a execução,
             * a mensagem e o stack trace são exibidos no console.
             */
            System.err.println("Erro na execução: " + e.getMessage());

            e.printStackTrace();
        }
    }
}