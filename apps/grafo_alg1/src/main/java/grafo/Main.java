package grafo;

import main.UnidadeProdutiva;
import main.Rastreadores;
import main.OcorrenciaIncendio;
import java.time.LocalDateTime;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Classe principal responsável por iniciar e coordenar a execução
 * do sistema de alocação de recursos para combate a incêndios.
 *
 * Fluxo: Excel → Objetos de Domínio → Construção do Grafo → SSP → Relatório
 *
 * As ocorrências utilizadas na validação são fixas e reprodutíveis —
 * qualquer execução com os mesmos arquivos de entrada produz o mesmo resultado.
 *
 * @author G02
 */
public class Main {

    /**
     * Códigos das UPs utilizadas na validação documentada.
     * Fixados para garantir reprodutibilidade do experimento.
     */
    private static final String[] CODIGOS_UPS_VALIDACAO = {
            "C1CH", "T1CE", "T2AC", "T3BB", "T3BH", "T6A1", "T6CN", "T6CV", "T8BC", "T8BI"
    };

    public static void main(String[] args) {
        try {
            LeitorDados leitor = new LeitorDados();

            // 1. Leitura dos dados do Excel
            String fazendasPath = resolverArquivoDados(
                    "Fazendas_MS_com_ID.xlsx",
                    "data/Fazendas_MS_com_ID.xlsx",
                    "apps/grafo_alg1/data/Fazendas_MS_com_ID.xlsx",
                    "apps/grafo_alg2/data/Fazendas_MS_com_ID.xlsx"
            );
            String rastreadoresPath = resolverArquivoDados(
                    "rastreadores.xlsx",
                    "data/rastreadores.xlsx",
                    "apps/grafo_alg1/data/rastreadores.xlsx",
                    "apps/grafo_alg2/data/rastreadores.xlsx"
            );

            List<UnidadeProdutiva> unidades = leitor.lerUnidadesProdutivas(fazendasPath);

            // 2. Mapas auxiliares para o relatório (ID → Nome legível)
            Map<Long, String> mapaNomesRastreadores = new HashMap<>();
            Map<Long, String> mapaNomesUPs = new HashMap<>();

            List<Rastreadores> rastreatoresRef = leitor.lerRastreadores(rastreadoresPath);
            for (Rastreadores r : rastreatoresRef)
                mapaNomesRastreadores.put(r.getId(), r.getNome());

            for (UnidadeProdutiva up : unidades)
                mapaNomesUPs.put(up.getId(), "UP: " + up.getCodigo());

            // 3. Ocorrências fixas para validação reprodutível
            List<OcorrenciaIncendio> ocorrencias = gerarOcorrenciasFixas(unidades);

            String[] tiposParaProcessar = {"Avião", "Veículo 4x4", "Veículo 4x2"};
            ConstrutorGrafo construtor = new ConstrutorGrafo();
            long inicioTotal = System.currentTimeMillis();

            for (String tipo : tiposParaProcessar) {

                // Relê os rastreadores a cada tipo para garantir estoque independente por recurso
                List<Rastreadores> rastreadores = leitor.lerRastreadores(rastreadoresPath);

                int qtdNecessaria;
                if (tipo.equals("Avião")) {
                    qtdNecessaria = 5;
                } else if (tipo.equals("Veículo 4x4")) {
                    qtdNecessaria = 10;
                } else {
                    qtdNecessaria = 8;
                }

                // Define a demanda do tipo atual nas ocorrências
                for (OcorrenciaIncendio oc : ocorrencias)
                    oc.adicionarRecurso(tipo, qtdNecessaria);

                System.out.println("\n--- Iniciando Alocação: " + tipo + " (demanda por UP: " + qtdNecessaria + ") ---");
                long inicioCiclo = System.currentTimeMillis();

                // 4. Constrói o grafo diretamente para o tipo atual —
                // evita o problema de grafos.get(0) retornar o grafo de outro tipo
                // quando as ocorrências acumulam múltiplos tipos de recurso
                Grafo grafo = construtor.construirGrafoIndividual(rastreadores, ocorrencias, tipo);

                // 5. Execução do SSP — minimiza custo logístico total
                SSP ssp = new SSP();
                ResultadoAlocacao resultado = ssp.executar(grafo, rastreadores, tipo);

                // 6. Relatório com nomes legíveis
                resultado.imprimirComNomes(tipo, mapaNomesRastreadores, mapaNomesUPs);

                long fimCiclo = System.currentTimeMillis();
                System.out.println("Tempo de execução (" + tipo + "): " + (fimCiclo - inicioCiclo) + " ms");
            }

            long fimTotal = System.currentTimeMillis();
            System.out.println("\nTempo total de execução: " + (fimTotal - inicioTotal) + " ms");

        } catch (Exception e) {
            System.err.println("Erro na execução: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String resolverArquivoDados(String nomeAmigavel, String... candidatosRelativos) {
        for (String rel : candidatosRelativos) {
            Path p = Paths.get(rel).toAbsolutePath().normalize();
            if (Files.exists(p)) return p.toString();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Arquivo de dados não encontrado: ").append(nomeAmigavel).append(System.lineSeparator());
        sb.append("Tentativas:").append(System.lineSeparator());
        for (String rel : candidatosRelativos) {
            sb.append("- ").append(Paths.get(rel).toAbsolutePath().normalize()).append(System.lineSeparator());
        }
        throw new IllegalStateException(sb.toString());
    }

    /**
     * Gera ocorrências fixas a partir de códigos de UP pré-definidos.
     * Garante reprodutibilidade — o mesmo conjunto de ocorrências é usado
     * em toda execução, permitindo validação e comparação de resultados.
     *
     * @param unidades lista de unidades produtivas disponíveis
     * @return lista de ocorrências fixas para validação
     */
    private static List<OcorrenciaIncendio> gerarOcorrenciasFixas(List<UnidadeProdutiva> unidades) {

        Map<String, UnidadeProdutiva> upPorCodigo = new HashMap<>();
        for (UnidadeProdutiva up : unidades)
            upPorCodigo.put(up.getCodigo(), up);

        List<OcorrenciaIncendio> ocorrencias = new ArrayList<>();
        for (String codigo : CODIGOS_UPS_VALIDACAO) {
            UnidadeProdutiva up = upPorCodigo.get(codigo);
            if (up == null) {
                System.err.println("Aviso: UP com código '" + codigo + "' não encontrada no Excel.");
                continue;
            }
            ocorrencias.add(new OcorrenciaIncendio(
                    up.getId(),
                    "Alta",
                    "Florestal",
                    "Ativo",
                    LocalDateTime.of(2026, 3, 12, 10, 0),
                    up.getLatitude(),
                    up.getLongitude(),
                    up
            ));
        }
        return ocorrencias;
    }
}
