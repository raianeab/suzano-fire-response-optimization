# Estrutura do Grafo e Algoritmo — Min-Cost Flow (SSP)

A fundamentação matemática completa — variáveis, parâmetros, função objetivo, restrições e índices de custo e prioridade — está documentada em [`/artefatos/modelagem_matematica.md`].


## 1. Estrutura de Dados do Grafo

O problema é modelado como um **grafo bipartido direcionado** `G = (V, E)`, onde os nós à esquerda são clusters de rastreadores (oferta) e os nós à direita são UPs (Unidades Produtivas) com ocorrência ativa (demanda). Cada aresta representa a conexão entre um cluster e uma UP, com custo calculado pela distância entre o centroide do cluster e a UP.

Essa estrutura foi escolhida porque a decisão central do problema é sempre "de qual agrupamento de recursos sai qual unidade, para qual UP", o que mapeia diretamente para um problema de fluxo em rede bipartida.

### 1.1 Modelo de rastreador

No modelo atual, cada rastreador representa **uma unidade indivisível de um tipo específico de recurso** — um dispositivo GPS instalado em um veículo ou equipamento. Um rastreador do tipo `Avião` representa exatamente um avião disponível para alocação.

Cada rastreador pode estar em dois estados:

- **Disponível** — pode ser alocado para uma ocorrência
- **Alocado** — já está em uso em uma ocorrência ativa; não pode ser alocado novamente

O arquivo `rastreadores.xlsx` segue o formato:

| Nome | ID | X | Y | Tipo |
|---|---|---|---|---|
| Rastreador 001 | 1 | -48.595146 | -24.799225 | Avião |
| Rastreador 002 | 2 | -48.661185 | -24.726807 | Brigadista Fixo |
| Rastreador 003 | 3 | -54.702028 | -22.813620 | Veículo 4x4 |

Cada linha representa um recurso físico com sua localização geográfica atual. Os dados de rastreadores utilizados na validação foram gerados pelo grupo como caso de teste, com coordenadas sintéticas baseadas nas bases operacionais reais do parceiro com variação aleatória de 1 a 8 km — os dados reais de localização de cada veículo não estavam disponíveis no momento da validação.

### 1.2 Clusterização via DBSCAN

Antes de construir o grafo, os rastreadores são agrupados geograficamente pelo algoritmo **DBSCAN** (Density-Based Spatial Clustering of Applications with Noise). O DBSCAN agrupa rastreadores que estão dentro de um raio de **5 km** entre si, formando clusters que representam concentrações naturais de recursos no território.

Parâmetros utilizados:

- **Raio:** 5 km — distância máxima entre dois rastreadores para serem considerados vizinhos
- **minPts:** 2 — número mínimo de rastreadores para formar um cluster
- Rastreadores isolados (ruído) são encapsulados em **clusters individuais de tamanho 1**, garantindo que nenhum recurso seja descartado

O DBSCAN é executado **uma única vez ao iniciar o sistema**, com base nos rastreadores cadastrados no xlsx. Os clusters formados permanecem fixos durante toda a sessão.

### 1.3 Clusters como nós de origem

Cada cluster age como uma unidade de oferta no grafo. O custo logístico de um cluster para uma UP é calculado pela distância Haversine entre o **centroide geográfico do cluster** e a UP. A capacidade de um cluster para um tipo de recurso é a **contagem de rastreadores disponíveis** daquele tipo dentro do cluster.

### 1.4 Filtro de distância máxima por grupo

O `ConstrutorGrafo` aceita um mapa de distância máxima por grupo de recurso, configurado pelo operador via front-end. Clusters cujo centroide ultrapassa o limite não geram aresta para a ocorrência — são ignorados na alocação. Se nenhum cluster estiver dentro do limite, a ocorrência fica sem recursos e é classificada como não atendida.

Os grupos de recurso são:

