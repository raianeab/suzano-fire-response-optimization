# Estrutura do Grafo e Algoritmo — Min-Cost Flow (SSP)

A fundamentação matemática completa — variáveis, parâmetros, função objetivo, restrições e índices de custo e prioridade — está documentada em [`/artefatos/modelagem_matematica.md`].


## 1. Estrutura de Dados do Grafo

O problema é modelado como um **grafo bipartido direcionado** `G = (V, E)`, onde os nós à esquerda são rastreadores (oferta) e os nós à direita são UPs (Unidades Produtivas) com ocorrência ativa (demanda). Cada aresta representa a conexão direta entre um rastreador e uma UP, com custo calculado pela distância geográfica entre eles.

Essa estrutura foi escolhida porque a decisão central do problema é sempre "de qual rastreador sai qual recurso, em qual quantidade, para qual UP", o que mapeia diretamente para um problema de fluxo em rede bipartida.

### 1.1 Classes utilizadas

As classes do domínio (`/apps/dominio`) são usadas diretamente na construção do grafo:

| Classe do domínio | Papel no grafo |
|---|---|
| `Rastreadores` | Nó de origem — carrega disponibilidade de recursos por subtipo e coordenadas geográficas |
| `UnidadeProdutiva` | Nó de destino — carrega coordenadas geográficas e hierarquia territorial |
| `OcorrenciaIncendio` | Associa uma UP a um foco ativo; fornece demanda por recurso e coordenadas |

O algoritmo é executado uma vez para cada subtipo de recurso presente nas ocorrências ativas (`Avião`, `Helicóptero`, `Veículo 4x4`, etc.), pois cada tipo possui oferta e demanda independentes e não é substituível pelos demais.

A classe `RotaAcesso` foi removida do fluxo do algoritmo. A distância entre rastreador e UP é calculada diretamente pela fórmula de Haversine a partir das coordenadas geográficas de cada entidade, eliminando a necessidade de rotas pré-cadastradas.

### 1.2 Arestas

Cada aresta `(i, j)` com `i` sendo o rastreador e `j` a UP carrega, por tipo de recurso `R`:
```java
class Aresta (Rastreadores i, UnidadeProdutiva j) {
    long   rastreadorId;
    long   upId;
    double custoLogistico;   // distância em km calculada pelo Haversine
    int    capacidade;       // disponibilidade do rastreador para o tipo de recurso
    int    fluxo;            // f_ij^R, preenchido pelo algoritmo
}
```


## 2. Leitura dos Dados de Entrada

Os dados de entrada são lidos via `LeitorDados.java` a partir de arquivos `.xlsx` fornecidos pelo parceiro Suzano:

| Arquivo | Conteúdo | Colunas |
|---|---|---|
| `Fazendas_MS_com_ID.xlsx` | Unidades Produtivas | UP, Fazenda, Área (ha), Núcleo, X, Y |
| `rastreadores.xlsx` | Rastreadores e recursos disponíveis | Nome, ID, X, Y, Avião, Helicóptero, Brigadista Fixo, Brigadista Spot, Veículo Pipa Fixo, Veículo Pipa Spot, Veículo 4x2, Veículo Multi Uso, Veículo 4x4 |

As ocorrências de incêndio são criadas em tempo de execução pelo operador via interface, não sendo lidas de arquivo.


## 3. Construção do Grafo

Um grafo é construído para cada tipo de recurso presente nas ocorrências ativas. O `ConstrutorGrafo` percorre todos os pares rastreador–ocorrência e cria uma aresta direta para cada par válido:
```java
public Grafo construirGrafoIndividual(List rastreadores,
                                      List ocorrencias,
                                      String tipoRecurso) {
    Grafo g = new Grafo();

    // Nós de origem — rastreadores ativos com o recurso disponível
    for (Rastreadores r : rastreadores) {
        if ("Ativo".equals(r.getStatus()) && r.getDisponibilidade(tipoRecurso) > 0)
            g.adicionarNoOrigem(r.getId());
    }

    // Nós de destino — ocorrências com demanda do tipo de recurso
    for (OcorrenciaIncendio oc : ocorrencias) {
        int demanda = oc.getDemanda(tipoRecurso);
        if (demanda > 0)
            g.adicionarNoDestino(oc.getId(), demanda);
    }

    // Arestas — conexão direta com distância Haversine
    for (Rastreadores r : rastreadores) {
        if (!"Ativo".equals(r.getStatus()) || r.getDisponibilidade(tipoRecurso) <= 0) continue;
        for (OcorrenciaIncendio oc : ocorrencias) {
            if (oc.getDemanda(tipoRecurso) <= 0) continue;
            double dist = calcularHaversine(r.getLatitude(), r.getLongitude(),
                                            oc.getLatitude(), oc.getLongitude());
            g.adicionarAresta(r.getId(), oc.getId(), dist, r.getDisponibilidade(tipoRecurso));
        }
    }

    return g;
}
```


