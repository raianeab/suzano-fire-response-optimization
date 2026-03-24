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
import routing.data.SupabaseClient;
import routing.integration.ConstrutorGrafoHibrido;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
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
    private static final Set<String> TIPOS_AEREOS = Set.of("Avião", "Helicóptero");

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
        // 1. Configuração base
        RoutingConfig baseConfig = RoutingConfig.fromEnv();
        boolean temApiKey = baseConfig.getOrsApiKey() != null && !baseConfig.getOrsApiKey().isBlank();

        // 2. Carregar dados do Supabase
        SupabaseClient supabase = SupabaseClient.fromEnv();
        List<UnidadeProdutiva> unidades = supabase.lerUnidadesProdutivas();
        List<Rastreadores> rastreadores = supabase.lerRastreadores();

        // 3. Clusterização
        DBScan dbscan = new DBScan();
        List<Cluster> clusters = dbscan.executar(rastreadores);

        // 4. Carregar ocorrências do banco
        List<OcorrenciaIncendio> ocorrencias = supabase.lerOcorrencias(unidades);
        ocorrencias.sort(Comparator.comparingInt(oc -> switch (oc.getSeveridade()) {
            case "Alta" -> 0; case "Média" -> 1; case "Baixa" -> 2; default -> 3;
        }));

        // 5. Coletar tipos de recurso das demandas existentes
        Set<String> tiposRecurso = new LinkedHashSet<>();
        for (OcorrenciaIncendio oc : ocorrencias) {
            tiposRecurso.addAll(oc.getRecursosNecessarios().keySet());
        }
        if (tiposRecurso.isEmpty()) {
            tiposRecurso.addAll(List.of("Avião", "Veículo 4x4", "Veículo 4x2"));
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

        // UPs (todas, para o filtro e mapa)
        Set<String> upsComOcorrencia = new HashSet<>();
        for (OcorrenciaIncendio oc : ocorrencias) {
            upsComOcorrencia.add(oc.getUnidadeProdutiva().getCodigo());
        }
        JsonArray upsJson = new JsonArray();
        for (UnidadeProdutiva up : unidades) {
            if (up.getLatitude() == 0 && up.getLongitude() == 0) continue;
            JsonObject uj = new JsonObject();
            uj.addProperty("id", up.getId());
            uj.addProperty("codigo", up.getCodigo());
            uj.addProperty("latitude", up.getLatitude());
            uj.addProperty("longitude", up.getLongitude());
            uj.addProperty("area", up.getArea());
            uj.addProperty("fazenda", up.getFazenda() != null ? up.getFazenda().getNome() : null);
            uj.addProperty("nucleo", up.getFazenda() != null && up.getFazenda().getNucleo() != null
                    ? up.getFazenda().getNucleo().getCodigo() : null);
            uj.addProperty("base", up.getFazenda() != null && up.getFazenda().getNucleo() != null
                    && up.getFazenda().getNucleo().getBase() != null
                    ? up.getFazenda().getNucleo().getBase().getNome() : null);
            uj.addProperty("temOcorrencia", upsComOcorrencia.contains(up.getCodigo()));
            upsJson.add(uj);
        }
        resposta.add("unidadesProdutivas", upsJson);

        // 7. Alocações por tipo de recurso (estratégia automática: aéreos=euclidean, terrestres=hybrid)
        JsonArray alocacoesPorTipo = new JsonArray();

        for (String tipo : tiposRecurso) {

            // Estratégia por tipo de recurso
            RoutingConfig config = RoutingConfig.fromEnv();
            if (TIPOS_AEREOS.contains(tipo)) {
                config.setCostStrategy(RoutingConfig.CostStrategy.EUCLIDEAN);
            } else {
                config.setCostStrategy(temApiKey
                        ? RoutingConfig.CostStrategy.HYBRID
                        : RoutingConfig.CostStrategy.EUCLIDEAN_CORRECTED);
            }

            // Recriar clusters e ocorrências limpos do Supabase
            List<Cluster> clustersLimpos = dbscan.executar(supabase.lerRastreadores());
            List<OcorrenciaIncendio> ocsLimpas = supabase.lerOcorrencias(unidades);
            ocsLimpas.sort(Comparator.comparingInt(oc -> switch (oc.getSeveridade()) {
                case "Alta" -> 0; case "Média" -> 1; case "Baixa" -> 2; default -> 3;
            }));

            ConstrutorGrafoHibrido construtor = new ConstrutorGrafoHibrido(config);
            Grafo grafo = construtor.construirGrafoIndividual(clustersLimpos, ocsLimpas, tipo);

            SSP ssp = new SSP();
            ResultadoAlocacao resultado = ssp.executar(grafo, clustersLimpos, tipo);
            CostMatrixResult matrizCustos = construtor.getUltimoResultado();

            JsonObject tipoResult = new JsonObject();
            tipoResult.addProperty("tipoRecurso", tipo);
            tipoResult.addProperty("estrategia",
                    config.getCostStrategy().name().toLowerCase().replace("_", "-"));

            // Agrupar alocações por (clusterId, codigoUP) somando quantidades
            // Múltiplas ocorrências na mesma UP são fundidas numa só rota visual
            Map<String, int[]> rotasAgrupadas = new LinkedHashMap<>();
            Map<String, Long> rotaCluster = new HashMap<>();
            Map<String, String> rotaCodigoUP = new HashMap<>();
            Map<String, OcorrenciaIncendio> rotaOcRef = new HashMap<>();

            for (var entradaR : resultado.getAlocacoes().entrySet()) {
                Long rastreadorId = entradaR.getKey();
                Cluster cluster = clustersLimpos.stream()
                        .filter(c -> c.getRastreadores().stream()
                                .anyMatch(r -> r.getId().equals(rastreadorId)))
                        .findFirst().orElse(null);
                if (cluster == null) continue;

                for (var entradaUP : entradaR.getValue().entrySet()) {
                    Long graphId = entradaUP.getKey();
                    Long ocId = graphId >= ConstrutorGrafoHibrido.DEST_ID_OFFSET
                            ? graphId - ConstrutorGrafoHibrido.DEST_ID_OFFSET : graphId;
                    int qtd = entradaUP.getValue();
                    if (qtd <= 0) continue;

                    OcorrenciaIncendio oc = ocsLimpas.stream()
                            .filter(o -> o.getId().equals(ocId)).findFirst().orElse(null);
                    if (oc == null) continue;

                    String codigoUP = oc.getUnidadeProdutiva().getCodigo();
                    String chave = cluster.getId() + ":" + codigoUP;
                    rotasAgrupadas.computeIfAbsent(chave, k -> new int[]{0})[0] += qtd;
                    rotaCluster.put(chave, cluster.getId());
                    rotaCodigoUP.put(chave, codigoUP);
                    // Manter a ocorrência de maior severidade como referência
                    OcorrenciaIncendio anterior = rotaOcRef.get(chave);
                    if (anterior == null || severidadeOrdem(oc.getSeveridade()) < severidadeOrdem(anterior.getSeveridade())) {
                        rotaOcRef.put(chave, oc);
                    }
                }
            }

            // Montar JSON das rotas agrupadas
            JsonArray rotasJson = new JsonArray();
            for (var entry : rotasAgrupadas.entrySet()) {
                String chave = entry.getKey();
                int qtdTotal = entry.getValue()[0];
                Long clusterId = rotaCluster.get(chave);
                OcorrenciaIncendio oc = rotaOcRef.get(chave);

                Cluster cluster = clustersLimpos.stream()
                        .filter(c -> c.getId() == clusterId).findFirst().orElse(null);
                if (cluster == null || oc == null) continue;

                JsonObject rota = new JsonObject();
                rota.addProperty("clusterId", clusterId);
                rota.addProperty("codigoUP", rotaCodigoUP.get(chave));
                rota.addProperty("quantidade", qtdTotal);
                rota.addProperty("severidade", oc.getSeveridade());

                JsonObject orig = new JsonObject();
                orig.addProperty("latitude", cluster.getCentroideLatitude());
                orig.addProperty("longitude", cluster.getCentroideLongitude());
                rota.add("origem", orig);

                JsonObject dest = new JsonObject();
                dest.addProperty("latitude", oc.getLatitude());
                dest.addProperty("longitude", oc.getLongitude());
                rota.add("destino", dest);

                JsonArray segmentos = montarSegmentos(cluster, oc, matrizCustos);
                rota.add("segmentos", segmentos);

                rotasJson.add(rota);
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

    private int severidadeOrdem(String sev) {
        return switch (sev) {
            case "Alta" -> 0; case "Média" -> 1; case "Baixa" -> 2; default -> 3;
        };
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