- **"aereo":** Avião, Helicóptero — raio tipicamente maior por alcance operacional
- **"terrestre":** Veículo 4x4, Veículo 4x2, Veículo Pipa, Brigadista — raio menor por limitação logística

### 1.5 Classes utilizadas

| Classe | Papel no grafo |
|---|---|
| `Rastreadores` | Unidade individual de recurso — carrega tipo, coordenadas e estado de disponibilidade |
| `Cluster` | Nó de origem — agrupa rastreadores próximos, calcula centroide, gerencia alocação interna |
| `DBSCAN` | Agrupa rastreadores em clusters por proximidade geográfica |
| `UnidadeProdutiva` | Nó de destino — carrega coordenadas e hierarquia territorial |
| `OcorrenciaIncendio` | Associa uma UP a um foco ativo; fornece demanda por recurso, coordenadas e severidade |

### 1.6 Arestas

Cada aresta `(i, j)` com `i` sendo o cluster e `j` a UP carrega, por tipo de recurso `R`:

```java
class Aresta (Cluster i, UnidadeProdutiva j) {
    long   rastreadorId;     // ID do cluster (nó de origem)
    long   upId;             // ID da UP (nó de destino)
    double custoLogistico;   // distância em km entre centroide do cluster e a UP
    int    capacidade;       // rastreadores disponíveis do tipo no cluster
    int    fluxo;            // unidades já alocadas deste cluster para esta UP
}
```


## 2. Leitura dos Dados de Entrada

Os dados de entrada são lidos via `LeitorDados.java` a partir de arquivos `.xlsx`:

| Arquivo | Conteúdo | Colunas |
|---|---|---|
| `Fazendas_MS_com_ID.xlsx` | Unidades Produtivas | UP, Fazenda, Área (ha), Núcleo, X, Y |
| `rastreadores.xlsx` | Rastreadores individuais por veículo | Nome, ID, X, Y, Tipo |

As ocorrências de incêndio são criadas em tempo de execução pelo operador via interface, não sendo lidas de arquivo.


## 3. Pré-processamento — DBSCAN e Prioridade por Severidade

### 3.1 Clusterização

Ao iniciar o sistema, o DBSCAN agrupa todos os rastreadores disponíveis:

```java
DBSCAN dbscan = new DBSCAN(); // raio=5km, minPts=2
List<Cluster> clusters = dbscan.executar(rastreadores);
```

Com os dados de validação (541 rastreadores), o DBSCAN formou **12 clusters**, cada um correspondendo a uma base operacional do parceiro Suzano:

| Cluster | Rastreadores | Centroide (lat, lon) |
|---|---|---|
| 1 | 28 | (-48,6033, -24,7677) |
| 2 | 50 | (-54,7148, -22,8184) |
| 3 | 38 | (-49,1037, -16,8970) |
| 4 | 36 | (-54,0660, -24,0222) |
| 5 | 37 | (-49,4754, -16,7093) |
| 6 | 57 | (-46,4462, -16,3315) |
| 7 | 54 | (-48,2948, -17,9843) |
| 8 | 32 | (-52,3096, -15,7320) |
| 9 | 56 | (-54,3408, -15,8606) |
| 10 | 59 | (-53,6000, -17,5439) |
| 11 | 51 | (-50,0704, -17,4501) |
| 12 | 43 | (-49,7044, -15,2890) |

### 3.2 Ordenação por severidade

Antes de construir o grafo, as ocorrências são ordenadas por severidade — Alta, Média e Baixa. Essa ordenação determina a sequência em que os nós de destino são inseridos no grafo, garantindo que o SSP processe as ocorrências mais críticas primeiro e aloque os clusters mais próximos para elas.

```java
ocorrencias.sort(Comparator.comparingInt(oc -> {
    switch (oc.getSeveridade()) {
        case "Alta":  return 0;
        case "Média": return 1;
        case "Baixa": return 2;
        default:      return 3;
    }
}));
```


## 4. Construção do Grafo