## 4. Algoritmo — Successive Shortest Paths (SSP)

### 4.1 Por que SSP

O SSP é um algoritmo clássico da literatura para resolução de problemas de **Fluxo de Custo Mínimo** (Ahuja, Magnanti e Orlin, 1993), que é exatamente a classe do problema modelado. Vantagens diretas para este caso:

- Estrutura compatível com o grafo bipartido construído;
- Pelo Teorema da Integralidade de Fluxo, produz soluções naturalmente inteiras quando capacidades e demandas são inteiras — sem necessidade de variáveis binárias;
- Complexidade polinomial, viável para execução em tempo real.

### 4.2 Simplificações justificadas

A implementação do SSP foi simplificada em relação à formulação geral da literatura por duas razões:

**Dijkstra sem Bellman-Ford e sem potenciais de Johnson:** A formulação geral do SSP usa Bellman-Ford na primeira iteração para calcular potenciais de Johnson, garantindo custos não-negativos no grafo residual. Nesta implementação, como o grafo é bipartido com um único nível de arestas (rastreador → UP) e não há priorização entre ocorrências, o algoritmo nunca precisa desfazer uma alocação já feita. Portanto, arestas reversas nunca são criadas e custos negativos nunca ocorrem, tornando Bellman-Ford e potenciais de Johnson desnecessários.

**Dijkstra simplificado para grafo bipartido:** Como o caminho entre qualquer rastreador e qualquer UP tem exatamente uma aresta, o Dijkstra se reduz a encontrar a aresta de menor custo para o nó de destino:
```java
public Aresta menorCaminho(Grafo g, long destinoId) {
    Aresta melhor = null;
    double menorCusto = Double.MAX_VALUE;

    for (No origem : g.getNosOrigem()) {
        for (Aresta aresta : origem.getArestas()) {
            if (aresta.getUpId() != destinoId) continue;
            if (aresta.getCapacidadeResidual() <= 0) continue;
            if (aresta.getCustoLogistico() < menorCusto) {
                menorCusto = aresta.getCustoLogistico();
                melhor = aresta;
            }
        }
    }
    return melhor;
}
```

### 4.3 Implementação do SSP
```java
public ResultadoAlocacao executar(Grafo g) {
    ResultadoAlocacao resultado = new ResultadoAlocacao();

    while (g.temDemandaInsatisfeita()) {
        boolean enviouFluxo = false;

        for (No destino : g.getNosDestino()) {
            if (destino.getDemanda() <= 0) continue;

            Aresta aresta = dijkstra.menorCaminho(g, destino.getId());
            if (aresta == null) continue;
            if (aresta.getCapacidadeResidual() <= 0) continue;

            int fluxo = Math.min(aresta.getCapacidadeResidual(), destino.getDemanda());
            aresta.setFluxo(aresta.getFluxo() + fluxo);
            destino.setDemanda(destino.getDemanda() - fluxo);
            resultado.adicionarAlocacao(aresta.getRastreadorId(), aresta.getUpId(), fluxo);
            resultado.registrarDistancia(aresta.getRastreadorId(), aresta.getUpId(), aresta.getCustoLogistico());

            enviouFluxo = true;
        }

        if (!enviouFluxo) break;
    }

    return resultado;
}
```

