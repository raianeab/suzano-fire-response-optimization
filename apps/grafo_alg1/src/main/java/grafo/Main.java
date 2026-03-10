package grafo;

import main.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {

        // 1. Lê o arquivo
        // Por enquanto o arquivo é esse mas o João fez outro então sera alterado
        LeitorDados leitor = new LeitorDados();
        List<UnidadeProdutiva> unidades = leitor.lerUnidadesProdutivas("data/ups.xlsx");

        // 2. rastreadores
        // Trocar essa parte, só pra teste por enquanto
        List<Rastreadores> rastreadores = new ArrayList<>();

        // 3. Carrega ou cria rotas
        // Trocar essa parte, só pra teste por enquanto
        List<RotaAcesso> rotas = new ArrayList<>();

        // 4. Cria ocorrências
        // também só pra testes, as ocorrências devem ser puxadas do front
        List<OcorrenciaIncendio> ocorrencias = new ArrayList<>();

        OcorrenciaIncendio oc1 = new OcorrenciaIncendio(
                1L, "Alta", "Florestal", "Detectado",
                LocalDateTime.now(), -21.7945, -48.1759, unidades.get(0)
        );
        oc1.adicionarRecurso("VeiculoTerrestre", 2);
        oc1.adicionarRecurso("RecursoAereo", 1);
        ocorrencias.add(oc1);

        OcorrenciaIncendio oc2 = new OcorrenciaIncendio(
                2L, "Média", "Copa", "Detectado",
                LocalDateTime.now(), -21.8500, -48.2000, unidades.get(1)
        );
        oc2.adicionarRecurso("VeiculoTerrestre", 1);
        ocorrencias.add(oc2);

        // 5. Constrói os grafos
        ConstrutorGrafo construtor = new ConstrutorGrafo();
        List<Grafo> grafos = construtor.construirGrafos(rastreadores, ocorrencias, rotas);

        // 6. Roda o SSP para cada grafo e imprime o resultado
        for (Grafo g : grafos) {
            SSP ssp = new SSP();
            ResultadoAlocacao resultado = ssp.executar(g);
            resultado.imprimir();
        }
    }
}