Um grafo é construído para cada tipo de recurso presente nas ocorrências ativas. O `ConstrutorGrafo` percorre todos os pares cluster–ocorrência e cria uma aresta apenas quando a distância está dentro do limite configurado:

```java
public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                      List<OcorrenciaIncendio> ocorrencias,
                                      String tipoRecurso,
                                      Map<String, Double> distanciaMaximaPorGrupo) {
    Grafo g = new Grafo();

    String grupo = resolverGrupo(tipoRecurso); // "aereo" ou "terrestre"
    double distMax = Double.MAX_VALUE;
    if (distanciaMaximaPorGrupo != null && distanciaMaximaPorGrupo.containsKey(grupo))
        distMax = distanciaMaximaPorGrupo.get(grupo);

    // Nos de origem — clusters com rastreadores disponíveis do tipo
    for (Cluster c : clusters) {
        if (c.getDisponibilidade(tipoRecurso) > 0)
            g.adicionarNoOrigem(c.getId());
    }

    // Nos de destino — ocorrências com demanda pelo recurso
    for (OcorrenciaIncendio oc : ocorrencias) {
        int demanda = oc.getDemanda(tipoRecurso);
        if (demanda > 0)
            g.adicionarNoDestino(oc.getId(), demanda);
    }

    // Arestas — apenas clusters dentro da distância máxima do grupo
    for (Cluster c : clusters) {
        int disponibilidade = c.getDisponibilidade(tipoRecurso);
        if (disponibilidade <= 0) continue;
        for (OcorrenciaIncendio oc : ocorrencias) {
            if (oc.getDemanda(tipoRecurso) <= 0) continue;
            double dist = calcularHaversine(
                    c.getCentroideLatitude(), c.getCentroideLongitude(),
                    oc.getLatitude(), oc.getLongitude()
            );
            if (dist > distMax) continue; // cluster fora do raio — ignorado
            g.adicionarAresta(c.getId(), oc.getId(), dist, disponibilidade);
        }
    }
    return g;
}
```


## 5. Algoritmo — Successive Shortest Paths (SSP)

### 5.1 O que é o SSP e como funciona

O **Successive Shortest Paths (SSP)** é um algoritmo para resolução de problemas de **Fluxo de Custo Mínimo** (Ahuja, Magnanti e Orlin, 1993). A ideia central é simples: em vez de tentar resolver o problema de alocação inteiro de uma vez, o SSP resolve **um caminho de cada vez**, sempre escolhendo o de menor custo disponível.

O funcionamento segue três passos repetidos até que toda a demanda seja satisfeita ou não haja mais capacidade disponível:

1. **Encontrar o caminho de menor custo** — para cada ocorrência com demanda pendente, o Dijkstra busca o cluster mais próximo com rastreadores disponíveis do tipo solicitado e dentro do raio configurado.
2. **Alocar um rastreador do cluster** — o cluster escolhe internamente o primeiro rastreador disponível do tipo e o marca como alocado. O fluxo da aresta aumenta em 1.
3. **Atualizar o estado** — reduz a demanda da ocorrência e sincroniza a capacidade das arestas do cluster para refletir a disponibilidade real restante.

Como cada rastreador é uma unidade indivisível, o fluxo por aresta é sempre **0 ou 1** por iteração.

### 5.2 Por que SSP

O SSP é um algoritmo clássico da literatura para resolução de problemas de **Fluxo de Custo Mínimo** (Ahuja, Magnanti e Orlin, 1993), que é exatamente a classe do problema modelado. Vantagens diretas para este caso:

- Estrutura compatível com o grafo bipartido construído;
- Pelo Teorema da Integralidade de Fluxo, produz soluções naturalmente inteiras quando capacidades e demandas são inteiras — sem necessidade de variáveis binárias;
- Complexidade polinomial, viável para execução em tempo real.

### 5.3 Simplificações justificadas

