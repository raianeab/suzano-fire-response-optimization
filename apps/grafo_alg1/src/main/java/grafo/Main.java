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
 * Fluxo:
 * 1. Leitura dos dados do Excel (UPs e Rastreadores)
 * 2. Clusterização dos rastreadores via DBSCAN (executado uma vez ao iniciar)
 * 3. Geração de ocorrências fixas com severidades e demandas reprodutíveis
 * 4. Ordenação das ocorrências por severidade — Alta, Média, Baixa
 * 5. Para cada tipo de recurso:
 *    a. Construção do grafo bipartido (clusters x ocorrências)
 *    b. Execução do SSP — minimiza custo logístico total respeitando prioridade
 *    c. Relatório de alocações com alertas de demanda não atendida
 *    d. Agregações por UP, fazenda, núcleo e estado
 *
 * @author G02
 */
public class Main {

    private static final String[] CODIGOS_UPS_VALIDACAO = {
            "C1CH", "T1CE", "T2AC", "T3BB", "T3BH", "T6A1", "T6CN", "T6CV", "T8BC", "T8BI"
    };

    private static final long SEED = 42L;
    private static final String[] SEVERIDADES = {"Alta", "Média", "Baixa"};

    public static void main(String[] args) {
        try {
            LeitorDados leitor = new LeitorDados();

            // 1. Leitura dos dados do Excel
            List<UnidadeProdutiva> unidades = leitor.lerUnidadesProdutivas("data/Fazendas_MS_com_ID.xlsx");
            List<Rastreadores> rastreadores = leitor.lerRastreadores("data/rastreadores.xlsx");

            // 2. Mapas auxiliares para o relatório e agregações
            Map<Long, String> mapaNomesRastreadores = new HashMap<>();
            Map<Long, String> mapaNomesUPs = new HashMap<>();
            Map<Long, UnidadeProdutiva> upPorId = new HashMap<>();

            for (Rastreadores r : rastreadores)
                mapaNomesRastreadores.put(r.getId(), r.getNome());

            for (UnidadeProdutiva up : unidades) {
                mapaNomesUPs.put(up.getId(), "UP: " + up.getCodigo());
                upPorId.put(up.getId(), up);
            }

            // 3. Clusterização dos rastreadores via DBSCAN
            DBScan dbscan = new DBScan();
            List<Cluster> clusters = dbscan.executar(rastreadores);

            System.out.println("Clusters formados: " + clusters.size());
            for (Cluster c : clusters) {
                System.out.println("  Cluster " + c.getId()
                        + " — " + c.getRastreadores().size() + " rastreador(es)"
                        + " | centroide: (" + String.format("%.4f", c.getCentroideLatitude())
                        + ", " + String.format("%.4f", c.getCentroideLongitude()) + ")");
            }

            // 4. Ocorrências fixas com severidades aleatórias reprodutíveis
            Random random = new Random(SEED);
            List<OcorrenciaIncendio> ocorrencias = gerarOcorrenciasFixas(unidades, random);

            System.out.println("\nOcorrencias e severidades:");
            for (OcorrenciaIncendio oc : ocorrencias)
                System.out.println("  UP: " + oc.getUnidadeProdutiva().getCodigo()
                        + " | Severidade: " + oc.getSeveridade());

            // 5. Ordena por severidade — Alta primeiro, Média, depois Baixa
            ocorrencias.sort(Comparator.comparingInt(oc -> {
                switch (oc.getSeveridade()) {
                    case "Alta":  return 0;
                    case "Média": return 1;
                    case "Baixa": return 2;
                    default:      return 3;
                }
            }));

            System.out.println("\nOrdem de processamento (por severidade):");
            for (OcorrenciaIncendio oc : ocorrencias)
                System.out.println("  UP: " + oc.getUnidadeProdutiva().getCodigo()
                        + " | Severidade: " + oc.getSeveridade());

            // 6. Demandas aleatórias por ocorrência com seed fixa
            // Faixas elevadas propositalmente para forçar os três cenários:
            // - Avião: demanda 2-3 por UP, estoque total 19 → algumas UPs ficam sem
            // - Veículo 4x4: demanda 5-8 por UP, estoque total 44 → atendimento parcial
            // - Veículo 4x2: demanda 5-9 por UP, estoque total 46 → atendimento parcial
            Map<String, int[]> faixas = new LinkedHashMap<>();
            faixas.put("Avião",       new int[]{2, 3});
            faixas.put("Veículo 4x4", new int[]{5, 8});
            faixas.put("Veículo 4x2", new int[]{5, 9});

            Map<String, Map<Long, Integer>> demandasPorTipo = new LinkedHashMap<>();
            for (Map.Entry<String, int[]> entrada : faixas.entrySet()) {
                String tipo = entrada.getKey();
                int min = entrada.getValue()[0];
                int max = entrada.getValue()[1];
                Map<Long, Integer> demandas = new LinkedHashMap<>();
                for (OcorrenciaIncendio oc : ocorrencias) {
                    int qtd = min + random.nextInt(max - min + 1);
                    demandas.put(oc.getId(), qtd);
                }
                demandasPorTipo.put(tipo, demandas);
            }


            // Distância máxima por grupo de recurso — valores recebidos do front-end
            // Para validação: aereo=600km, terrestre=400km
            Map<String, Double> distanciaMaxima = new LinkedHashMap<>();
            distanciaMaxima.put("aereo",     600.0);
            distanciaMaxima.put("terrestre", 400.0);

            System.out.println("\nFiltro de distancia maxima:");
            System.out.println("  Aereo: " + distanciaMaxima.get("aereo") + " km");
            System.out.println("  Terrestre: " + distanciaMaxima.get("terrestre") + " km");

            ConstrutorGrafo construtor = new ConstrutorGrafo();
            long inicioTotal = System.currentTimeMillis();

            for (Map.Entry<String, Map<Long, Integer>> entrada : demandasPorTipo.entrySet()) {
                String tipo = entrada.getKey();
                Map<Long, Integer> demandas = entrada.getValue();

                for (OcorrenciaIncendio oc : ocorrencias)
                    oc.adicionarRecurso(tipo, demandas.get(oc.getId()));

                int totalDemanda = demandas.values().stream().mapToInt(Integer::intValue).sum();
                System.out.println("\n--- Iniciando Alocação: " + tipo
                        + " (demanda total: " + totalDemanda + " | por UP: variavel) ---");
                long inicioCiclo = System.currentTimeMillis();

                // 7. Construção do grafo e execução do SSP
                Grafo grafo = construtor.construirGrafoIndividual(clusters, ocorrencias, tipo, distanciaMaxima);
                SSP ssp = new SSP();
                ResultadoAlocacao resultado = ssp.executar(grafo, clusters, tipo);

                // 8. Relatório com alertas de demanda não atendida
                resultado.imprimirComNomes(tipo, mapaNomesRastreadores, mapaNomesUPs);

                // 9. Agregações por nível hierárquico
                System.out.println("\n  Alocacoes por UP:");
                resultado.agregarPorUP().entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(e -> System.out.println("    "
                                + mapaNomesUPs.getOrDefault(e.getKey(), "UP #" + e.getKey())
                                + ": " + e.getValue() + " unidade(s)"));

                System.out.println("\n  Alocacoes por Fazenda:");
                resultado.agregarPorFazenda(upPorId).entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(e -> System.out.println("    " + e.getKey() + ": " + e.getValue() + " unidade(s)"));

                System.out.println("\n  Alocacoes por Nucleo:");
                resultado.agregarPorNucleo(upPorId).entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(e -> System.out.println("    " + e.getKey() + ": " + e.getValue() + " unidade(s)"));

                System.out.println("\n  Alocacoes por Estado:");
                resultado.agregarPorEstado(upPorId).entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(e -> System.out.println("    " + e.getKey() + ": " + e.getValue() + " unidade(s)"));

                long fimCiclo = System.currentTimeMillis();
                System.out.println("\nTempo de execução (" + tipo + "): "
                        + (fimCiclo - inicioCiclo) + " ms");
            }

            long fimTotal = System.currentTimeMillis();
            System.out.println("\nTempo total de execução: "
                    + (fimTotal - inicioTotal) + " ms");

        } catch (Exception e) {
            System.err.println("Erro na execução: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static List<OcorrenciaIncendio> gerarOcorrenciasFixas(
            List<UnidadeProdutiva> unidades, Random random) {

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
            String severidade = SEVERIDADES[random.nextInt(SEVERIDADES.length)];
            ocorrencias.add(new OcorrenciaIncendio(
                    up.getId(),
                    severidade,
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