### 4.4 Estrutura de arquivos
```
/apps/grafo_alg1/src/main/java/grafo/
|-- Grafo.java                # Estrutura do grafo bipartido
|-- No.java                   # Vértice com oferta/demanda
|-- Aresta.java               # Aresta com custo, capacidade e fluxo
|-- Dijkstra.java             # Busca da aresta de menor custo para o nó de destino
|-- SSP.java                  # Implementação do Successive Shortest Paths
|-- ConstrutorGrafo.java      # Construção do grafo a partir dos dados do domínio
|-- LeitorDados.java          # Leitura dos arquivos xlsx do parceiro
|-- NormalizadorMinMax.java   # Utilitário de normalização (disponível para uso futuro)
|-- ResultadoAlocacao.java    # Estrutura de saída com alocações e distâncias
|-- Main.java                 # Ponto de entrada — execução do algoritmo
```


## 5. Testes e Resultados

### 5.1 Testes unitários

Testes unitários foram implementados em `/apps/grafo_alg1/src/test/java/grafo/` cobrindo os três componentes principais:

| Classe de teste | O que verifica |
|---|---|
| `ConstrutorGrafoTest` | Geração correta do número de grafos por tipo de recurso; exclusão de rastreadores sem o recurso necessário |
| `DijkstraTest` | Seleção da aresta de menor custo; comportamento com capacidade zero; comportamento sem arestas |
| `SSPTest` | Alocação correta quando demanda é satisfeita; alocação parcial quando capacidade é insuficiente; alocação para múltiplas ocorrências simultâneas |

Todos os testes realizados passaram sem erros.

### 5.2 Resultados com dados reais

Execução realizada com os dados fornecidos pelo parceiro Suzano (`Fazendas_MS_com_ID.xlsx`) e rastreadores gerados pelo grupo como caso de teste (`rastreadores.xlsx`), simulando **duas ocorrências simultâneas** — UP de índice 200 (`C2DO`) e UP de índice 100 (`C1EL`) — cada uma com demanda de 1 Avião, 2 Veículos 4x4 e 1 Veículo 4x2:
```
--- Iniciando Alocação: Avião ---
RELATÓRIO DE LOGÍSTICA - RECURSO: AVIÃO
🚛 Rastreador Espingarda  ➔  📍 CÓDIGO UP: UP: C2DO  | Qtd: 1 | Dist: 172,91 km
🚛 Rastreador IPUÃ        ➔  📍 CÓDIGO UP: UP: C1EL  | Qtd: 1 | Dist: 165,47 km
Tempo de execução (Avião): 9 ms

--- Iniciando Alocação: Veículo 4x4 ---
RELATÓRIO DE LOGÍSTICA - RECURSO: VEÍCULO 4X4
🚛 Rastreador Espingarda  ➔  📍 CÓDIGO UP: UP: C2DO  | Qtd: 2 | Dist: 172,91 km
🚛 Rastreador IPUÃ        ➔  📍 CÓDIGO UP: UP: C1EL  | Qtd: 2 | Dist: 165,47 km
Tempo de execução (Veículo 4x4): 2 ms

--- Iniciando Alocação: Veículo 4x2 ---
RELATÓRIO DE LOGÍSTICA - RECURSO: VEÍCULO 4X2
🚛 Rastreador Espingarda  ➔  📍 CÓDIGO UP: UP: C2DO  | Qtd: 1 | Dist: 172,91 km
🚛 Rastreador IPUÃ        ➔  📍 CÓDIGO UP: UP: C1EL  | Qtd: 1 | Dist: 165,47 km
Tempo de execução (Veículo 4x2): 1 ms

Tempo total de execução: 14 ms
```

O algoritmo alocou corretamente cada rastreador para a ocorrência mais próxima — Espingarda para C2DO (172,91 km) e IPUÃ para C1EL (165,47 km) — demonstrando que o SSP minimiza o custo logístico total ao escolher sempre o caminho de menor distância disponível em cada iteração. O tempo total de 14 ms demonstra viabilidade para uso em tempo real com múltiplas ocorrências simultâneas.

### 5.3 Comparação com Network Simplex

A comparação com o algoritmo 2 (Network Simplex) será realizada após sua implementação em `/apps/grafo_alg2`.

## 6. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.