**Dijkstra sem Bellman-Ford e sem potenciais de Johnson:** Como o grafo é bipartido com um único nível de arestas (cluster → UP) e não há priorização entre ocorrências, o algoritmo nunca precisa desfazer uma alocação já feita. Portanto, arestas reversas nunca são criadas e custos negativos nunca ocorrem.

**Dijkstra simplificado para grafo bipartido:** Como o caminho entre qualquer cluster e qualquer UP tem exatamente uma aresta, o Dijkstra se reduz a encontrar a aresta de menor custo para o nó de destino:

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

### 5.4 Implementação do SSP

```java
public ResultadoAlocacao executar(Grafo g, List<Cluster> clusters, String tipoRecurso) {
    ResultadoAlocacao resultado = new ResultadoAlocacao();

    Map<Long, Cluster> clusterPorId = new HashMap<>();
    for (Cluster c : clusters)
        clusterPorId.put(c.getId(), c);

    for (No destino : g.getNosDestino())
        resultado.registrarDemandaOriginal(destino.getId(), destino.getDemanda());

    while (g.temDemandaInsatisfeita()) {
        boolean enviouFluxo = false;

        for (No destino : g.getNosDestino()) {
            if (destino.getDemanda() <= 0) continue;

            Aresta aresta = dijkstra.menorCaminho(g, destino.getId());
            if (aresta == null) continue;
            if (aresta.getCapacidadeResidual() <= 0) continue;

            Cluster cluster = clusterPorId.get(aresta.getRastreadorId());
            if (cluster == null) continue;

            Rastreadores rastreadorAlocado = cluster.alocarRastreador(tipoRecurso);
            if (rastreadorAlocado == null) continue;

            aresta.setFluxo(aresta.getFluxo() + 1);
            destino.setDemanda(destino.getDemanda() - 1);

            sincronizarCapacidadeArestas(g, cluster.getId(),
                    cluster.getDisponibilidade(tipoRecurso));

            resultado.adicionarAlocacao(rastreadorAlocado.getId(), destino.getId(), 1);
            resultado.registrarDistancia(rastreadorAlocado.getId(), destino.getId(),
                    aresta.getCustoLogistico());
            enviouFluxo = true;
        }

        if (!enviouFluxo) break;
    }

    for (No destino : g.getNosDestino())
        if (destino.getDemanda() > 0)
            resultado.registrarDemandaNaoAtendida(destino.getId(), destino.getDemanda());

    return resultado;
}
```

### 5.5 Estrutura de arquivos

```
/apps/grafo_alg1/src/main/java/grafo/
|-- Grafo.java                # Estrutura do grafo bipartido
|-- No.java                   # Vertice com oferta/demanda
|-- Aresta.java               # Aresta com custo, capacidade e fluxo
|-- Dijkstra.java             # Busca da aresta de menor custo para o no de destino
|-- DBSCAN.java               # Clusterizacao de rastreadores por proximidade geografica
|-- Cluster.java              # Agrupamento de rastreadores — no de origem no grafo
|-- SSP.java                  # Implementacao do Successive Shortest Paths
|-- ConstrutorGrafo.java      # Construcao do grafo com filtro de distancia maxima
|-- LeitorDados.java          # Leitura dos arquivos xlsx do parceiro
|-- ResultadoAlocacao.java    # Estrutura de saida com alocacoes, agregacoes e status
|-- Main.java                 # Ponto de entrada — execucao do algoritmo (validacao)
```


## 6. Testes e Resultados

### 6.1 Testes unitários

Testes unitários foram implementados em `/apps/grafo_alg1/src/test/java/grafo/` cobrindo os três componentes principais:

| Classe de teste | O que verifica |
|---|---|
| `ConstrutorGrafoTest` | Geração correta de grafos por tipo de recurso; exclusão de clusters sem o recurso necessário; exclusão de clusters com rastreadores todos alocados; clusters dentro e fora do raio de distância máxima; diferença de raio entre grupo aéreo e terrestre |
| `DijkstraTest` | Seleção da aresta de menor custo; comportamento com capacidade zero; comportamento sem arestas |
| `SSPTest` | Alocação correta quando demanda é satisfeita; alocação parcial quando capacidade é insuficiente; alocação para múltiplas ocorrências simultâneas; complementação entre clusters; liberação de rastreadores ao encerrar ocorrência; verificação de que apenas rastreadores alocados são marcados como indisponíveis |

Todos os testes passaram sem erros.

### 6.2 Demonstração passo a passo — caso de teste controlado

Para demonstrar como o SSP encontra a solução ótima no novo modelo, considere um caso controlado com **2 clusters** e **2 ocorrências simultâneas**, processando um único recurso: **Avião**.

**Definição de solução ótima:** uma solução é ótima quando **respeita as ofertas** (não aloca além da disponibilidade de cada cluster), **atende as demandas** (satisfaz a quantidade solicitada por cada ocorrência na ordem de prioridade) e tem **custo mínimo** (minimiza a distância logística total percorrida).

**Configuração do caso:**

| Cluster | Rastreadores do tipo Avião | Centroide |
|---|---|---|
| C1 | 3 (R1, R2, R3) | (-54,70, -22,81) |
| C2 | 2 (R4, R5) | (-49,10, -16,90) |

| Ocorrência | UP | Severidade | Demanda (Avião) |
|---|---|---|---|
| OC1 | C2DO | Alta | 2 |
| OC2 | C1EL | Baixa | 3 |

**Após ordenação por severidade:** OC1 (Alta) é processada antes de OC2 (Baixa).

**Matriz de distâncias centroide → UP (Haversine):**

| | OC1 — C2DO | OC2 — C1EL |
|---|---|---|
| C1 | **48 km** | 310 km |
| C2 | 290 km | **42 km** |

**Execução passo a passo do SSP:**

*Iteração 1 — OC1 (Alta, demanda=2):*
- Dijkstra: C1=48 km (menor), C2=290 km → seleciona C1
- C1.alocarRastreador("Aviao") → R1 marcado como indisponível
- fluxo(C1→OC1)=1, demanda(OC1)=1, disponibilidade(C1)=2

*Iteração 1 — OC2 (Baixa, demanda=3):*
- Dijkstra: C1=310 km, C2=42 km (menor) → seleciona C2
- C2.alocarRastreador("Aviao") → R4 marcado como indisponível
- fluxo(C2→OC2)=1, demanda(OC2)=2, disponibilidade(C2)=1

*Iterações 2 e 3 — completam OC1 e OC2 da mesma forma*

**Resultado final:**

| Rastreador | Cluster | UP | Distância |
|---|---|---|---|
| R1 | C1 (48 km de C2DO) | OC1 | 48 km |
| R2 | C1 (48 km de C2DO) | OC1 | 48 km |
| R4 | C2 (42 km de C1EL) | OC2 | 42 km |
| R5 | C2 (42 km de C1EL) | OC2 | 42 km |
| R3 | C1 (310 km de C1EL) | OC2 | 310 km |

**Custo logístico total: (2 x 48 km) + (2 x 42 km) + (1 x 310 km) = 490 km**

A ocorrência de Alta severidade (OC1) foi atendida integralmente com os recursos do cluster mais próximo. OC2 usou C2 até esgotar e C1 complementou com o rastreador restante.

### 6.3 Resultados com dados reais — 10 ocorrências simultâneas

Execução realizada com os dados do parceiro Suzano (`Fazendas_MS_com_ID.xlsx`) e rastreadores sintéticos de teste (`rastreadores.xlsx` — 541 rastreadores com coordenadas geradas a partir das bases reais com variação de 1 a 8 km), simulando **10 ocorrências simultâneas** em UPs fixas.

**Parâmetros do cenário de validação:**

