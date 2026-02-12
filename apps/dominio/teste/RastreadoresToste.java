import  org.junit.Test;
import static org.junit.Assert.*;

public class RastreadoresToste {

    @Test
    public void createRastreadores_ValidInputs_CorrectValues() {
        Rastreadores rastreador = new Rastreadores(
            "Rastreador-001","Ativo",100,-21.7945,-48.1759
        );

        assertEquals("Rastreador-001", rastreador.getNome());
        assertEquals("Ativo", rastreador.getStatus());
        assertEquals(100, rastreador.getCapacidadeOperacional());
        assertEquals(-21.7945, rastreador.getLatitude());
        assertEquals(-48.1759, rastreador.getLongitude());
        assertNull(rastreador.getId()); // id não foi definido
    }
}
