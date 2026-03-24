package routing;

import org.junit.Test;
import routing.config.RoutingConfig;
import routing.costmatrix.CostMatrixBuilder;
import routing.costmatrix.CostMatrixResult;
import routing.util.Coordenada;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Testes do CostMatrixBuilder com estratégias locais (sem API externa).
 */
public class CostMatrixBuilderTest {

    @Test
    public void deveUsarEstrategiaEuclidianaQuandoConfigurada() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setCostStrategy(RoutingConfig.CostStrategy.EUCLIDEAN);

        CostMatrixBuilder builder = new CostMatrixBuilder(config);

        assertEquals("euclidean", builder.getStrategy().getNome());
    }

    @Test
    public void deveUsarEstrategiaCorrigidaQuandoConfigurada() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setCostStrategy(RoutingConfig.CostStrategy.EUCLIDEAN_CORRECTED);

        CostMatrixBuilder builder = new CostMatrixBuilder(config);

        assertEquals("euclidean-corrected", builder.getStrategy().getNome());
    }

    @Test
    public void deveFazerFallbackParaCorrigidaQuandoSemApiKey() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setCostStrategy(RoutingConfig.CostStrategy.HYBRID);
        config.setOrsApiKey("");

        CostMatrixBuilder builder = new CostMatrixBuilder(config);

        // Sem API key, deve cair para euclidean-corrected
        assertEquals("euclidean-corrected", builder.getStrategy().getNome());
    }

    @Test
    public void matrizEuclidianaDeveRetornarValoresConsistentes() {
        RoutingConfig config = RoutingConfig.fromEnv();
        config.setCostStrategy(RoutingConfig.CostStrategy.EUCLIDEAN);
        CostMatrixBuilder builder = new CostMatrixBuilder(config);

        // Coordenadas reais de fazendas em MS
        List<Coordenada> origens = List.of(
                new Coordenada(-20.4697, -54.6201),  // Campo Grande
                new Coordenada(-21.2050, -50.4325)   // Adamantina
        );
        List<Coordenada> destinos = List.of(
                new Coordenada(-22.2233, -54.8083),  // Dourados
                new Coordenada(-20.7889, -54.6217),  // Sidrolândia
                new Coordenada(-21.4953, -55.1270)   // Maracaju
        );

        CostMatrixResult result = builder.construir(origens, destinos);

        assertEquals(2, result.getCustos().length);
        assertEquals(3, result.getCustos()[0].length);

        // Todos os custos devem ser > 0
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 3; j++) {
                assertTrue("Custo deve ser > 0 para par (" + i + "," + j + ")",
                        result.getCusto(i, j) > 0);
            }
        }
    }

    @Test
    public void custoCorrigidoDeveSerMaiorQueEuclidiano() {
        RoutingConfig configEuc = RoutingConfig.fromEnv();
        configEuc.setCostStrategy(RoutingConfig.CostStrategy.EUCLIDEAN);

        RoutingConfig configCorr = RoutingConfig.fromEnv();
        configCorr.setCostStrategy(RoutingConfig.CostStrategy.EUCLIDEAN_CORRECTED);
        configCorr.setRuralCorrectionFactor(1.3);

        CostMatrixBuilder builderEuc = new CostMatrixBuilder(configEuc);
        CostMatrixBuilder builderCorr = new CostMatrixBuilder(configCorr);

        List<Coordenada> origens = List.of(new Coordenada(-20.4697, -54.6201));
        List<Coordenada> destinos = List.of(new Coordenada(-22.2233, -54.8083));

        double custoEuc = builderEuc.construir(origens, destinos).getCusto(0, 0);
        double custoCorr = builderCorr.construir(origens, destinos).getCusto(0, 0);

        assertTrue("Custo corrigido deve ser > euclidiano (sanity check)",
                custoCorr > custoEuc);
    }
}
