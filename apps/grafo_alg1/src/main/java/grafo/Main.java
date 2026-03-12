package grafo;
import main.*;
import java.time.LocalDateTime;
import java.util.*;
public class Main {
    public static void main(String[] args) {
        try {
            LeitorDados leitor = new LeitorDados();
            List<UnidadeProdutiva> unidades = leitor.lerUnidadesProdutivas("data/Fazendas_MS_com_ID.xlsx");
            List<Rastreadores> rastreadores = leitor.lerRastreadores("data/rastreadores.xlsx");

            Map<Long, String> mapaNomesRastreadores = new HashMap<>();

            for (Rastreadores r : rastreadores)
                mapaNomesRastreadores.put(r.getId(), r.getNome());

            Map<Long, String> mapaNomesUPs = new HashMap<>();

            for (UnidadeProdutiva up : unidades)
                mapaNomesUPs.put(up.getId(), "UP: " + up.getCodigo());

            String[] tiposParaProcessar = {"Avião", "Veículo 4x4", "Veículo 4x2"};

            ConstrutorGrafo construtor = new ConstrutorGrafo();

            long inicioTotal = System.currentTimeMillis();

            for (String tipo : tiposParaProcessar) {
                List<OcorrenciaIncendio> ocorrenciasDestaRodada = new ArrayList<>();

                if (!unidades.isEmpty()) {
                    UnidadeProdutiva up = unidades.get(200);
                    OcorrenciaIncendio oc = new OcorrenciaIncendio(
                            up.getId(), "Alta", "Subterrâneo", "Ativo",
                            LocalDateTime.now(), up.getLatitude(), up.getLongitude(), up
                    );

                    int qtdNecessaria = tipo.equals("Veículo 4x4") ? 2 : 1;
                    oc.adicionarRecurso(tipo, qtdNecessaria);
                    ocorrenciasDestaRodada.add(oc);
                }

                System.out.println("\n--- Iniciando Alocação: " + tipo + " ---");
                long inicioCiclo = System.currentTimeMillis();

                List<Grafo> grafos = construtor.construirGrafos(rastreadores, ocorrenciasDestaRodada);

                if (grafos != null && !grafos.isEmpty()) {
                    SSP ssp = new SSP();
                    ResultadoAlocacao resultado = ssp.executar(grafos.get(0));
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
