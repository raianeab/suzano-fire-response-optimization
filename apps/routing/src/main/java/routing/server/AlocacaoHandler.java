package routing.server;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import grafo.*;
import main.OcorrenciaIncendio;
import main.Rastreadores;
import main.UnidadeProdutiva;
import routing.config.RoutingConfig;
import routing.costmatrix.CostMatrixResult;
import routing.integration.ConstrutorGrafoHibrido;
import routing.util.Coordenada;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handler HTTP para o endpoint de alocação.
 *
 * GET  /api/alocacao                 → executa alocação com parâmetros default
 * POST /api/alocacao                 → executa com parâmetros no body JSON
 *
 * Parâmetros (query ou body):
 *   - tipoRecurso: filtrar por tipo (default: todos)
 *   - estrategia: euclidean | euclidean-corrected | hybrid
 */
public class AlocacaoHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(AlocacaoHandler.class.getName());
    private static final Gson GSON = new Gson();
    private static final long SEED = 42L;

    private static final String[] CODIGOS_UPS = {
            "C1CH", "T1CE", "T2AC", "T3BB", "T3BH", "T6A1", "T6CN", "T6CV", "T8BC", "T8BI"
    };
    private static final String[] SEVERIDADES = {"Alta", "Média", "Baixa"};
    private static final Set<String> TIPOS_AEREOS = Set.of("Avião", "Helicóptero");

    private static String resolverCaminhoData(String arquivo) {
        String[] candidatos = {
                "data/" + arquivo,
                "../grafo_alg1/data/" + arquivo,
                "grafo_alg1/data/" + arquivo
        };
        for (String c : candidatos) {
            if (new File(c).exists()) return c;
        }
        String userDir = System.getProperty("user.dir");
        Path base = Path.of(userDir);
        for (int i = 0; i < 3; i++) {
            Path candidate = base.resolve("grafo_alg1/data/" + arquivo);
            if (candidate.toFile().exists()) return candidate.toString();
            base = base.getParent();
            if (base == null) break;
        }
        return "data/" + arquivo;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        try {
            // Drena o body (parâmetros não são mais usados)
            exchange.getRequestBody().readAllBytes();

            JsonObject resultado = executarAlocacao();
            byte[] responseBytes = GSON.toJson(resultado).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, responseBytes.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(responseBytes); }

        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Erro ao processar alocação", e);
            JsonObject error = new JsonObject();
            error.addProperty("erro", e.getMessage());
            byte[] errBytes = GSON.toJson(error).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(500, errBytes.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(errBytes); }
        }
    }

    private JsonObject executarAlocacao() throws Exception {
        // 1. Configuração base (usada para carregar API key, etc.)
        RoutingConfig baseConfig = RoutingConfig.fromEnv();

        // 2. Carregar dados
        String caminhoFazendas = resolverCaminhoData("Fazendas_MS_com_ID.xlsx");
        String caminhoRastreadores = resolverCaminhoData("rastreadores.xlsx");
        LeitorDados leitor = new LeitorDados();
        List<UnidadeProdutiva> unidades = leitor.lerUnidadesProdutivas(caminhoFazendas);
        List<Rastreadores> rastreadores = leitor.lerRastreadores(caminhoRastreadores);
        boolean temApiKey = baseConfig.getOrsApiKey() != null && !baseConfig.getOrsApiKey().isBlank();

        // 3. Clusterização
        DBScan dbscan = new DBScan();
        List<Cluster> clusters = dbscan.executar(rastreadores);

        // 4. Gerar ocorrências
        Random random = new Random(SEED);
        List<OcorrenciaIncendio> ocorrencias = gerarOcorrencias(unidades, random);
        ocorrencias.sort(Comparator.comparingInt(oc -> switch (oc.getSeveridade()) {
            case "Alta" -> 0; case "Média" -> 1; case "Baixa" -> 2; default -> 3;
        }));

        // 5. Demandas
        Map<String, int[]> faixas = new LinkedHashMap<>();
        faixas.put("Avião", new int[]{2, 3});
        faixas.put("Veículo 4x4", new int[]{5, 8});
        faixas.put("Veículo 4x2", new int[]{5, 9});

        for (var entrada : faixas.entrySet()) {
            int min = entrada.getValue()[0], max = entrada.getValue()[1];
            for (OcorrenciaIncendio oc : ocorrencias)
                oc.adicionarRecurso(entrada.getKey(), min + random.nextInt(max - min + 1));
        }

        // 6. Montar resposta
        JsonObject resposta = new JsonObject();

        // Clusters
        JsonArray clustersJson = new JsonArray();
        for (Cluster c : clusters) {
            JsonObject cj = new JsonObject();
            cj.addProperty("id", c.getId());
            cj.addProperty("latitude", c.getCentroideLatitude());
            cj.addProperty("longitude", c.getCentroideLongitude());
            cj.addProperty("numRastreadores", c.getRastreadores().size());
            JsonArray rasts = new JsonArray();
            for (Rastreadores r : c.getRastreadores()) {
                JsonObject rj = new JsonObject();
                rj.addProperty("id", r.getId());
                rj.addProperty("nome", r.getNome());
                rj.addProperty("tipo", r.getTipoRecurso());
                rj.addProperty("latitude", r.getLatitude());
                rj.addProperty("longitude", r.getLongitude());
                rasts.add(rj);
            }
            cj.add("rastreadores", rasts);
            clustersJson.add(cj);
        }
        resposta.add("clusters", clustersJson);

        // Ocorrências
        JsonArray ocsJson = new JsonArray();
        for (OcorrenciaIncendio oc : ocorrencias) {
            JsonObject oj = new JsonObject();
            oj.addProperty("id", oc.getId());
            oj.addProperty("latitude", oc.getLatitude());
            oj.addProperty("longitude", oc.getLongitude());
            oj.addProperty("severidade", oc.getSeveridade());
            oj.addProperty("codigoUP", oc.getUnidadeProdutiva().getCodigo());
            JsonObject dem = new JsonObject();
            oc.getRecursosNecessarios().forEach(dem::addProperty);
            oj.add("demandas", dem);
            ocsJson.add(oj);
        }
        resposta.add("ocorrencias", ocsJson);

        // 7. Alocações por tipo de recurso (estratégia automática: aéreos=euclidean, terrestres=hybrid)
        JsonArray alocacoesPorTipo = new JsonArray();

        for (String tipo : faixas.keySet()) {

            // Estratégia por tipo de recurso
            RoutingConfig config = RoutingConfig.fromEnv();
            if (TIPOS_AEREOS.contains(tipo)) {
                config.setCostStrategy(RoutingConfig.CostStrategy.EUCLIDEAN);
            } else {
                config.setCostStrategy(temApiKey
                        ? RoutingConfig.CostStrategy.HYBRID
                        : RoutingConfig.CostStrategy.EUCLIDEAN_CORRECTED);
            }

            // Recriar clusters e ocorrências limpos (rastreadores disponíveis)
            List<Cluster> clustersLimpos = dbscan.executar(
                    leitor.lerRastreadores(caminhoRastreadores));
            Random rndDem = new Random(SEED);
            List<OcorrenciaIncendio> ocsLimpas = gerarOcorrencias(unidades, rndDem);
            ocsLimpas.sort(Comparator.comparingInt(oc -> switch (oc.getSeveridade()) {
                case "Alta" -> 0; case "Média" -> 1; case "Baixa" -> 2; default -> 3;
            }));
            for (var entrada : faixas.entrySet()) {
                int min = entrada.getValue()[0], max = entrada.getValue()[1];
                for (OcorrenciaIncendio oc : ocsLimpas)
                    oc.adicionarRecurso(entrada.getKey(), min + rndDem.nextInt(max - min + 1));
            }

            ConstrutorGrafoHibrido construtor = new ConstrutorGrafoHibrido(config);
            Grafo grafo = construtor.construirGrafoIndividual(clustersLimpos, ocsLimpas, tipo);

            SSP ssp = new SSP();
            ResultadoAlocacao resultado = ssp.executar(grafo, clustersLimpos, tipo);
            CostMatrixResult matrizCustos = construtor.getUltimoResultado();

            JsonObject tipoResult = new JsonObject();
            tipoResult.addProperty("tipoRecurso", tipo);
            tipoResult.addProperty("estrategia",
                    config.getCostStrategy().name().toLowerCase().replace("_", "-"));

            // Rotas alocadas
            JsonArray rotasJson = new JsonArray();
            for (var entradaR : resultado.getAlocacoes().entrySet()) {
                Long rastreadorId = entradaR.getKey();
                // A chave do mapa é ID do rastreador, não do cluster — busca o cluster que o contém
                Cluster cluster = clustersLimpos.stream()
                        .filter(c -> c.getRastreadores().stream()
                                .anyMatch(r -> r.getId().equals(rastreadorId)))
                        .findFirst().orElse(null);
                if (cluster == null) continue;

                for (var entradaUP : entradaR.getValue().entrySet()) {
                    Long upId = entradaUP.getKey();
                    int qtd = entradaUP.getValue();
                    if (qtd <= 0) continue;

                    OcorrenciaIncendio oc = ocsLimpas.stream()
                            .filter(o -> o.getId().equals(upId)).findFirst().orElse(null);
                    if (oc == null) continue;

                    JsonObject rota = new JsonObject();
                    rota.addProperty("clusterId", cluster.getId());
                    rota.addProperty("upId", upId);
                    rota.addProperty("codigoUP", oc.getUnidadeProdutiva().getCodigo());
                    rota.addProperty("quantidade", qtd);
                    rota.addProperty("severidade", oc.getSeveridade());

                    JsonObject orig = new JsonObject();
                    orig.addProperty("latitude", cluster.getCentroideLatitude());
                    orig.addProperty("longitude", cluster.getCentroideLongitude());
                    rota.add("origem", orig);

                    JsonObject dest = new JsonObject();
                    dest.addProperty("latitude", oc.getLatitude());
                    dest.addProperty("longitude", oc.getLongitude());
                    rota.add("destino", dest);

                    // Segmentos da rota (geometria real via OSRM é buscada pelo frontend)
                    JsonArray segmentos = montarSegmentos(cluster, oc, matrizCustos);
                    rota.add("segmentos", segmentos);

                    rotasJson.add(rota);
                }
            }
            tipoResult.add("rotas", rotasJson);

            // Status
            JsonObject status = new JsonObject();
            JsonArray atendidas = new JsonArray();
            resultado.getUPsAtendidas().forEach(atendidas::add);
            status.add("atendidas", atendidas);
            JsonArray parciais = new JsonArray();
            resultado.getUPsParcialmenteAtendidas().forEach(parciais::add);
            status.add("parcialmenteAtendidas", parciais);
            JsonArray naoAtendidas = new JsonArray();
            resultado.getUPsNaoAtendidas().forEach(naoAtendidas::add);
            status.add("naoAtendidas", naoAtendidas);
            tipoResult.add("status", status);

            alocacoesPorTipo.add(tipoResult);
        }
        resposta.add("alocacoesPorTipo", alocacoesPorTipo);
        return resposta;
    }

    private JsonArray montarSegmentos(Cluster cluster, OcorrenciaIncendio oc,
                                       CostMatrixResult matrizCustos) {

        // A geometria real (OSRM) é buscada pelo frontend para os segmentos "on-road".
        // O backend retorna apenas os pontos de snap como endpoints do segmento on-road.
        JsonArray segmentos = new JsonArray();
        boolean temSnap = matrizCustos != null && matrizCustos.getSnapMap() != null
                && !matrizCustos.getSnapMap().isEmpty();

        if (temSnap) {
            String keyOrig = String.format("%.5f,%.5f",
                    cluster.getCentroideLatitude(), cluster.getCentroideLongitude());
            String keyDest = String.format("%.5f,%.5f",
                    oc.getLatitude(), oc.getLongitude());

            var snapOrig = matrizCustos.getSnapMap().get(keyOrig);
            var snapDest = matrizCustos.getSnapMap().get(keyDest);

            if (snapOrig != null)
                segmentos.add(criarSegmento("off-road", "dashed",
                        cluster.getCentroideLatitude(), cluster.getCentroideLongitude(),
                        snapOrig.getLatitude(), snapOrig.getLongitude()));

            double latOrigEf = snapOrig != null ? snapOrig.getLatitude() : cluster.getCentroideLatitude();
            double lonOrigEf = snapOrig != null ? snapOrig.getLongitude() : cluster.getCentroideLongitude();
            double latDestEf = snapDest != null ? snapDest.getLatitude() : oc.getLatitude();
            double lonDestEf = snapDest != null ? snapDest.getLongitude() : oc.getLongitude();
            segmentos.add(criarSegmento("on-road", "solid", latOrigEf, lonOrigEf, latDestEf, lonDestEf));

            if (snapDest != null)
                segmentos.add(criarSegmento("off-road", "dashed",
                        snapDest.getLatitude(), snapDest.getLongitude(),
                        oc.getLatitude(), oc.getLongitude()));
        } else {
            segmentos.add(criarSegmento("direct", "solid",
                    cluster.getCentroideLatitude(), cluster.getCentroideLongitude(),
                    oc.getLatitude(), oc.getLongitude()));
        }
        return segmentos;
    }

    private JsonObject criarSegmento(String tipo, String estilo,
                                      double lat1, double lon1, double lat2, double lon2) {
        JsonObject seg = new JsonObject();
        seg.addProperty("tipo", tipo);
        seg.addProperty("estilo", estilo);
        JsonArray coords = new JsonArray();
        JsonArray p1 = new JsonArray(); p1.add(lat1); p1.add(lon1); coords.add(p1);
        JsonArray p2 = new JsonArray(); p2.add(lat2); p2.add(lon2); coords.add(p2);
        seg.add("coordenadas", coords);
        return seg;
    }

    private List<OcorrenciaIncendio> gerarOcorrencias(List<UnidadeProdutiva> unidades, Random random) {
        Map<String, UnidadeProdutiva> upPorCodigo = new HashMap<>();
        for (UnidadeProdutiva up : unidades) upPorCodigo.put(up.getCodigo(), up);

        List<OcorrenciaIncendio> lista = new ArrayList<>();
        for (String codigo : CODIGOS_UPS) {
            UnidadeProdutiva up = upPorCodigo.get(codigo);
            if (up == null) continue;
            lista.add(new OcorrenciaIncendio(
                    up.getId(), SEVERIDADES[random.nextInt(SEVERIDADES.length)],
                    "Florestal", "Ativo", LocalDateTime.of(2026, 3, 12, 10, 0),
                    up.getLatitude(), up.getLongitude(), up));
        }
        return lista;
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) params.put(kv[0], kv[1]);
        }
        return params;
    }
}
