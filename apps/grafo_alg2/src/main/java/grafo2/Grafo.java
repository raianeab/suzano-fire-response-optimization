package grafo2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa o grafo de fluxo de custo mínimo para alocação de recursos
 * a ocorrências de incêndio.
 *
 * O grafo é bipartido e direcionado:
 *  - Nós de origem: Rastreadores ativos (oferta de recursos)
 *  - Nós de destino: OcorrenciaIncendio (demanda de um tipo específico de recurso)
 *
 * Um grafo é construído por tipo de recurso — para cada tipo presente na
 * ocorrência, o Main cria um grafo independente e o Network Simplex
 * é executado uma vez por grafo.
 *
 * O campo tipoRecurso identifica para qual tipo de recurso este grafo foi montado
 * (ex: "VeiculoTerrestre", "RecursoAereo", "Equipamento").
 *
 * @author G02
 * @version 1.0
 */
public class Grafo {

    /** Tipo de recurso para o qual este grafo foi construído. */
    private final String tipoRecurso;

    /** Nós de origem (Rastreadores ativos). */
    private final List<No> nosOrigem;

    /** Nós de destino (OcorrenciaIncendio com demanda > 0 para este recurso). */
    private final List<No> nosDestino;

    /** Todos os nós do grafo (origem + destino + artificiais) indexados por id. */
    private final Map<Long, No> nosPorId;

    /** Todas as arestas do grafo (diretas + reversas + artificiais). */
    private final List<Aresta> arestas;

    /** Contador para geração de ids de arestas. */
    private long proximoIdAresta;

    // -------------------------------------------------------------------------
    // Construtor
    // -------------------------------------------------------------------------

    /**
     * Cria um novo grafo para o tipo de recurso especificado.
     *
     * @param tipoRecurso tipo de recurso que este grafo representa
     */
    public Grafo(String tipoRecurso) {
        this.tipoRecurso = tipoRecurso;
        this.nosOrigem = new ArrayList<>();
        this.nosDestino = new ArrayList<>();
        this.nosPorId = new HashMap<>();
        this.arestas = new ArrayList<>();
        this.proximoIdAresta = 0;
    }

    // -------------------------------------------------------------------------
    // Adição de nós
    // -------------------------------------------------------------------------

    /**
     * Adiciona um nó de origem ao grafo (Rastreador ativo).
     * A demanda de oferta é definida via {@link No#setDemanda(int)}.
     *
     * @param rastreadorId id do rastreador no domínio
     */
    public void adicionarNoOrigem(long rastreadorId) {
        No no = new No(rastreadorId);
        nosOrigem.add(no);
        nosPorId.put(rastreadorId, no);
    }

    /**
     * Adiciona um nó de destino ao grafo (OcorrenciaIncendio).
     *
     * @param ocorrenciaId id da ocorrência no domínio
     * @param demanda      quantidade do recurso necessária
     */
    public void adicionarNoDestino(long ocorrenciaId, int demanda) {
        No no = new No(ocorrenciaId, demanda, No.Tipo.DESTINO);
        nosDestino.add(no);
        nosPorId.put(ocorrenciaId, no);
    }

    /**
     * Adiciona um nó artificial ao grafo (usado pelo InicializadorRede).
     *
     * @param idArtificial id único do nó artificial
     * @return o nó artificial criado
     */
    public No adicionarNoArtificial(long idArtificial) {
        No no = new No(idArtificial, 0, No.Tipo.ARTIFICIAL);
        nosPorId.put(idArtificial, no);
        return no;
    }

    // -------------------------------------------------------------------------
    // Adição de arestas
    // -------------------------------------------------------------------------

