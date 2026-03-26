package grafo;

import main.UnidadeProdutiva;
import main.Rastreadores;
import main.OcorrenciaIncendio;
import java.time.LocalDateTime;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Classe principal de validação do sistema de alocação de recursos.
 *
 * Executa três cenários de carga para permitir comparação de desempenho
 * entre algoritmos (SSP vs Network Simplex):
 *
 * - Cenário 1: 10 ocorrências — demanda alta por UP, escassez moderada
 * - Cenário 2: 30 ocorrências — demanda média por UP, escassez elevada
 * - Cenário 3: 60 ocorrências — demanda baixa por UP, escassez severa com ALERTAs
 *
 * Tipos de recurso considerados:
 * - Avião, Helicóptero (grupo aéreo — raio 600 km)
 * - Veículo 4x4, Veículo 4x2, Veículo Pipa, Veículo Multi Uso (terrestre — raio 400 km)
 *
 * Os valores de demanda e raio são configurados como constantes
 * e devem ser substituídos por parâmetros da requisição em produção.
 *
 * @author G02
 */
public class Main {

    private static final long SEED = 42L;
    private static final String[] SEVERIDADES = {"Alta", "Média", "Baixa"};

    // -----------------------------------------------------------------------
    // UPs fixas por cenário — subsets reproduzíveis do xlsx do parceiro
    // -----------------------------------------------------------------------
    private static final String[] UPS_CENARIO_1 = {
            "C1CH", "T1CE", "T2AC", "T3BB", "T3BH",
            "T6A1", "T6CN", "T6CV", "T8BC", "T8BI"
    };

    private static final String[] UPS_CENARIO_2 = {
            "C1CH", "C1CJ", "C1CK", "C1EL", "C1EM",
            "T1CE", "T1CF", "T1CG", "T1CH", "T1CI",
            "T2AC", "T2AD", "T2AE", "T2AF", "T2AG",
            "T3BB", "T3BC", "T3BD", "T3BE", "T3BF",
            "T3BH", "T3BI", "T3BJ", "T6A1", "T6A2",
            "T6CN", "T6CV", "T8BC", "T8BI", "T8BJ"
    };

    private static final String[] UPS_CENARIO_3 = {
            "C1CH", "C1CJ", "C1CK", "C1EL", "C1EM", "C1EN", "C1EO", "C1EP",
            "T1CE", "T1CF", "T1CG", "T1CH", "T1CI", "T1CJ", "T1CK", "T1CL",
            "T2AC", "T2AD", "T2AE", "T2AF", "T2AG", "T2AH", "T2AI", "T2AJ",
            "T3BB", "T3BC", "T3BD", "T3BE", "T3BF", "T3BG", "T3BH", "T3BI",
            "T6A1", "T6A2", "T6A3", "T6A4", "T6A5", "T6A6", "T6A7", "T6A8",
            "T6CN", "T6CO", "T6CP", "T6CQ", "T6CV", "T6CW", "T6CX", "T6CY",
            "T8BC", "T8BD", "T8BE", "T8BF", "T8BI", "T8BJ", "T8BK", "T8BL",
            "T6A9", "T6B1", "T6B2", "T6B3"
    };

    // -----------------------------------------------------------------------
    // Tipos de recurso e faixas de demanda [min, max] por cenário
    //
    // Estoque disponível (dentro do raio configurado):
    //   Avião: 66 | Helicóptero: 50
    //   Veículo 4x4: 88 | Veículo 4x2: 101
    //   Veículo Pipa: 137 | Veículo Multi Uso: 99
    //
    // Cenário 1 (10 UPs) — demanda alta, escassez moderada
    //   Avião: 8-10/UP (total 80-100 vs estoque 66) → PARCIAL esperado
    // Cenário 2 (30 UPs) — demanda média, escassez elevada
    //   Avião: 2-3/UP (total 60-90 vs estoque 66) → mix OK/PARCIAL/ALERTA
    // Cenário 3 (60 UPs) — demanda baixa, escassez severa
    //   Avião: 1-2/UP (total 60-120 vs estoque 66) → ALERTA esperado
    // -----------------------------------------------------------------------
    private static final String[] TIPOS = {
            "Avião", "Helicóptero",
            "Veículo 4x4", "Veículo 4x2",
            "Veículo Pipa", "Veículo Multi Uso"
    };

