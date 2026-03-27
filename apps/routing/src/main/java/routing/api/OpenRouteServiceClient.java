package routing.api;

import routing.config.RoutingConfig;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Cliente HTTP para a API OpenRouteService.
 * Gerencia autenticação, timeout e retries.
 */
public class OpenRouteServiceClient {

    private static final Logger LOG = Logger.getLogger(OpenRouteServiceClient.class.getName());

    private final RoutingConfig config;
    private final HttpClient httpClient;

    /**
     * Cria o cliente HTTP configurado com timeout e URL base da API ORS.
     *
     * @param config configurações do módulo de routing
     */
    public OpenRouteServiceClient(RoutingConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(config.getApiTimeoutMs()))
                .build();
    }

    /**
     * Executa um POST na API ORS com retry automático.
     *
     * @param endpoint caminho relativo (ex: "/snap/driving-car")
     * @param jsonBody corpo da requisição em JSON
     * @return corpo da resposta como String
     * @throws OrsApiException se todas as tentativas falharem
     */
    public String post(String endpoint, String jsonBody) throws OrsApiException {
        String url = config.getOrsBaseUrl() + endpoint;

        for (int tentativa = 0; tentativa <= config.getApiMaxRetries(); tentativa++) {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Authorization", config.getOrsApiKey())
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofMillis(config.getApiTimeoutMs()))
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                HttpResponse<String> response = httpClient.send(request,
                        HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    return response.body();
                }

                LOG.warning(String.format(
                        "ORS API retornou status %d (tentativa %d/%d): %s",
                        response.statusCode(), tentativa + 1,
                        config.getApiMaxRetries() + 1, response.body()));

                if (response.statusCode() == 429) {
                    // Rate limit — esperar antes de tentar novamente
                    Thread.sleep(1000L * (tentativa + 1));
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new OrsApiException("Requisição interrompida", e);
            } catch (IOException e) {
                LOG.log(Level.WARNING, String.format(
                        "Erro de I/O na tentativa %d/%d para %s",
                        tentativa + 1, config.getApiMaxRetries() + 1, url), e);
                if (tentativa == config.getApiMaxRetries()) {
                    throw new OrsApiException("Falha após " + (config.getApiMaxRetries() + 1)
                            + " tentativas: " + e.getMessage(), e);
                }
            }
        }

        throw new OrsApiException("Falha após todas as tentativas para " + url);
    }

    /**
     * Monta o caminho do endpoint concatenando a base com o profile configurado.
     * Ex: {@code endpointComProfile("/snap")} → {@code "/snap/driving-car"}
     *
     * @param base prefixo do endpoint (ex: "/snap", "/directions", "/matrix")
     * @return caminho completo do endpoint com o profile de roteamento
     */
    public String endpointComProfile(String base) {
        return base + "/" + config.getOrsProfile();
    }
}
