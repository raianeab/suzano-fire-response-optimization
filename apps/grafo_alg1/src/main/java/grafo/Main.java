package grafo;

import main.*;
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
            List<Rastreadores> rastreadores = leitor.lerRastreadores("data/rastreadores.xlsx");

            // 2. Mapas auxiliares para o relatório (ID → Nome legível)
            Map<Long, String> mapaNomesRastreadores = new HashMap<>();
            for (Rastreadores r : rastreadores)
                mapaNomesRastreadores.put(r.getId(), r.getNome());

            Map<Long, String> mapaNomesUPs = new HashMap<>();
            for (UnidadeProdutiva up : unidades)
                mapaNomesUPs.put(up.getId(), "UP: " + up.getCodigo());

            // 3. Tipos de recursos processados — cada tipo gera um grafo independente
            String[] tiposParaProcessar = {"Avião", "Veículo 4x4", "Veículo 4x2"};

            ConstrutorGrafo construtor = new ConstrutorGrafo();
            long inicioTotal = System.currentTimeMillis();

            for (String tipo : tiposParaProcessar) {

                // 4. Criação de duas ocorrências simultâneas para teste
                // Em produção, as ocorrências virão do front via JSON
                List<OcorrenciaIncendio> ocorrenciasDestaRodada = new ArrayList<>();

                UnidadeProdutiva up1 = unidades.get(200);
                UnidadeProdutiva up2 = unidades.get(100);

                OcorrenciaIncendio oc1 = new OcorrenciaIncendio(
                        up1.getId(), "Alta", "Subterrâneo", "Ativo",
                        LocalDateTime.now(), up1.getLatitude(), up1.getLongitude(), up1
                );
                OcorrenciaIncendio oc2 = new OcorrenciaIncendio(
                        up2.getId(), "Média", "Florestal", "Ativo",
                        LocalDateTime.now(), up2.getLatitude(), up2.getLongitude(), up2
                );

                int qtdNecessaria = tipo.equals("Veículo 4x4") ? 2 : 1;
                oc1.adicionarRecurso(tipo, qtdNecessaria);
                oc2.adicionarRecurso(tipo, qtdNecessaria);

                ocorrenciasDestaRodada.add(oc1);
                ocorrenciasDestaRodada.add(oc2);

                System.out.println("\n--- Iniciando Alocação: " + tipo + " ---");
                long inicioCiclo = System.currentTimeMillis();

                // 5. Construção do grafo — um por tipo de recurso
                List<Grafo> grafos = construtor.construirGrafos(rastreadores, ocorrenciasDestaRodada);

                if (grafos != null && !grafos.isEmpty()) {
                    // 6. Execução do SSP — minimiza custo logístico total
                    SSP ssp = new SSP();
                    ResultadoAlocacao resultado = ssp.executar(grafos.get(0));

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
}