- UPs: C1CH, T1CE, T2AC, T3BB, T3BH, T6A1, T6CN, T6CV, T8BC e T8BI
- Severidades e demandas: geradas com semente 42 para reprodutibilidade
- Filtro de distância: aereo=600 km, terrestre=400 km
- Faixas de demanda: Avião 2-3, Veículo 4x4 5-8, Veículo 4x2 5-9 por UP

**Severidades e ordem de processamento:**

| Posição | UP | Severidade |
|---|---|---|
| 1 | T1CE | Alta |
| 2 | T2AC | Alta |
| 3 | T3BH | Alta |
| 4 | T6A1 | Média |
| 5 | T8BC | Média |
| 6 | C1CH | Baixa |
| 7 | T3BB | Baixa |
| 8 | T6CN | Baixa |
| 9 | T6CV | Baixa |
| 10 | T8BI | Baixa |

**Resumo dos resultados:**

| Recurso | Estoque total | Dentro do raio | Demanda total | OK | PARCIAL | ALERTA | Tempo |
|---|---|---|---|---|---|---|---|
| Avião | 19 | 17 | 25 | 5 | 5 | 0 | 72 ms |
| Veículo 4x4 | 44 | 35 | 64 | 1 | 9 | 0 | 25 ms |
| Veículo 4x2 | 46 | 37 | 67 | 2 | 8 | 0 | 18 ms |
| **Total** | **109** | **89** | **156** | **8** | **22** | **0** | **129 ms** |

A coluna "Dentro do raio" reflete o efeito do filtro de distância — 2 rastreadores de Avião estavam além de 600 km e foram excluídos, assim como 9 rastreadores de cada tipo terrestre estavam além de 400 km.

**Output completo — Avião:**

```
RELATORIO DE LOGISTICA - RECURSO: AVIAO
Rastreador 030      ->  CODIGO UP: UP: C1CH  | Qtd: 1 | Dist: 185,43 km
Rastreador 155      ->  CODIGO UP: UP: C1CH  | Qtd: 1 | Dist: 540,59 km
Rastreador 389      ->  CODIGO UP: UP: T1CE  | Qtd: 1 | Dist: 292,84 km
Rastreador 153      ->  CODIGO UP: UP: T1CE  | Qtd: 1 | Dist: 396,76 km
Rastreador 117      ->  CODIGO UP: UP: T2AC  | Qtd: 1 | Dist: 219,88 km
Rastreador 333      ->  CODIGO UP: UP: T2AC  | Qtd: 1 | Dist: 426,70 km
Rastreador 301      ->  CODIGO UP: UP: T3BB  | Qtd: 1 | Dist: 280,24 km
Rastreador 001      ->  CODIGO UP: UP: T3BB  | Qtd: 1 | Dist: 506,49 km
Rastreador 391      ->  CODIGO UP: UP: T3BH  | Qtd: 1 | Dist: 253,67 km
Rastreador 154      ->  CODIGO UP: UP: T3BH  | Qtd: 1 | Dist: 348,67 km
Rastreador 390      ->  CODIGO UP: UP: T6A1  | Qtd: 1 | Dist: 264,08 km
Rastreador 335      ->  CODIGO UP: UP: T6A1  | Qtd: 1 | Dist: 401,54 km
Rastreador 303      ->  CODIGO UP: UP: T6CN  | Qtd: 1 | Dist: 317,65 km
Rastreador 302      ->  CODIGO UP: UP: T6CV  | Qtd: 1 | Dist: 330,51 km
Rastreador 029      ->  CODIGO UP: UP: T8BC  | Qtd: 1 | Dist: 275,00 km
Rastreador 334      ->  CODIGO UP: UP: T8BC  | Qtd: 1 | Dist: 410,33 km
Rastreador 031      ->  CODIGO UP: UP: T8BI  | Qtd: 1 | Dist: 272,79 km

  STATUS DE ATENDIMENTO:
  [OK] Ocorrencias totalmente atendidas (5):
    UP: T2AC — demanda: 2 | alocado: 2
    UP: T3BB — demanda: 2 | alocado: 2
    UP: T8BC — demanda: 2 | alocado: 2
    UP: T3BH — demanda: 2 | alocado: 2
    UP: T6A1 — demanda: 2 | alocado: 2

  [PARCIAL] Ocorrencias parcialmente atendidas (5):
    UP: C1CH  — demanda: 3 | alocado: 2 | faltaram: 1
    UP: T6CV  — demanda: 3 | alocado: 1 | faltaram: 2
    UP: T6CN  — demanda: 3 | alocado: 1 | faltaram: 2
    UP: T1CE  — demanda: 3 | alocado: 2 | faltaram: 1
    UP: T8BI  — demanda: 3 | alocado: 1 | faltaram: 2
```