    // FAIXAS_DEMANDA[cenario][tipo] = {min, max}
    private static final int[][][] FAIXAS_DEMANDA = {
            // Cenário 1 — demanda alta por UP
            { {8, 10}, {6, 8}, {10, 14}, {12, 16}, {16, 20}, {11, 14} },
            // Cenário 2 — demanda média por UP
            { {2,  3}, {2, 3}, { 3,  5}, { 3,  5}, { 4,  6}, { 3,  5} },
            // Cenário 3 — demanda baixa por UP (força ALERTAs)
            { {1,  2}, {1, 2}, { 1,  2}, { 1,  2}, { 2,  3}, { 1,  2} }
    };

    // -----------------------------------------------------------------------
    // Filtro de distância máxima — configurado pelo front-end
    // -----------------------------------------------------------------------
    private static final double DIST_AEREO     = 600.0;
    private static final double DIST_TERRESTRE = 400.0;

    public static void main(String[] args) {
        try {
            LeitorDados leitor = new LeitorDados();

<<<<<<< HEAD
            List<UnidadeProdutiva> unidades = leitor.lerUnidadesProdutivas(
                    "data/Fazendas_MS_com_ID.xlsx");
            List<Rastreadores> rastreadores = leitor.lerRastreadores(
                    "data/rastreadores.xlsx");
=======
            // 1. Leitura dos dados do Excel
            String fazendasPath = resolverArquivoDados(
                    "Fazendas_MS_com_ID.xlsx",
                    "data/Fazendas_MS_com_ID.xlsx",
                    "apps/grafo_alg1/data/Fazendas_MS_com_ID.xlsx",
                    "apps/grafo_alg2/data/Fazendas_MS_com_ID.xlsx"
            );
            String rastreadoresPath = resolverArquivoDados(
                    "rastreadores.xlsx",
                    "data/rastreadores.xlsx",
                    "apps/grafo_alg1/data/rastreadores.xlsx",
                    "apps/grafo_alg2/data/rastreadores.xlsx"
            );

            List<UnidadeProdutiva> unidades = leitor.lerUnidadesProdutivas(fazendasPath);
>>>>>>> 8307ea32a769a3b56dc7e973556a2674844127b3

            Map<Long, String> mapaNomes   = new HashMap<>();
            Map<Long, String> mapaCodigos = new HashMap<>();
            Map<Long, UnidadeProdutiva> upPorId    = new HashMap<>();
            Map<String, UnidadeProdutiva> upPorCodigo = new HashMap<>();

<<<<<<< HEAD
            for (Rastreadores r : rastreadores)
                mapaNomes.put(r.getId(), r.getNome());
            for (UnidadeProdutiva up : unidades) {
                mapaCodigos.put(up.getId(), up.getCodigo());
                upPorId.put(up.getId(), up);
                upPorCodigo.put(up.getCodigo(), up);
=======
            List<Rastreadores> rastreatoresRef = leitor.lerRastreadores(rastreadoresPath);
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
                List<Rastreadores> rastreadores = leitor.lerRastreadores(rastreadoresPath);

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

                System.out.println("\n--- Iniciando Alocação: " + tipo + " (demanda por UP: " + qtdNecessaria + ") ---");
                long inicioCiclo = System.currentTimeMillis();

                // 4. Constrói o grafo diretamente para o tipo atual —
                // evita o problema de grafos.get(0) retornar o grafo de outro tipo
                // quando as ocorrências acumulam múltiplos tipos de recurso
                Grafo grafo = construtor.construirGrafoIndividual(rastreadores, ocorrencias, tipo);

                // 5. Execução do SSP — minimiza custo logístico total
                SSP ssp = new SSP();
                ResultadoAlocacao resultado = ssp.executar(grafo, rastreadores, tipo);

                // 6. Relatório com nomes legíveis
                resultado.imprimirComNomes(tipo, mapaNomesRastreadores, mapaNomesUPs);

                long fimCiclo = System.currentTimeMillis();
                System.out.println("Tempo de execução (" + tipo + "): " + (fimCiclo - inicioCiclo) + " ms");
>>>>>>> 8307ea32a769a3b56dc7e973556a2674844127b3
            }

            // DBSCAN — executado uma única vez para todos os cenários
            DBScan dbscan = new DBScan();
            List<Cluster> clusters = dbscan.executar(rastreadores);

            System.out.println("Clusters formados: " + clusters.size());
            for (Cluster c : clusters)
                System.out.printf("  Cluster %2d — %3d rastreador(es) | centroide: (%.4f, %.4f)%n",
                        c.getId(), c.getRastreadores().size(),
                        c.getCentroideLatitude(), c.getCentroideLongitude());

            System.out.printf("%nFiltro de distancia: aereo=%.0f km | terrestre=%.0f km%n",
                    DIST_AEREO, DIST_TERRESTRE);

            Map<String, Double> distanciaMaxima = new HashMap<>();
            distanciaMaxima.put("aereo",     DIST_AEREO);
            distanciaMaxima.put("terrestre", DIST_TERRESTRE);

            // Estoque por tipo (total no xlsx, sem considerar raio)
            Map<String, Integer> estoquePorTipo = new LinkedHashMap<>();
            for (String tipo : TIPOS) {
                int total = (int) rastreadores.stream()
                        .filter(r -> r.atendeRecurso(tipo)).count();
                estoquePorTipo.put(tipo, total);
            }

            System.out.println("\nEstoque por tipo de recurso:");
            estoquePorTipo.forEach((tipo, qtd) ->
                    System.out.printf("  %-20s: %d%n", tipo, qtd));

            String[][] cenarioUPs = {UPS_CENARIO_1, UPS_CENARIO_2, UPS_CENARIO_3};
            String[] nomesCenarios = {
                    "CENARIO 1 — 10 ocorrencias, demanda alta",
                    "CENARIO 2 — 30 ocorrencias, demanda media",
                    "CENARIO 3 — 60 ocorrencias, demanda baixa (stress)"
            };

            for (int c = 0; c < 3; c++) {
                System.out.println("\n" + "=".repeat(90));
                System.out.println("  " + nomesCenarios[c]);
                System.out.println("=".repeat(90));

                Random random = new Random(SEED);
                List<OcorrenciaIncendio> ocorrencias = gerarOcorrencias(
                        cenarioUPs[c], upPorCodigo, random);

                if (ocorrencias.isEmpty()) {
                    System.out.println("  Nenhuma UP encontrada para este cenario.");
                    continue;
                }

                System.out.println("  Ocorrencias geradas: " + ocorrencias.size());

                // Ordena por severidade
                ocorrencias.sort(Comparator.comparingInt(oc -> {
                    switch (oc.getSeveridade()) {
                        case "Alta":  return 0;
                        case "Média": return 1;
                        case "Baixa": return 2;
                        default:      return 3;
                    }
                }));

                // Gera demandas com seed fixa
                Map<String, Map<Long, Integer>> demandasPorTipo = new LinkedHashMap<>();
                for (int t = 0; t < TIPOS.length; t++) {
                    int min = FAIXAS_DEMANDA[c][t][0];
                    int max = FAIXAS_DEMANDA[c][t][1];
                    Map<Long, Integer> demandas = new LinkedHashMap<>();
                    for (OcorrenciaIncendio oc : ocorrencias)
                        demandas.put(oc.getId(), min + random.nextInt(max - min + 1));
                    demandasPorTipo.put(TIPOS[t], demandas);
                }

                ConstrutorGrafo construtor = new ConstrutorGrafo();
                long inicioTotal = System.currentTimeMillis();

                // Cabeçalho da tabela de resumo
                System.out.printf("%n  %-20s | %-8s | %-8s | %-10s | %-4s | %-7s | %-6s | %s%n",
                        "Recurso", "Estoque", "Alocado", "Demanda", "OK", "PARCIAL", "ALERTA", "Tempo");
                System.out.println("  " + "-".repeat(78));

                for (Map.Entry<String, Map<Long, Integer>> entrada : demandasPorTipo.entrySet()) {
                    String tipo = entrada.getKey();
                    Map<Long, Integer> demandas = entrada.getValue();

                    // Reseta demandas nas ocorrências
                    for (OcorrenciaIncendio oc : ocorrencias) {
                        oc.getRecursosNecessarios().clear();
                        oc.adicionarRecurso(tipo, demandas.get(oc.getId()));
                    }

                    // Reseta disponibilidade dos rastreadores para este tipo
                    for (Cluster cl : clusters)
                        cl.getRastreadores().forEach(r -> { if (!r.isDisponivel()) r.liberar(); });

                    int totalDemanda = demandas.values().stream().mapToInt(Integer::intValue).sum();
                    long inicio = System.currentTimeMillis();

                    Grafo grafo = construtor.construirGrafoIndividual(
                            clusters, ocorrencias, tipo, distanciaMaxima);
                    SSP ssp = new SSP();
                    ResultadoAlocacao resultado = ssp.executar(grafo, clusters, tipo);

                    long tempo = System.currentTimeMillis() - inicio;

                    int ok      = resultado.getUPsAtendidas().size();
                    int parcial = resultado.getUPsParcialmenteAtendidas().size();
                    int alerta  = resultado.getUPsNaoAtendidas().size();
                    int alocado = resultado.getAlocacoes().values().stream()
                            .flatMap(m -> m.values().stream())
                            .mapToInt(Integer::intValue).sum();

                    System.out.printf("  %-20s | %-8d | %-8d | %-10d | %-4d | %-7d | %-6d | %d ms%n",
                            tipo, estoquePorTipo.get(tipo), alocado,
                            totalDemanda, ok, parcial, alerta, tempo);

                    // Detalhe de alocações — apenas cenário 1 para não poluir saída
                    if (c == 0)
                        imprimirAlocacoesCompacto(resultado, tipo, mapaNomes, mapaCodigos);

                    // Status por ocorrência
                    imprimirStatus(resultado, tipo, mapaCodigos);
                }

                long fimTotal = System.currentTimeMillis();
                System.out.printf("%n  Tempo total do cenario: %d ms%n",
                        fimTotal - inicioTotal);
            }

        } catch (Exception e) {
            System.err.println("Erro na execucao: " + e.getMessage());
            e.printStackTrace();
        }
    }

<<<<<<< HEAD
    private static void imprimirAlocacoesCompacto(
            ResultadoAlocacao resultado,
            String tipo,
            Map<Long, String> mapaNomes,
            Map<Long, String> mapaCodigos) {
=======
    private static String resolverArquivoDados(String nomeAmigavel, String... candidatosRelativos) {
        for (String rel : candidatosRelativos) {
            Path p = Paths.get(rel).toAbsolutePath().normalize();
            if (Files.exists(p)) return p.toString();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Arquivo de dados não encontrado: ").append(nomeAmigavel).append(System.lineSeparator());
        sb.append("Tentativas:").append(System.lineSeparator());
        for (String rel : candidatosRelativos) {
            sb.append("- ").append(Paths.get(rel).toAbsolutePath().normalize()).append(System.lineSeparator());
        }
        throw new IllegalStateException(sb.toString());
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
>>>>>>> 8307ea32a769a3b56dc7e973556a2674844127b3

        System.out.println("\n  Alocacoes — " + tipo + ":");
        List<String> linhas = new ArrayList<>();
        for (var entradaR : resultado.getAlocacoes().entrySet()) {
            Long rId = entradaR.getKey();
            String nomeR = mapaNomes.getOrDefault(rId, "#" + rId);
            for (var entradaUP : entradaR.getValue().entrySet()) {
                Long upId = entradaUP.getKey();
                String codUP = mapaCodigos.getOrDefault(upId, "#" + upId);
                linhas.add(String.format("    %-20s -> %-8s | Qtd: %d",
                        nomeR, codUP, entradaUP.getValue()));
            }
        }
        Collections.sort(linhas);
        linhas.forEach(System.out::println);
    }

    private static void imprimirStatus(
            ResultadoAlocacao resultado,
            String tipo,
            Map<Long, String> mapaCodigos) {

        List<Long> ok      = resultado.getUPsAtendidas();
        List<Long> parcial = resultado.getUPsParcialmenteAtendidas();
        List<Long> alerta  = resultado.getUPsNaoAtendidas();

        System.out.println();
        if (!ok.isEmpty()) {
            System.out.println("  [OK]      " + tipo + " (" + ok.size() + "):");
            ok.forEach(id -> System.out.println("    " + mapaCodigos.getOrDefault(id, "#" + id)));
        }
        if (!parcial.isEmpty()) {
            System.out.println("  [PARCIAL] " + tipo + " (" + parcial.size() + "):");
            parcial.forEach(id -> System.out.println("    "
                    + mapaCodigos.getOrDefault(id, "#" + id)
                    + " | faltaram: "
                    + resultado.getDemandasNaoAtendidas().getOrDefault(id, 0)));
        }
        if (!alerta.isEmpty()) {
            System.out.println("  [ALERTA]  " + tipo + " (" + alerta.size() + "):");
            alerta.forEach(id -> System.out.println("    "
                    + mapaCodigos.getOrDefault(id, "#" + id)));
        }
    }

    private static List<OcorrenciaIncendio> gerarOcorrencias(
            String[] codigos,
            Map<String, UnidadeProdutiva> upPorCodigo,
            Random random) {

        List<OcorrenciaIncendio> lista = new ArrayList<>();
        int naoEncontradas = 0;
        for (String codigo : codigos) {
            UnidadeProdutiva up = upPorCodigo.get(codigo);
            if (up == null) { naoEncontradas++; continue; }
            String severidade = SEVERIDADES[random.nextInt(SEVERIDADES.length)];
            lista.add(new OcorrenciaIncendio(
                    up.getId(), severidade, "Florestal", "Ativo",
                    LocalDateTime.of(2026, 3, 19, 10, 0),
                    up.getLatitude(), up.getLongitude(), up
            ));
        }
        if (naoEncontradas > 0)
            System.out.println("  Aviso: " + naoEncontradas
                    + " UP(s) nao encontradas no xlsx e ignoradas.");
        return lista;
    }
}
