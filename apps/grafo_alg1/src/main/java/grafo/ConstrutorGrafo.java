package grafo;

import main.OcorrenciaIncendio;
import main.Rastreadores;
import main.RotaAcesso;
import main.UnidadeProdutiva;

import java.util.List;

public class ConstrutorGrafo {


    public ConstrutorGrafo(List<Rastreadores> rastreadores, List<Aresta> aresta, List<RotaAcesso> rota, List<UnidadeProdutiva> up, List<OcorrenciaIncendio> ocorrencia, List<Rastreadores> rastreador)
    {

        Grafo g = new Grafo();

        for(Rastreadores r: rastreadores)
        {
            g.adicionarNoOrigem(r.getId());
        }
        for(UnidadeProdutiva unidade: up)
        {
            g.adicionarNoDestino(up.getId());
        }
    }






}
