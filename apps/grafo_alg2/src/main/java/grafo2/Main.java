package grafo2;

import main.UnidadeProdutiva;
import main.Rastreadores;
import main.OcorrenciaIncendio;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Classe principal de validação do Network Simplex.
 *
 * Estrutura idêntica ao Main do grafo_alg1 para garantir comparação justa:
 * - Mesmos 3 cenários de carga (10, 30 e 59 ocorrências)
 * - Mesma seed (42), mesmos tipos de recurso, mesmo filtro de distância
 * - Mesmo DBSCAN (raio=5 km, minPts=2) via classes do domínio
 * - 1 grafo unificado por tipo — todos os clusters e todas as UPs
 *   simultaneamente, para que clusters compitam entre UPs e a
 *   prioridade por severidade seja respeitada
 *
 * O custo logístico total é impresso por tipo para permitir comparação
 * direta com o SSP — se ambos são ótimos, os custos devem ser iguais.
 *
 * @author G02
 */
public class Main {

    private static final long     SEED        = 42L;
    private static final String[] SEVERIDADES = {"Alta", "Média", "Baixa"};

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

    private static final String[] TIPOS = {
            "Avião", "Helicóptero",
            "Veículo 4x4", "Veículo 4x2",
            "Veículo Pipa", "Veículo Multi Uso"
    };

    // FAIXAS_DEMANDA[cenario][tipo] = {min, max} — idêntico ao alg1
    private static final int[][][] FAIXAS_DEMANDA = {
            { {8, 10}, {6, 8}, {10, 14}, {12, 16}, {16, 20}, {11, 14} },
            { {2,  3}, {2, 3}, { 3,  5}, { 3,  5}, { 4,  6}, { 3,  5} },
            { {1,  2}, {1, 2}, { 1,  2}, { 1,  2}, { 2,  3}, { 1,  2} }
    };

    private static final double DIST_AEREO     = 600.0;
    private static final double DIST_TERRESTRE = 400.0;

