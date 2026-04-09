package grafo2;

import dominio.*;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.*;

public class InicializadorRedeTest {

    private UnidadeProdutiva criarUP(long id, String codigo, double lat, double lon) {
        BaseOperacional base = new BaseOperacional("Base1", "Ativo");
        NucleoOperacional nucleo = new NucleoOperacional("N1", "Ativo", base);
        FazendaOperacional fazenda = new FazendaOperacional("F1", "Ativa", nucleo);
        return new UnidadeProdutiva(id, codigo, 350.0, lat, lon, fazenda);
    }

    private Cluster criarCluster(long clusterId, long rastreadorId,
                                 String tipo, double lat, double lon) {
        Rastreadores r = new Rastreadores(rastreadorId, "R" + rastreadorId, lat, lon, tipo);
        Cluster c = new Cluster(clusterId);
        c.adicionarRastreador(r);
        return c;
    }

    private Grafo criarGrafoSimples() {

        Cluster c1 = criarCluster(1L, 1L, "Helicóptero", -21.79, -48.17);

        UnidadeProdutiva up = criarUP(10L, "UP01", -21.79, -48.17);

        OcorrenciaIncendio oc = new OcorrenciaIncendio(
                10L,
                "Alta",
                "Florestal",
                "Detectado",
                LocalDateTime.now(),
                -21.79,
                -48.17,
                up
        );

        oc.adicionarRecurso("Helicóptero", 1);

        ConstrutorGrafo construtor = new ConstrutorGrafo();

        return construtor.construirGrafoIndividual(
                List.of(c1),
                List.of(oc),
                "Helicóptero"
        );
    }

    @Test
    public void inicializar_CriaNoArtificial() {

        Grafo g = criarGrafoSimples();

        InicializadorRede inicializador = new InicializadorRede(g);

        inicializador.inicializar();

        No artificial = inicializador.getNoArtificial();

        // O inicializador sempre cria um nó artificial
        assertNotNull(artificial);
        assertTrue(artificial.isArtificial());
    }

    @Test
    public void inicializar_CriaArestasArtificiaisBigM() {

        Grafo g = criarGrafoSimples();

        InicializadorRede inicializador = new InicializadorRede(g);

        inicializador.inicializar();

        boolean encontrouBigM = false;

        for (Aresta a : inicializador.getArestasArtificiais()) {
            if (a.getCustoLogistico() == InicializadorRede.BIG_M) {
                encontrouBigM = true;
                break;
            }
        }

        // Deve existir pelo menos uma aresta artificial Big-M
        assertTrue(encontrouBigM);
    }

    @Test
    public void inicializar_ArestasArtificiaisEntramNaArvoreBase() {

        Grafo g = criarGrafoSimples();

        InicializadorRede inicializador = new InicializadorRede(g);

        inicializador.inicializar();

        boolean algumaBasica = false;

        for (Aresta a : inicializador.getArestasArtificiais()) {
            if (a.getEstado() == Aresta.Estado.ARVORE) {
                algumaBasica = true;
                break;
            }
        }

        // As arestas artificiais fazem parte da árvore inicial
        assertTrue(algumaBasica);
    }

    @Test
    public void inicializar_NosRecebemPaiNaArvore() {

        Grafo g = criarGrafoSimples();

        InicializadorRede inicializador = new InicializadorRede(g);

        inicializador.inicializar();

        boolean algumComPai = false;

        for (No n : g.getTodosNos()) {
            if (n.getPai() != null) {
                algumComPai = true;
                break;
            }
        }

        // Após inicialização os nós devem estar conectados na árvore
        assertTrue(algumComPai);
    }

    @Test
    public void solucaoUsaArtificiais_QuandoFluxoBigMExiste() {

        Grafo g = criarGrafoSimples();

        InicializadorRede inicializador = new InicializadorRede(g);

        inicializador.inicializar();

        // Como acabamos de inicializar, ainda existe fluxo nas arestas Big-M
        // indicando que a solução ainda usa arestas artificiais
        assertTrue(inicializador.solucaoUsaArtificiais());
    }

}