**Efeito do filtro de distância:**

O raio de 600 km para recursos aéreos excluiu 2 rastreadores de Avião que anteriormente eram alocados para T6CN (rastreador 190 a 693 km) e T6CV (rastreador 191 a 685 km). Com o filtro, essas UPs passaram de 2 para 1 unidade alocada de Avião. O raio de 400 km para recursos terrestres excluiu 9 rastreadores de Veículo 4x4 e 9 de Veículo 4x2 que pertenciam a clusters mais distantes.

**Classificação de atendimento para o front-end:**

O `ResultadoAlocacao` classifica cada ocorrência em três categorias após a execução do SSP:

| Status | Condição | Uso sugerido no front |
|---|---|---|
| `[OK]` | demanda totalmente satisfeita | marcador verde |
| `[PARCIAL]` | recebeu recursos, mas não o suficiente | marcador amarelo |
| `[ALERTA]` | nenhum recurso alocado | marcador vermelho |

**Agregações disponíveis para o front-end:**

| Método | Retorno |
|---|---|
| `agregarPorUP()` | `Map<Long, Integer>` — total por UP |
| `agregarPorFazenda(upPorId)` | `Map<String, Integer>` — total por fazenda |
| `agregarPorNucleo(upPorId)` | `Map<String, Integer>` — total por núcleo |
| `agregarPorEstado(upPorId)` | `Map<String, Integer>` — total por estado |

### 6.4 Complexidade do algoritmo

**DBSCAN — O(N²):** executado uma vez ao iniciar o sistema. Com N=541 rastreadores, custo desprezível na prática.

**Construção do grafo — O(C x U):** com C clusters e U ocorrências, cria no máximo C x U arestas. O filtro de distância reduz o número real de arestas criadas.

**SSP completo — O(D x C x U):** onde D é a demanda total, C o número de clusters e U o número de ocorrências.

**Análise com os dados reais do parceiro:**

| Parâmetro | Valor |
|---|---|
| Rastreadores totais (N) | 541 |
| Clusters formados (C) | 12 |
| Ocorrências simultâneas (U) | 10 |
| Demanda total — Avião (D) | 25 |
| Demanda total — Veículo 4x4 (D) | 64 |
| Demanda total — Veículo 4x2 (D) | 67 |
| Filtro aereo | 600 km |
| Filtro terrestre | 400 km |
| Tempo total de execução | 129 ms |

A clusterização reduziu o número de nós de origem de 541 rastreadores para 12 clusters — redução de 97% — mantendo a qualidade da solução. O filtro de distância reduziu adicionalmente o número de arestas criadas, melhorando o tempo de execução para recursos terrestres (de 17 ms para 25 ms o 4x4 ficou mais lento por ter mais demanda; o efeito positivo do filtro aparece em cenários com muitos clusters distantes).

### 6.5 Comparação com Network Simplex

A comparação com o algoritmo 2 (Network Simplex) será realizada após sua implementação em `/apps/grafo_alg2`.


## 7. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.

ESTER, M. et al. A density-based algorithm for discovering clusters in large spatial databases with noise. *Proceedings of the 2nd International Conference on Knowledge Discovery and Data Mining (KDD-96)*, 1996.
