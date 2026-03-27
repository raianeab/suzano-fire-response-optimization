package routing;

import org.junit.Test;
import routing.util.Coordenada;
import routing.util.PolylineDecoder;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Testes do decodificador de polyline.
 */
public class PolylineDecoderTest {

    @Test
    public void deveDecodificarPolylineConhecida() {
        // Polyline de exemplo do Google: "_p~iF~ps|U_ulLnnqC_mqNvxq`@"
        // Decodifica para: (38.5, -120.2), (40.7, -120.95), (43.252, -126.453)
        List<Coordenada> pontos = PolylineDecoder.decode("_p~iF~ps|U_ulLnnqC_mqNvxq`@");

        assertEquals(3, pontos.size());
        assertEquals(38.5, pontos.get(0).getLatitude(), 0.01);
        assertEquals(-120.2, pontos.get(0).getLongitude(), 0.01);
    }

    @Test
    public void polylineVaziaDeveRetornarListaVazia() {
        List<Coordenada> pontos = PolylineDecoder.decode("");
        assertTrue(pontos.isEmpty());
    }
}
