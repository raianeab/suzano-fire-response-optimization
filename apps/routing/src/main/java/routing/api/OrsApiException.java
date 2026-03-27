package routing.api;

/**
 * Exceção lançada quando a API OpenRouteService falha.
 */
public class OrsApiException extends Exception {

    public OrsApiException(String message) {
        super(message);
    }

    public OrsApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