    public static void main(String[] args) {
        try {
            LeitorDados leitor = new LeitorDados();

            List<UnidadeProdutiva> unidades    = leitor.lerUnidadesProdutivas("data/Fazendas_MS_com_ID.xlsx");
            List<Rastreadores>     rastreadores = leitor.lerRastreadores("data/rastreadores.xlsx");

            Map<Long, String>       mapaNomes   = new HashMap<>();
            Map<Long, String>       mapaCodigos = new HashMap<>();
            Map<String, UnidadeProdutiva> upPorCodigo = new HashMap<>();

            for (UnidadeProdutiva up : unidades) {
                mapaCodigos.put(up.getId(), up.getCodigo());
                upPorCodigo.put(up.getCodigo(), up);
            }

            // DBSCAN — idêntico ao alg1 (raio=5 km, minPts=2)
            DBScan dbscan = new DBScan();
            List<Cluster> clusters = dbscan.executar(rastreadores);

            // Mapa de nomes: clusterId → "Cluster N" para comparação com alg1
            for (Cluster c : clusters)
                mapaNomes.put(c.getId(), "Cluster " + c.getId());

            System.out.println("Clusters formados: " + clusters.size());
            for (Cluster c : clusters)
                System.out.printf("  Cluster %2d — %3d rastreador(es) | centroide: (%.4f, %.4f)%n",
                        c.getId(), c.getRastreadores().size(),
                        c.getCentroideLatitude(), c.getCentroideLongitude());

            System.out.printf("%nFiltro: aereo=%.0f km | terrestre=%.0f km%n",
                    DIST_AEREO, DIST_TERRESTRE);

            Map<String, Double> distanciaMaxima = new HashMap<>();
            distanciaMaxima.put("aereo",     DIST_AEREO);
            distanciaMaxima.put("terrestre", DIST_TERRESTRE);

            Map<String, Integer> estoquePorTipo = new LinkedHashMap<>();
            for (String tipo : TIPOS)
                estoquePorTipo.put(tipo, (int) rastreadores.stream()
                        .filter(r -> r.atendeRecurso(tipo)).count());

            System.out.println("\nEstoque por tipo:");
            estoquePorTipo.forEach((t, q) -> System.out.printf("  %-20s: %d%n", t, q));

            String[][]  cenarioUPs    = {UPS_CENARIO_1, UPS_CENARIO_2, UPS_CENARIO_3};
            String[]    nomesCenarios = {
                    "CENARIO 1 — 10 ocorrencias, demanda alta",
                    "CENARIO 2 — 30 ocorrencias, demanda media",
                    "CENARIO 3 — 60 ocorrencias, demanda baixa (stress)"
            };

            ConstrutorGrafo construtor = new ConstrutorGrafo();

            for (int c = 0; c < 3; c++) {
                System.out.println("\n" + "=".repeat(90));
                System.out.println("  " + nomesCenarios[c]);
                System.out.println("=".repeat(90));

                Random random = new Random(SEED);
                List<OcorrenciaIncendio> ocorrencias = gerarOcorrencias(
                        cenarioUPs[c], upPorCodigo, random);

                if (ocorrencias.isEmpty()) {
                    System.out.println("  Nenhuma UP encontrada."); continue;
                }
                System.out.println("  Ocorrencias: " + ocorrencias.size());

                // Ordena por severidade — idêntico ao alg1
                ocorrencias.sort(Comparator.comparingInt(oc -> {
                    switch (oc.getSeveridade()) {
                        case "Alta":  return 0;
                        case "Média": return 1;
                        default:      return 2;
                    }
                }));

                // Gera demandas com mesma seed do alg1
                Map<String, Map<Long, Integer>> demandasPorTipo = new LinkedHashMap<>();
                for (int t = 0; t < TIPOS.length; t++) {
                    int min = FAIXAS_DEMANDA[c][t][0], max = FAIXAS_DEMANDA[c][t][1];
                    Map<Long, Integer> demandas = new LinkedHashMap<>();
                    for (OcorrenciaIncendio oc : ocorrencias)
                        demandas.put(oc.getId(), min + random.nextInt(max - min + 1));
                    demandasPorTipo.put(TIPOS[t], demandas);
                }

                long inicioTotal = System.currentTimeMillis();

                System.out.printf("%n  %-20s | %-8s | %-8s | %-10s | %-4s | %-7s | %-6s | %-12s | %s%n",
                        "Recurso", "Estoque", "Alocado", "Demanda",
                        "OK", "PARCIAL", "ALERTA", "Custo total", "Tempo");
                System.out.println("  " + "-".repeat(90));

                for (Map.Entry<String, Map<Long, Integer>> entrada : demandasPorTipo.entrySet()) {
                    String             tipo    = entrada.getKey();
                    Map<Long, Integer> demandas = entrada.getValue();

                    // Define demandas nas ocorrências
                    for (OcorrenciaIncendio oc : ocorrencias) {
                        oc.getRecursosNecessarios().clear();
                        oc.adicionarRecurso(tipo, demandas.get(oc.getId()));
                    }

                    // Reseta disponibilidade dos rastreadores
                    for (Cluster cl : clusters)
                        cl.getRastreadores().forEach(r -> { if (!r.isDisponivel()) r.liberar(); });

                    int  totalDemanda = demandas.values().stream().mapToInt(Integer::intValue).sum();
                    long inicio       = System.currentTimeMillis();

                    // Constrói grafo unificado — todos os clusters e todas as UPs
                    Grafo grafo = construtor.construirGrafoIndividual(
                            clusters, ocorrencias, tipo, distanciaMaxima);

                    // Executa Network Simplex
                    NetworkSimplex ns = new NetworkSimplex(grafo);
                    ResultadoNetworkSimplex resNS = ns.resolver();

                    long tempo = System.currentTimeMillis() - inicio;

                    // Monta ResultadoAlocacao no mesmo formato do alg1
                    ResultadoAlocacao resultado = new ResultadoAlocacao();

                    // Registra demandas originais
                    for (OcorrenciaIncendio oc : ocorrencias)
                        resultado.registrarDemandaOriginal(oc.getId(), demandas.get(oc.getId()));

                    // Preenche alocações a partir do resultado do NS
                    // O nó de origem tem ID do cluster — registra por clusterId
                    for (Map.Entry<Long, Map<Long, Integer>> eCluster : resNS.getAlocacao().entrySet()) {
                        long clusterId = eCluster.getKey();

                        // Encontra o cluster pelo ID
                        Cluster cluster = clusters.stream()
                                .filter(cl -> cl.getId() == clusterId)
                                .findFirst().orElse(null);
                        if (cluster == null) continue;

                        for (Map.Entry<Long, Integer> eUP : eCluster.getValue().entrySet()) {
                            long upId = eUP.getKey();
                            int  qtd  = eUP.getValue();
                            if (qtd <= 0) continue;

                            // Distância do centroide do cluster à UP
                            OcorrenciaIncendio ocUP = ocorrencias.stream()
                                    .filter(oc -> oc.getId() == upId)
                                    .findFirst().orElse(null);
                            if (ocUP == null) continue;

                            double dist = calcularHaversine(
                                    cluster.getCentroideLatitude(),
                                    cluster.getCentroideLongitude(),
                                    ocUP.getLatitude(), ocUP.getLongitude()
                            );

                            // Registra por clusterId — mesmo padrão do alg1
                            resultado.adicionarAlocacao(clusterId, upId, qtd);
                            resultado.registrarDistancia(clusterId, upId, dist);

                            // Marca rastreadores alocados internamente no cluster
                            int marcados = 0;
                            for (Rastreadores r : cluster.getRastreadores()) {
                                if (marcados >= qtd) break;
                                if (r.isDisponivel() && r.atendeRecurso(tipo)) {
                                    r.alocar(); marcados++;
                                }
                            }
                        }
                    }

                    // Registra demandas não atendidas
                    if (resNS.getDeficit() > 0 || resNS.getStatus() == ResultadoNetworkSimplex.Status.INFACTIVEL) {
                        for (OcorrenciaIncendio oc : ocorrencias) {
                            int alocado = resultado.getAlocacoes().values().stream()
                                    .mapToInt(m -> m.getOrDefault(oc.getId(), 0)).sum();
                            int demanda = demandas.get(oc.getId());
                            if (alocado < demanda)
                                resultado.registrarDemandaNaoAtendida(oc.getId(), demanda - alocado);
                        }
                    }

                    int ok      = resultado.getUPsAtendidas().size();
                    int parcial = resultado.getUPsParcialmenteAtendidas().size();
                    int alerta  = resultado.getUPsNaoAtendidas().size();
                    int alocado = resultado.getAlocacoes().values().stream()
                            .flatMap(m -> m.values().stream()).mapToInt(Integer::intValue).sum();

                    System.out.printf("  %-20s | %-8d | %-8d | %-10d | %-4d | %-7d | %-6d | %-12.2f | %d ms%n",
                            tipo, estoquePorTipo.get(tipo), alocado,
                            totalDemanda, ok, parcial, alerta,
                            resNS.getCustoTotal(), tempo);

                    // Detalhe de alocações apenas no cenário 1
                    if (c == 0)
                        imprimirAlocacoes(resultado, tipo, mapaNomes, mapaCodigos);

                    imprimirStatus(resultado, tipo, mapaCodigos);
                }

                System.out.printf("%n  Tempo total: %d ms%n",
                        System.currentTimeMillis() - inicioTotal);
            }

        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // Impressão
    // -------------------------------------------------------------------------

    private static void imprimirAlocacoes(
            ResultadoAlocacao resultado, String tipo,
            Map<Long, String> mapaNomes, Map<Long, String> mapaCodigos) {

        System.out.println("\n  Alocacoes — " + tipo + ":");
        List<String> linhas = new ArrayList<>();
        for (var eR : resultado.getAlocacoes().entrySet()) {
            String nomeR = mapaNomes.getOrDefault(eR.getKey(), "#" + eR.getKey());
            for (var eUP : eR.getValue().entrySet()) {
                String codUP = mapaCodigos.getOrDefault(eUP.getKey(), "#" + eUP.getKey());
                linhas.add(String.format("    %-20s -> %-8s | Qtd: %d",
                        nomeR, codUP, eUP.getValue()));
            }
        }
        Collections.sort(linhas);
        linhas.forEach(System.out::println);
        System.out.println();
    }

    private static void imprimirStatus(
            ResultadoAlocacao resultado, String tipo,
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
                    + mapaCodigos.getOrDefault(id, "#" + id) + " | faltaram: "
                    + resultado.getDemandasNaoAtendidas().getOrDefault(id, 0)));
        }
        if (!alerta.isEmpty()) {
            System.out.println("  [ALERTA]  " + tipo + " (" + alerta.size() + "):");
            alerta.forEach(id -> System.out.println("    "
                    + mapaCodigos.getOrDefault(id, "#" + id)));
        }
    }

    // -------------------------------------------------------------------------
    // Auxiliares
    // -------------------------------------------------------------------------

    private static List<OcorrenciaIncendio> gerarOcorrencias(
            String[] codigos, Map<String, UnidadeProdutiva> upPorCodigo, Random random) {

        List<OcorrenciaIncendio> lista = new ArrayList<>();
        int naoEncontradas = 0;
        for (String codigo : codigos) {
            UnidadeProdutiva up = upPorCodigo.get(codigo);
            if (up == null) { naoEncontradas++; continue; }
            lista.add(new OcorrenciaIncendio(
                    up.getId(), SEVERIDADES[random.nextInt(SEVERIDADES.length)],
                    "Florestal", "Ativo",
                    LocalDateTime.of(2026, 3, 19, 10, 0),
                    up.getLatitude(), up.getLongitude(), up));
        }
        if (naoEncontradas > 0)
            System.out.println("  Aviso: " + naoEncontradas + " UP(s) nao encontradas e ignoradas.");
        return lista;
    }

    private static double calcularHaversine(double lat1, double lon1,
                                            double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
