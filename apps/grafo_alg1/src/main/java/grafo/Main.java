package grafo;

import main.*;
import java.time.LocalDateTime;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        try {
            LeitorDados leitor = new LeitorDados();
            
            // 1. Carregamento dos dados do Excel
            List<UnidadeProdutiva> unidades = leitor.lerUnidadesProdutivas("data/Fazendas_MS_com_ID.xlsx");
            List<Rastreadores> rastreadores = leitor.lerRastreadores("data/rastreadores.xlsx");

            // 2. Mapas para o relatório (IDs para Nomes)
            Map<Long, String> mapaNomesRastreadores = new HashMap<>();
            for (Rastreadores r : rastreadores) {
                mapaNomesRastreadores.put(r.getId(), r.getNome());
            }

            Map<Long, String> mapaNomesUPs = new HashMap<>();
            for (UnidadeProdutiva up : unidades) {
                // AQUI: Mapeamos o ID real da UP para o Código dela
                mapaNomesUPs.put(up.getId(), "UP: " + up.getCodigo());
            }

            // 3. Definição dos recursos para o loop
            String[] tiposParaProcessar = {"Avião", "Veículo 4x4", "Veículo 4x2"};
            ConstrutorGrafo construtor = new ConstrutorGrafo();

            for (String tipo : tiposParaProcessar) {
                List<OcorrenciaIncendio> ocorrenciasDestaRodada = new ArrayList<>();
                
                if (!unidades.isEmpty()) {
                    // Seleciona a UP (ex: índice 200)
                    UnidadeProdutiva up = unidades.get(200); 
                    
                    // CORREÇÃO DO ID: 
                    // Em vez de System.currentTimeMillis(), usamos o ID da própria UP.
                    // Assim, o ID do destino no Grafo será EXATAMENTE o que está no mapaNomesUPs.
                    OcorrenciaIncendio oc = new OcorrenciaIncendio(
                        up.getId(), // ID fixo e sincronizado
                        "Alta", 
                        "Fogo", 
                        "Ativo",
                        LocalDateTime.now(), 
                        up.getLatitude(), 
                        up.getLongitude(), 
                        up
                    );
                    
                    int qtdNecessaria = tipo.equals("Veículo 4x4") ? 2 : 1;
                    oc.adicionarRecurso(tipo, qtdNecessaria);
                    ocorrenciasDestaRodada.add(oc);
                }

                System.out.println("\n--- Iniciando Alocação: " + tipo + " ---");

                // 4. Construção do Grafo (Usando a lista de rastreadores original para cada rodada)
                List<Grafo> grafos = construtor.construirGrafos(rastreadores, ocorrenciasDestaRodada, new ArrayList<>());

                if (grafos != null && !grafos.isEmpty()) {
                    SSP ssp = new SSP();
                    // Executa no grafo do recurso atual
                    ResultadoAlocacao resultado = ssp.executar(grafos.get(0));

                    // 5. Impressão do Relatório (Agora o ID vai bater e mostrar o Código!)
                    resultado.imprimirComNomes(tipo, mapaNomesRastreadores, mapaNomesUPs);
                } else {
                    System.out.println("Aviso: Nenhum grafo gerado para " + tipo + ". Verifique o estoque no Excel.");
                }
            }

        } catch (Exception e) {
            System.err.println("Erro na execução: " + e.getMessage());
            e.printStackTrace();
        }
    }
}