    /**
     * Adiciona uma aresta direta entre Rastreador e OcorrenciaIncendio.
     * Cria automaticamente a aresta reversa para o grafo residual.
     *
     * @param rastreadorId   id do rastreador (nó de origem)
     * @param ocorrenciaId   id da ocorrência (nó de destino)
     * @param custoLogistico custo logístico normalizado da rota
     * @param capacidade     quantidade máxima do recurso alocável por esta rota
     */
    public void adicionarAresta(long rastreadorId, long ocorrenciaId,
                                 double custoLogistico, int capacidade) {
        No origem = nosPorId.get(rastreadorId);
        No destino = nosPorId.get(ocorrenciaId);
        if (origem == null || destino == null) return;

        Aresta direta = new Aresta(
                proximoIdAresta++, origem, destino, custoLogistico, 0, capacidade);
        arestas.add(direta);
        origem.adicionarAresta(direta);

        Aresta reversa = new Aresta(proximoIdAresta++, destino, origem, direta);
        arestas.add(reversa);
        destino.adicionarAresta(reversa);
    }

    /**
     * Adiciona uma aresta artificial (usada pelo InicializadorRede — Big-M).
     * Não cria aresta reversa.
     *
     * @param origem         nó de origem
     * @param destino        nó de destino
     * @param custoLogistico custo Big-M
     * @param capacidade     capacidade da aresta artificial
     * @return a aresta artificial criada
     */
    public Aresta adicionarArestaArtificial(No origem, No destino,
                                             double custoLogistico, int capacidade) {
        Aresta art = new Aresta(
                proximoIdAresta++, origem, destino, custoLogistico, 0, capacidade);
        arestas.add(art);
        origem.adicionarAresta(art);
        return art;
    }

    // -------------------------------------------------------------------------
    // Consultas
    // -------------------------------------------------------------------------

    /**
     * Retorna o nó pelo seu id.
     *
     * @param id id do nó
     * @return nó correspondente, ou null se não existir
     */
    public No getNoPorId(long id) {
        return nosPorId.get(id);
    }

    /**
     * Retorna a lista de nós de origem (Rastreadores).
     *
     * @return lista de nós de origem
     */
    public List<No> getNosOrigem() {
        return Collections.unmodifiableList(nosOrigem);
    }

    /**
     * Retorna a lista de nós de destino (OcorrenciaIncendio).
     *
     * @return lista de nós de destino
     */
    public List<No> getNosDestino() {
        return Collections.unmodifiableList(nosDestino);
    }

    /**
     * Retorna todos os nós do grafo (origem + destino + artificiais).
     *
     * @return coleção de todos os nós
     */
    public Iterable<No> getTodosNos() {
        return nosPorId.values();
    }

    /**
     * Retorna todas as arestas do grafo.
     *
     * @return lista de todas as arestas
     */
    public List<Aresta> getArestas() {
        return Collections.unmodifiableList(arestas);
    }

    /**
     * Retorna o número total de nós no grafo.
     *
     * @return quantidade de nós
     */
    public int getNumNos() {
        return nosPorId.size();
    }

    /**
     * Retorna o tipo de recurso para o qual este grafo foi construído.
     *
     * @return tipo de recurso
     */
    public String getTipoRecurso() {
        return tipoRecurso;
    }

    /**
     * Verifica se o grafo está balanceado (soma das demandas = 0).
     *
     * @return true se balanceado
     */
    public boolean isBalanceado() {
        int soma = 0;
        for (No n : nosPorId.values()) {
            soma += n.getDemanda();
        }
        return soma == 0;
    }

    /**
     * Calcula o custo total do fluxo atual, desconsiderando arestas artificiais e reversas.
     *
     * @return custo total da alocação
     */
    public double custoTotal() {
        double total = 0;
        for (Aresta a : arestas) {
            if (!a.isReversa() && a.getCustoLogistico() < InicializadorRede.BIG_M) {
                total += a.getCustoLogistico() * a.getFluxo();
            }
        }
        return total;
    }

    @Override
    public String toString() {
        return "Grafo{tipoRecurso=" + tipoRecurso +
               ", nos=" + nosPorId.size() +
               ", arestas=" + arestas.size() + "}";
    }
}