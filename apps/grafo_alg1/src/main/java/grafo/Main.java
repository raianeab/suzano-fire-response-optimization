package grafo;

import main.UnidadeProdutiva;
import main.Rastreadores;
import main.OcorrenciaIncendio;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Classe principal responsável por iniciar e coordenar a execução
 * do sistema de alocação de recursos para combate a incêndios.
 *
 * Fluxo: Excel → Objetos de Domínio → Construção do Grafo → SSP → Relatório
 *
 * @author G02
 */
public class Main {

    public static void main(String[] args) {
        try {
            LeitorDados leitor = new LeitorDados();

            // 1. Leitura dos dados do Excel
            List<UnidadeProdutiva> unidades = leitor.lerUnidadesProdutivas("data/Fazendas_MS_com_ID.xlsx");

            // 2. Mapas auxiliares para o relatório (ID → Nome legível)
            Map<Long, String> mapaNomesRastreadores = new HashMap<>();
            Map<Long, String> mapaNomesUPs = new HashMap<>();

            // Lê rastreadores uma vez só para montar o mapa de nomes
            List<Rastreadores> rastreatoresRef = leitor.lerRastreadores("data/rastreadores.xlsx");
            for (Rastreadores r : rastreatoresRef)
                mapaNomesRastreadores.put(r.getId(), r.getNome());

            for (UnidadeProdutiva up : unidades)
                mapaNomesUPs.put(up.getId(), "UP: " + up.getCodigo());

            // 3. Geração de 10 ocorrências simultâneas em UPs aleatórias
            List<OcorrenciaIncendio> ocorrencias = gerarOcorrenciasAleatorias(unidades, 10);

            String[] tiposParaProcessar = {"Avião", "Veículo 4x4", "Veículo 4x2"};
            ConstrutorGrafo construtor = new ConstrutorGrafo();
            long inicioTotal = System.currentTimeMillis();

            for (String tipo : tiposParaProcessar) {

                // Relê os rastreadores a cada tipo para garantir estoque independente por recurso
                // Avião zerado não deve afetar Veículo 4x4 — cada tipo tem seu próprio ciclo
                List<Rastreadores> rastreadores = leitor.lerRastreadores("data/rastreadores.xlsx");

                // 4. Demanda alta para forçar complementação entre rastreadores:
                // Avião: demanda 5, maior estoque individual é 3 → precisa de 2 rastreadores
                // Veículo 4x4: demanda 10, maior estoque individual é 8 → precisa de 2 rastreadores
                // Veículo 4x2: demanda 8, maior estoque individual é 7 → precisa de 2 rastreadores
                int qtdNecessaria;
                if (tipo.equals("Avião")) {
                    qtdNecessaria = 5;
                } else if (tipo.equals("Veículo 4x4")) {
                    qtdNecessaria = 10;
                } else {
                    qtdNecessaria = 8;
                }

                for (OcorrenciaIncendio oc : ocorrencias)
                    oc.adicionarRecurso(tipo, qtdNecessaria);

                System.out.println("\n--- Iniciando Alocação: " + tipo + " (demanda por UP: " + qtdNecessaria + ") ---");
                long inicioCiclo = System.currentTimeMillis();

                // 5. Construção do grafo — um por tipo de recurso
                List<Grafo> grafos = construtor.construirGrafos(rastreadores, ocorrencias);

                if (grafos != null && !grafos.isEmpty()) {
                    // 6. Execução do SSP — minimiza custo logístico total
                    SSP ssp = new SSP();
                    ResultadoAlocacao resultado = ssp.executar(grafos.get(0), rastreadores, tipo);

                    // 7. Relatório com nomes legíveis
                    resultado.imprimirComNomes(tipo, mapaNomesRastreadores, mapaNomesUPs);
                } else {
                    System.out.println("Aviso: Nenhum grafo gerado para " + tipo + ". Verifique o estoque no Excel.");
                }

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

    /**
     * Gera uma lista de ocorrências de incêndio em UPs aleatórias.
     * As UPs são embaralhadas para evitar duplicatas.
     *
     * @param unidades lista de unidades produtivas disponíveis
     * @param quantidade número de ocorrências a gerar
     * @return lista de ocorrências criadas
     */
    private static List<OcorrenciaIncendio> gerarOcorrenciasAleatorias(
            List<UnidadeProdutiva> unidades, int quantidade) {

        String[] severidades = {"Alta", "Média", "Baixa"};
        String[] tipos = {"Subterrâneo", "Florestal", "Superficial"};
        Random random = new Random();

        List<UnidadeProdutiva> embaralhadas = new ArrayList<>(unidades);
        Collections.shuffle(embaralhadas, random);

        List<OcorrenciaIncendio> ocorrencias = new ArrayList<>();
        for (int i = 0; i < Math.min(quantidade, embaralhadas.size()); i++) {
            UnidadeProdutiva up = embaralhadas.get(i);
            ocorrencias.add(new OcorrenciaIncendio(
                    up.getId(),
                    severidades[random.nextInt(severidades.length)],
                    tipos[random.nextInt(tipos.length)],
                    "Ativo",
                    LocalDateTime.now(),
                    up.getLatitude(),
                    up.getLongitude(),
                    up
            ));
        }
        return ocorrencias;
    }
}
