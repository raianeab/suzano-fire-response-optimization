package routing.data;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dominio.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.logging.Logger;

/**
 * Cliente para acessar dados do Supabase via REST API (PostgREST).
 * Substitui a leitura de planilhas Excel por consultas diretas ao banco.
 */
public class SupabaseClient {

    private static final Logger LOG = Logger.getLogger(SupabaseClient.class.getName());
    private static final Gson GSON = new Gson();
    private static final long CACHE_TTL_MS = 30_000; // 30 segundos

    private final String baseUrl;
    private final String apiKey;
    private final HttpClient httpClient;

    // Cache estático: compartilhado entre instâncias
    private static volatile List<UnidadeProdutiva> cacheUPs;
    private static volatile List<Rastreadores> cacheRastreadores;
    private static volatile List<OcorrenciaIncendio> cacheOcorrencias;
    private static volatile long cacheTimestamp;
    private static volatile long cacheTimestampOcorrencias = 0;

    public SupabaseClient(String baseUrl, String apiKey) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.apiKey = apiKey;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Cria instância a partir das variáveis de ambiente/system properties.
     */
    private static volatile SupabaseClient instancia;

    public static SupabaseClient fromEnv() {
        if (instancia != null) return instancia;
        String url = System.getProperty("SUPABASE_URL", System.getenv("SUPABASE_URL"));
        String key = System.getProperty("SUPABASE_KEY", System.getenv("SUPABASE_KEY"));
        if (url == null || key == null) {
            throw new IllegalStateException(
                    "SUPABASE_URL e SUPABASE_KEY devem estar configurados no .env");
        }
        instancia = new SupabaseClient(url, key);
        return instancia;
    }

    /** Invalida o cache para forçar releitura na próxima chamada. */
    public static void invalidarCache() {
        cacheTimestamp = 0;
        cacheTimestampOcorrencias = 0;
    }

    private boolean cacheValido() {
        return (System.currentTimeMillis() - cacheTimestamp) < CACHE_TTL_MS;
    }

