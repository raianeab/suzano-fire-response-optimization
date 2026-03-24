package routing;

import org.junit.Test;
import routing.util.Coordenada;
import routing.util.Haversine;

import static org.junit.Assert.*;

/**
 * Testes do cálculo de distância Haversine.
 */
public class HaversineTest {

    @Test
    public void distanciaConhecidaCampoGrandeDourados() {
        // Campo Grande, MS → Dourados, MS (~195km em linha reta)
        double distKm = Haversine.distanciaKm(-20.4697, -54.6201, -22.2233, -54.8083);
        assertTrue("Deve ser > 190km", distKm > 190);
        assertTrue("Deve ser < 210km", distKm < 210);
    }

    @Test
    public void distanciaZeroParaMesmoPonto() {
        double dist = Haversine.distanciaMetros(-20.4697, -54.6201, -20.4697, -54.6201);
        assertEquals(0.0, dist, 0.001);
    }

    @Test
    public void distanciaComObjetoCoordenada() {
        Coordenada a = new Coordenada(-20.4697, -54.6201);
        Coordenada b = new Coordenada(-22.2233, -54.8083);

        double distKm = Haversine.distanciaKm(a, b);
        double distM = Haversine.distanciaMetros(a, b);

        assertEquals(distKm * 1000, distM, 1.0);
    }

    @Test
    public void distanciaDeveSerSimetrica() {
        Coordenada a = new Coordenada(-20.4697, -54.6201);
        Coordenada b = new Coordenada(-22.2233, -54.8083);

        double distAB = Haversine.distanciaKm(a, b);
        double distBA = Haversine.distanciaKm(b, a);

        assertEquals(distAB, distBA, 0.001);
    }
}