    private String get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v1/" + path))
                .header("apikey", apiKey)
                .header("Authorization", "Bearer " + apiKey)
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Supabase API erro " + response.statusCode() + ": " + response.body());
        }
        return response.body();
    }

    /**
     * Lê todas as UPs com joins em fazenda → núcleo → base.
     */
    public List<UnidadeProdutiva> lerUnidadesProdutivas() throws Exception {
        if (cacheValido() && cacheUPs != null) {
            LOG.info("[CACHE] UPs servidas do cache (" + cacheUPs.size() + ")");
            return new ArrayList<>(cacheUPs);
        }
        String query = "up?select=id,up,latitude,longitude,area_ha,fazenda(id,nome,nucleo(id,nome,base(id,nome)))";
        String json = get(query);
        JsonArray rows = GSON.fromJson(json, JsonArray.class);

        Map<String, BaseOperacional> bases = new HashMap<>();
        Map<String, NucleoOperacional> nucleos = new HashMap<>();
        Map<String, FazendaOperacional> fazendas = new HashMap<>();
        List<UnidadeProdutiva> unidades = new ArrayList<>();

        for (JsonElement elem : rows) {
            JsonObject row = elem.getAsJsonObject();

            long id = row.get("id").getAsLong();
            String codigo = getStringOrNull(row, "up");
            double lat = getDoubleOrZero(row, "latitude");
            double lon = getDoubleOrZero(row, "longitude");
            double area = getDoubleOrZero(row, "area_ha");

            JsonObject fazendaObj = row.has("fazenda") && !row.get("fazenda").isJsonNull()
                    ? row.getAsJsonObject("fazenda") : null;

            FazendaOperacional fazenda = null;
            if (fazendaObj != null) {
                String nomeFazenda = getStringOrNull(fazendaObj, "nome");

                JsonObject nucleoObj = fazendaObj.has("nucleo") && !fazendaObj.get("nucleo").isJsonNull()
                        ? fazendaObj.getAsJsonObject("nucleo") : null;

                NucleoOperacional nucleo = null;
                if (nucleoObj != null) {
                    String nomeNucleo = getStringOrNull(nucleoObj, "nome");

                    JsonObject baseObj = nucleoObj.has("base") && !nucleoObj.get("base").isJsonNull()
                            ? nucleoObj.getAsJsonObject("base") : null;

                    final BaseOperacional base;
                    if (baseObj != null) {
                        String nomeBase = getStringOrNull(baseObj, "nome");
                        base = bases.computeIfAbsent(nomeBase, b -> new BaseOperacional(b, "Ativo"));
                    } else {
                        base = null;
                    }

                    final NucleoOperacional nucleoFinal = nucleos.computeIfAbsent(
                            nomeNucleo, n -> new NucleoOperacional(n, "Ativo", base));
                    nucleo = nucleoFinal;
                }

                final NucleoOperacional nucleoRef = nucleo;
                fazenda = fazendas.computeIfAbsent(nomeFazenda, f -> new FazendaOperacional(f, "Ativa", nucleoRef));
            }

            unidades.add(new UnidadeProdutiva(id, codigo, area, lat, lon, fazenda));
        }

        LOG.info("Carregadas " + unidades.size() + " UPs do Supabase");
        cacheUPs = unidades;
        return new ArrayList<>(unidades);
    }

    /**
     * Lê todos os rastreadores do banco.
     */
    public List<Rastreadores> lerRastreadores() throws Exception {
        if (cacheValido() && cacheRastreadores != null) {
            LOG.info("[CACHE] Rastreadores servidos do cache (" + cacheRastreadores.size() + ")");
            return new ArrayList<>(cacheRastreadores);
        }
        String json = get("rastreadores?select=id,nome,tipo,latitude,longitude");
        JsonArray rows = GSON.fromJson(json, JsonArray.class);

        List<Rastreadores> lista = new ArrayList<>();
        for (JsonElement elem : rows) {
            JsonObject row = elem.getAsJsonObject();
            long id = row.get("id").getAsLong();
            String nome = getStringOrNull(row, "nome");
            String tipo = getStringOrNull(row, "tipo");
            double lat = getDoubleOrZero(row, "latitude");
            double lon = getDoubleOrZero(row, "longitude");
            lista.add(new Rastreadores(id, nome, lat, lon, tipo));
        }

        LOG.info("Carregados " + lista.size() + " rastreadores do Supabase");
        cacheRastreadores = lista;
        cacheTimestamp = System.currentTimeMillis();
        return new ArrayList<>(lista);
    }

    /**
     * Mapeamento das colunas de recurso no banco para os nomes usados no sistema.
     * Chave: nome da coluna JSON retornada pelo PostgREST.
     * Valor: nome do tipo de recurso usado no domínio.
     */
    private static final Map<String, String> COLUNAS_RECURSO = new LinkedHashMap<>();
    static {
        COLUNAS_RECURSO.put("avi\u00f5es", "Avião");
        COLUNAS_RECURSO.put("helic\u00f3pteros", "Helicóptero");
        COLUNAS_RECURSO.put("ve\u00edculo pipa fixo", "Veículo Pipa");
        COLUNAS_RECURSO.put("ve\u00edculo 4x2", "Veículo 4x2");
        COLUNAS_RECURSO.put("ve\u00edculo 4x4", "Veículo 4x4");
    }

    /**
     * Lê ocorrências ativas (não encerradas) do banco, com dados da UP associada.
     * As demandas de recursos são lidas das colunas individuais (aviões, helicópteros, etc.).
     */
    public List<OcorrenciaIncendio> lerOcorrencias(List<UnidadeProdutiva> unidades) throws Exception {
        // Ocorrências são dinâmicas (novas são criadas constantemente) — sem cache
        String query = "ocorrencias?select=*&or=(status.neq.Encerrado,status.is.null)";
        String json = get(query);
        JsonArray rows = GSON.fromJson(json, JsonArray.class);

        Map<Long, UnidadeProdutiva> upPorId = new HashMap<>();
        for (UnidadeProdutiva up : unidades) {
            upPorId.put(up.getId(), up);
        }

        List<OcorrenciaIncendio> lista = new ArrayList<>();
        for (JsonElement elem : rows) {
            JsonObject row = elem.getAsJsonObject();

            long id = row.get("id").getAsLong();
            String tipo = getStringOrNull(row, "tipo");
            String nivel = getStringOrNull(row, "nivel");
            String status = getStringOrNull(row, "status");
            long upId = row.has("up_id") && !row.get("up_id").isJsonNull()
                    ? row.get("up_id").getAsLong() : 0;

            UnidadeProdutiva up = upPorId.get(upId);
            if (up == null) {
                LOG.warning("[UP-NOT-FOUND] Ocorrência id=" + id + " tem up_id=" + upId + " que não existe na tabela de UPs — pulada");
                continue;
            }

            LocalDateTime dataHora = LocalDateTime.now();
            if (row.has("created_at") && !row.get("created_at").isJsonNull()) {
                try {
                    dataHora = OffsetDateTime.parse(row.get("created_at").getAsString()).toLocalDateTime();
                } catch (Exception ignored) {}
            }

            String severidade = normalizarSeveridade(nivel);

            OcorrenciaIncendio oc = new OcorrenciaIncendio(
                    id, severidade, tipo != null ? tipo : "Florestal",
                    status, dataHora, up.getLatitude(), up.getLongitude(), up);

            // Ler demandas das colunas individuais de recurso
            for (Map.Entry<String, String> col : COLUNAS_RECURSO.entrySet()) {
                String coluna = col.getKey();
                String nomeRecurso = col.getValue();
                if (row.has(coluna) && !row.get(coluna).isJsonNull()) {
                    int qtd = row.get(coluna).getAsInt();
                    if (qtd > 0) {
                        oc.adicionarRecurso(nomeRecurso, qtd);
                    }
                }
            }

            lista.add(oc);
        }

        LOG.info("Carregadas " + lista.size() + " ocorrências ativas do Supabase (total no banco: " + rows.size() + ")");
        return new ArrayList<>(lista);
    }

    /**
     * Normaliza os valores de severidade do banco (Alto/Médio/Baixo)
     * para o formato esperado pelo frontend (Alta/Média/Baixa).
     */
    private String normalizarSeveridade(String nivel) {
        if (nivel == null) return "Baixa";
        return switch (nivel) {
            case "Alto" -> "Alta";
            case "Médio" -> "Média";
            case "Baixo" -> "Baixa";
            default -> nivel; // já está no formato correto
        };
    }

    /** Mapeamento: nome do tipo de recurso no domínio → coluna nas tabelas alocacao/alocacao2. */
    private static final Map<String, String> TIPO_PARA_COLUNA_ALOC = Map.of(
            "Avião",        "avioes",
            "Helicóptero",  "helicopteros",
            "Veículo Pipa", "veiculo_pipa_fixo",
            "Veículo 4x2",  "veiculo_4x2",
            "Veículo 4x4",  "veiculo_4x4"
    );

    /**
     * Persiste os resultados de alocação na tabela informada (alocacao ou alocacao2),
     * fazendo upsert por ocorrencia_id.
     *
     * @param resultados mapa ocorrenciaId → (tipoRecurso → quantidade)
     * @param tabela     "alocacao" (SSP) ou "alocacao2" (Network Simplex)
     */
    public void salvarAlocacoes(Map<Long, Map<String, Integer>> resultados, String tabela) throws Exception {
        if (resultados.isEmpty()) return;

        JsonArray rows = new JsonArray();
        for (Map.Entry<Long, Map<String, Integer>> entOc : resultados.entrySet()) {
            JsonObject row = new JsonObject();
            row.addProperty("ocorrencia_id", entOc.getKey());
            // All rows must have identical keys for PostgREST bulk upsert (PGRST102)
            for (String coluna : TIPO_PARA_COLUNA_ALOC.values()) {
                row.addProperty(coluna, 0);
            }
            for (Map.Entry<String, Integer> entTipo : entOc.getValue().entrySet()) {
                String coluna = TIPO_PARA_COLUNA_ALOC.get(entTipo.getKey());
                if (coluna != null) row.addProperty(coluna, entTipo.getValue());
            }
            rows.add(row);
        }

        upsert(tabela, GSON.toJson(rows));
        LOG.info("Alocações salvas em '" + tabela + "' para " + resultados.size() + " ocorrência(s)");
    }

    private void upsert(String tabela, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/rest/v1/" + tabela + "?on_conflict=ocorrencia_id"))
                .header("apikey", apiKey)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates,return=minimal")
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() > 299) {
            throw new RuntimeException(
                    "Supabase upsert [" + tabela + "] erro " + response.statusCode() + ": " + response.body());
        }
    }

    private String getStringOrNull(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : null;
    }

    private double getDoubleOrZero(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsDouble() : 0.0;
    }
}
