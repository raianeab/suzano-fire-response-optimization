# Estrutura do Grafo e Algoritmo — Min-Cost Flow (SSP)

A fundamentação matemática completa — variáveis, parâmetros, função objetivo, restrições e índices de custo e prioridade — está documentada em [`/artefatos/modelagem_matematica.md`].


## 1. Estrutura de Dados do Grafo

O problema é modelado como um **grafo bipartido direcionado** `G = (V, E)`, onde os nós à esquerda são clusters de rastreadores (oferta) e os nós à direita são UPs (Unidades Produtivas) com ocorrência ativa (demanda). Cada aresta representa a conexão entre um cluster e uma UP, com custo calculado pela distância entre o centroide do cluster e a UP.

### 1.1 Modelo de rastreador e cluster

Cada rastreador representa **uma unidade de um tipo específico de recurso** — um dispositivo GPS instalado em um veículo ou equipamento. O estado de cada rastreador é controlado individualmente (disponível ou alocado), mas a **unidade de alocação no grafo é o cluster**, não o rastreador individual.

O cluster age como nó de origem equivalente ao rastreador do modelo de fluxo clássico: sua capacidade para um tipo de recurso é a soma dos rastreadores disponíveis daquele tipo dentro do cluster, e o fluxo enviado por uma aresta representa a quantidade total alocada daquele cluster para aquela UP em uma única iteração do SSP.

O arquivo `rastreadores.xlsx` segue o formato:

| Nome | ID | X | Y | Tipo |
|---|---|---|---|---|
| Rastreador 001 | 1 | -48.595146 | -24.799225 | Avião |
| Rastreador 002 | 2 | -48.661185 | -24.726807 | Veículo 4x2 |
| Rastreador 003 | 3 | -54.702028 | -22.813620 | Veículo 4x4 |

Os tipos de recurso disponíveis são: **Avião**, **Helicóptero**, **Veículo 4x4**, **Veículo 4x2**, **Veículo Pipa** e **Veículo Multi Uso**. Os dados de rastreadores utilizados na validação foram gerados sinteticamente pelo grupo com coordenadas baseadas nas bases operacionais reais do parceiro com variação de 1 a 8 km — os dados reais de localização individual de cada veículo não estavam disponíveis.

### 1.2 Clusterização via DBSCAN

Antes de construir o grafo, os rastreadores são agrupados geograficamente pelo algoritmo **DBSCAN** (Ester et al., 1996). O DBSCAN agrupa rastreadores dentro de um raio de **5 km** entre si, formando clusters que representam concentrações naturais de recursos no território.

Parâmetros utilizados:

- **Raio:** 5 km — distância máxima entre dois rastreadores para serem considerados vizinhos
- **minPts:** 2 — número mínimo de rastreadores para formar um cluster
- Rastreadores isolados (ruído) são encapsulados em **clusters individuais de tamanho 1** — nenhum recurso é descartado

O DBSCAN é executado **uma única vez ao iniciar o sistema**. Os clusters permanecem fixos durante toda a sessão.

### 1.3 Filtro de distância máxima por grupo

O `ConstrutorGrafo` aceita um mapa de distância máxima por grupo de recurso, configurado pelo operador via front-end. Clusters cujo centroide ultrapassa o limite não geram aresta — são ignorados na alocação. Se nenhum cluster estiver dentro do limite, a ocorrência fica sem recursos e é classificada como não atendida (`[ALERTA]`).

Grupos de recurso:
- **"aereo":** Avião, Helicóptero
- **"terrestre":** Veículo 4x4, Veículo 4x2, Veículo Pipa, Veículo Multi Uso

### 1.4 Classes utilizadas

| Classe | Papel no grafo |
|---|---|
| `Rastreadores` | Unidade individual — tipo, coordenadas e estado (disponível/alocado) |
| `Cluster` | Nó de origem — agrupa rastreadores próximos, calcula centroide, gerencia disponibilidade |
| `DBSCAN` | Agrupa rastreadores em clusters por proximidade geográfica |
| `UnidadeProdutiva` | Nó de destino — coordenadas e hierarquia territorial |
| `OcorrenciaIncendio` | Associa UP a um foco ativo; fornece demanda por recurso, coordenadas e severidade |

### 1.5 Arestas

Cada aresta `(i, j)` com `i` sendo o cluster e `j` a UP carrega:

```java
class Aresta (Cluster i, UnidadeProdutiva j) {
    long   rastreadorId;     // ID do cluster (nó de origem)
    long   upId;             // ID da UP (nó de destino)
    double custoLogistico;   // dist × fatorSeveridade — usado pelo Dijkstra
    double distanciaReal;    // distância Haversine pura em km — usado no output
    int    capacidade;       // rastreadores disponíveis do tipo no cluster
    int    fluxo;            // quantidade já alocada deste cluster para esta UP
}
```


## 2. Leitura dos Dados de Entrada

| Arquivo | Conteúdo | Colunas |
|---|---|---|
| `Fazendas_MS_com_ID.xlsx` | Unidades Produtivas | UP, Fazenda, Área (ha), Núcleo, X, Y |
| `rastreadores.xlsx` | Rastreadores individuais | Nome, ID, X, Y, Tipo |

As ocorrências são criadas em tempo de execução pelo operador via interface.


## 3. Pré-processamento — DBSCAN e Prioridade por Severidade

### 3.1 Clusterização

```java
DBSCAN dbscan = new DBSCAN(); // raio=5km, minPts=2
List<Cluster> clusters = dbscan.executar(rastreadores);
```

Com os dados de validação (541 rastreadores sintéticos), o DBSCAN formou **12 clusters**:

| Cluster | Rastreadores | Centroide (lat, lon) |
|---|---|---|
| 1 | 28 | (-24,7677, -48,6033) |
| 2 | 50 | (-22,8184, -54,7148) |
| 3 | 38 | (-16,8970, -49,1037) |
| 4 | 36 | (-24,0222, -54,0660) |
| 5 | 37 | (-16,7093, -49,4754) |
| 6 | 57 | (-16,3315, -46,4462) |
| 7 | 54 | (-17,9843, -48,2948) |
| 8 | 32 | (-15,7320, -52,3096) |
| 9 | 56 | (-15,8606, -54,3408) |
| 10 | 59 | (-17,5439, -53,6000) |
| 11 | 51 | (-17,4501, -50,0704) |
| 12 | 43 | (-15,2890, -49,7044) |

**Estoque por tipo (total no xlsx):**

| Tipo | Quantidade |
|---|---|
| Avião | 66 |
| Helicóptero | 50 |
| Veículo 4x4 | 88 |
| Veículo 4x2 | 101 |
| Veículo Pipa | 137 |
| Veículo Multi Uso | 99 |

### 3.2 Ordenação por severidade

As ocorrências são ordenadas por severidade antes da construção do grafo, garantindo que o SSP processe as mais críticas primeiro:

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

    for (Cluster c : clusters)
        if (c.getDisponibilidade(tipoRecurso) > 0)
            g.adicionarNoOrigem(c.getId());

    for (OcorrenciaIncendio oc : ocorrencias)
        if (oc.getDemanda(tipoRecurso) > 0)
            g.adicionarNoDestino(oc.getId(), oc.getDemanda(tipoRecurso));

    for (Cluster c : clusters) {
        int disponibilidade = c.getDisponibilidade(tipoRecurso);
        if (disponibilidade <= 0) continue;
        for (OcorrenciaIncendio oc : ocorrencias) {
            if (oc.getDemanda(tipoRecurso) <= 0) continue;
            double dist = calcularHaversine(
                    c.getCentroideLatitude(), c.getCentroideLongitude(),
                    oc.getLatitude(), oc.getLongitude());
            if (dist > distMax) continue;

            // custoLogistico = dist × fator — Dijkstra usa este valor
            // dist é guardada separadamente para o output e custo total.
            double custo = dist * fatorSeveridade(oc.getSeveridade());

            g.adicionarAresta(c.getId(), oc.getId(), custo, dist, disponibilidade);
        }
    }
    return g;
}
```


## 5. Algoritmo — Successive Shortest Paths (SSP)

### 5.1 O que é o SSP e como funciona

O **SSP** resolve o Fluxo de Custo Mínimo iterativamente, sempre escolhendo o caminho de menor custo disponível. O cluster é a unidade de alocação — equivalente ao rastreador no modelo clássico de fluxo em rede.

Em cada iteração:

1. **Dijkstra** busca a aresta de menor custo logístico em todo o grafo — entre todos os pares (cluster, UP) com capacidade residual e demanda pendente simultaneamente
2. **Fluxo em bloco:** envia `min(capacidadeResidual, demanda)` — o cluster envia tudo que pode para aquela UP em uma única augmentação
3. O cluster marca os rastreadores individuais como alocados internamente
4. A alocação é registrada pelo ID do cluster; o output exibe o nome correspondente via `mapaNomes`

Se um cluster não cobre toda a demanda, o próximo mais barato globalmente complementa na iteração seguinte — o mesmo comportamento de complementação do modelo clássico.

### 5.2 Por que SSP

O SSP é um algoritmo clássico para Fluxo de Custo Mínimo (Ahuja, Magnanti e Orlin, 1993), com vantagens diretas:

- Estrutura compatível com o grafo bipartido construído
- Pelo Teorema da Integralidade de Fluxo, produz soluções inteiras quando capacidades e demandas são inteiras — sem variáveis binárias
- Complexidade polinomial — viável para execução em tempo real

### 5.3 Simplificações justificadas

**Dijkstra simplificado:** como o grafo é bipartido com exatamente uma aresta entre cada cluster e cada UP, o caminho mínimo se reduz a encontrar a aresta de menor custo logístico em todo o grafo, sem heap ou fila de prioridade. A busca é global — percorre todos os pares (cluster, UP) simultaneamente e retorna o par de menor custo.

**Sem Bellman-Ford:** como o grafo é bipartido e arestas reversas nunca são criadas (o algoritmo nunca desfaz alocações), custos negativos nunca ocorrem.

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

        // Busca a aresta de menor custo global entre todos os pares
        // (cluster, UP) com capacidade residual e demanda pendente
        Aresta aresta = dijkstra.menorCaminho(g);
        if (aresta == null) break;

        No destino = g.getNoPorId(aresta.getUpId());
        if (destino == null) break;

        Cluster cluster = clusterPorId.get(aresta.getRastreadorId());
        if (cluster == null) break;

        // Pega um rastreador representativo do cluster para verificar disponibilidade
        Rastreadores representante = cluster.getRastreadores().stream()
                .filter(r -> r.isDisponivel() && r.atendeRecurso(tipoRecurso))
                .findFirst().orElse(null);
        if (representante == null) break;

        // Fluxo em bloco: envia o máximo possível de uma vez
        int fluxo = Math.min(aresta.getCapacidadeResidual(), destino.getDemanda());

        aresta.setFluxo(aresta.getFluxo() + fluxo);
        destino.setDemanda(destino.getDemanda() - fluxo);

        // Marca rastreadores individuais como alocados internamente
        int marcados = 0;
        for (Rastreadores r : cluster.getRastreadores()) {
            if (marcados >= fluxo) break;
            if (r.isDisponivel() && r.atendeRecurso(tipoRecurso)) {
                r.alocar(); marcados++;
            }
        }

        sincronizarCapacidadeArestas(g, cluster.getId(),
                cluster.getDisponibilidade(tipoRecurso));

        // Alocação registrada pelo ID do cluster (não do rastreador individual)
        resultado.adicionarAlocacao(cluster.getId(), destino.getId(), fluxo);
        resultado.registrarDistancia(cluster.getId(), destino.getId(),
                aresta.getDistanciaReal());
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
|-- Main.java                 # Ponto de entrada — validacao com 3 cenarios de carga
```


## 6. Testes e Resultados

### 6.1 Testes unitários

| Classe de teste | O que verifica |
|---|---|
| `ConstrutorGrafoTest` | Grafos por tipo; exclusão de clusters sem recurso ou totalmente alocados; clusters dentro e fora do raio; diferença de raio entre aéreo e terrestre |
| `DijkstraTest` | Aresta de menor custo; capacidade zero; sem arestas |
| `SSPTest` | Demanda satisfeita; alocação parcial; duas ocorrências; dois clusters (mais próximo primeiro); complementação entre clusters; esgotamento de capacidade; liberação de rastreadores; marcação individual |

Todos os testes passaram sem erros.

### 6.2 Demonstração passo a passo

Caso controlado com **2 clusters** e **2 ocorrências**, processando **Avião**:

| Cluster | Aviões disponíveis | Centroide |
|---|---|---|
| C1 | 3 | (-54,70, -22,81) |
| C2 | 2 | (-49,10, -16,90) |

| Ocorrência | Severidade | Demanda |
|---|---|---|
| OC1 — C2DO | Alta | 2 |
| OC2 — C1EL | Baixa | 3 |

**Matriz de distâncias:**

| | OC1 | OC2 |
|---|---|---|
| C1 | **48 km** | 310 km |
| C2 | 290 km | **42 km** |

**Custos logísticos por aresta** (dist × fatorSeveridade):

| | OC1 (Alta, fator=0,5) | OC2 (Baixa, fator=2,0) |
|---|---|---|
| C1 | **48 × 0,5 = 24** | 310 × 2,0 = 620 |
| C2 | 290 × 0,5 = 145 | **42 × 2,0 = 84** |

**Execução — seleção global a cada iteração:**

*Iteração 1 — menor custo global: C1→OC1 (custo=24):*
- Fluxo em bloco: `min(cap=3, demanda=2) = 2`
- C1 disponibilidade cai para 1. demanda(OC1) = 0 — satisfeita.

*Iteração 2 — menor custo global: C2→OC2 (custo=84):*
- Fluxo em bloco: `min(cap=2, demanda=3) = 2`
- C2 disponibilidade cai para 0. demanda(OC2) = 1 — ainda pendente.

*Iteração 3 — menor custo global: C1→OC2 (único com capacidade residual):*
- Fluxo em bloco: `min(cap=1, demanda=1) = 1`
- demanda(OC2) = 0 — satisfeita.

**Output:**

```
C1  ->  OC1 — C2DO  | Qtd: 2 | Dist: 48 km
C2  ->  OC2 — C1EL  | Qtd: 2 | Dist: 42 km
C1  ->  OC2 — C1EL  | Qtd: 1 | Dist: 310 km
```

**Custo total: (2×48) + (2×42) + (1×310) = 490 km**

O SSP selecionou globalmente C1→OC1 na primeira iteração porque seu custo logístico ponderado (24) era o menor do grafo — o fator de severidade Alta coloca OC1 na frente de OC2 mesmo que a distância real de C2→OC2 seja menor. OC2 recebeu 2 de C2 e 1 de C1 como complemento — a complementação aparece como duas linhas no output para a mesma UP.

### 6.3 Resultados com dados reais — 3 cenários de carga

Execução com 541 rastreadores sintéticos, 12 clusters, filtro aereo=600 km e terrestre=400 km. Três cenários foram definidos para cobrir diferentes proporções de escassez e permitir comparação futura com o Network Simplex.

**Estoque disponível dentro do raio configurado:**

| Tipo | Estoque total |
|---|---|
| Avião | 66 |
| Helicóptero | 50 |
| Veículo 4x4 | 88 |
| Veículo 4x2 | 101 |
| Veículo Pipa | 137 |
| Veículo Multi Uso | 99 |

O custo total é calculado como soma(distância real × quantidade alocada) em km — a distância Haversine pura entre o centroide do cluster e a UP, sem o fator de severidade que é usado apenas internamente pelo Dijkstra.

**Tabela 1 — Cenário 1: 10 ocorrências, demanda alta por UP**

| Recurso | Estoque | Alocado | Demanda | OK | PARCIAL | ALERTA | Custo total (km) | Tempo |
|---|---|---|---|---|---|---|---|---|
| Avião | 66 | 50 | 91 | 4 | 3 | 3 | 21.616 | 14 ms |
| Helicóptero | 50 | 44 | 70 | 6 | 0 | 4 | 19.052 | 2 ms |
| Veículo 4x4 | 88 | 34 | 117 | 1 | 3 | 6 | 10.535 | 0 ms |
| Veículo 4x2 | 101 | 31 | 140 | 2 | 2 | 6 | 9.354 | 0 ms |
| Veículo Pipa | 137 | 53 | 178 | 2 | 2 | 6 | 16.563 | 0 ms |
| Veículo Multi Uso | 99 | 31 | 126 | 1 | 2 | 7 | 9.358 | 0 ms |
| **Total** | **541** | **243** | **722** | **16** | **12** | **32** | — | **57 ms** |

ALERTAs no Cenário 1: T6CV, T6CN e T8BI aparecem em ALERTA para todos os tipos de recurso — essas UPs estão fora do raio de alcance de qualquer cluster tanto na faixa terrestre (400 km) quanto na aérea (600 km).

**Tabela 2 — Cenário 2: 30 ocorrências, demanda média por UP**

| Recurso | Estoque | Alocado | Demanda | OK | PARCIAL | ALERTA | Custo total (km) | Tempo |
|---|---|---|---|---|---|---|---|---|
| Avião | 66 | 54 | 74 | 20 | 3 | 7 | 22.647 | 0 ms |
| Helicóptero | 50 | 45 | 73 | 19 | 1 | 10 | 18.809 | 0 ms |
| Veículo 4x4 | 88 | 39 | 113 | 10 | 2 | 18 | 12.715 | 0 ms |
| Veículo 4x2 | 101 | 35 | 126 | 8 | 2 | 20 | 11.234 | 0 ms |
| Veículo Pipa | 137 | 58 | 151 | 11 | 1 | 18 | 19.067 | 0 ms |
| Veículo Multi Uso | 99 | 35 | 121 | 7 | 3 | 20 | 11.713 | 0 ms |
| **Total** | **541** | **266** | **658** | **75** | **12** | **93** | — | **< 1 ms** |

**Tabela 3 — Cenário 3: 59 ocorrências, demanda baixa (stress)**

| Recurso | Estoque | Alocado | Demanda | OK | PARCIAL | ALERTA | Custo total (km) | Tempo |
|---|---|---|---|---|---|---|---|---|
| Avião | 66 | 50 | 85 | 33 | 2 | 24 | 20.644 | 0 ms |
| Helicóptero | 50 | 43 | 87 | 29 | 2 | 28 | 18.179 | 0 ms |
| Veículo 4x4 | 88 | 34 | 90 | 24 | 0 | 35 | 11.220 | 0 ms |
| Veículo 4x2 | 101 | 31 | 96 | 19 | 1 | 39 | 9.975 | 0 ms |
| Veículo Pipa | 137 | 53 | 143 | 21 | 2 | 36 | 17.461 | 0 ms |
| Veículo Multi Uso | 99 | 31 | 95 | 19 | 1 | 39 | 10.026 | 0 ms |
| **Total** | **541** | **242** | **596** | **145** | **8** | **201** | — | **20 ms** |

**Classificação de atendimento para o front-end:**

| Status | Condição | Uso sugerido no front |
|---|---|---|
| `[OK]` | demanda totalmente satisfeita | marcador verde |
| `[PARCIAL]` | recebeu recursos, mas não o suficiente | marcador amarelo |
| `[ALERTA]` | nenhum recurso alocado | marcador vermelho |

**Efeito do filtro de distância:**

As UPs T6CV, T6CN e T8BI ficam em ALERTA para todos os tipos de recurso no Cenário 1 — inclusive Avião e Helicóptero — porque nenhum cluster está a menos de 600 km delas. No Cenário 3, com 59 UPs distribuídas por uma área maior, o número de UPs fora de alcance cresce expressivamente, resultando em mais de 200 ocorrências de ALERTA somadas entre todos os tipos.

**Exemplo de output de alocações — Avião, Cenário 1:**

```
Rastreador 001  ->  T2AC  | Qtd: 1
Rastreador 002  ->  T2AC  | Qtd: 5
Rastreador 003  ->  T8BC  | Qtd: 4
Rastreador 004  ->  T2AC  | Qtd: 2
Rastreador 005  ->  T6A1  | Qtd: 3
Rastreador 005  ->  T8BC  | Qtd: 1
Rastreador 007  ->  T6A1  | Qtd: 5
Rastreador 008  ->  T3BB  | Qtd: 4
Rastreador 009  ->  C1CH  | Qtd: 2
Rastreador 009  ->  T3BB  | Qtd: 4
Rastreador 010  ->  T1CE  | Qtd: 4
Rastreador 010  ->  T3BH  | Qtd: 8
Rastreador 011  ->  T1CE  | Qtd: 6
Rastreador 011  ->  T2AC  | Qtd: 1
```

Cada linha representa um cluster (identificado pelo nome do rastreador cujo ID coincide com o ID do cluster) com a quantidade total enviada para aquela UP. O mesmo cluster pode aparecer em mais de uma linha quando atende múltiplas UPs — como Rastreador 010, que atendeu T1CE e T3BH. A complementação entre clusters aparece em T2AC (Rastreadores 001, 002, 004 e 011 somam unidades da mesma UP) e em T8BC (Rastreadores 003 e 005), pois nenhum cluster tinha capacidade suficiente sozinho.

### 6.4 Complexidade do algoritmo

**DBSCAN — O(N²):** executado uma vez ao iniciar. Com N=541 rastreadores, custo desprezível na prática.

**Construção do grafo — O(C × U):** C clusters × U ocorrências arestas no máximo. O filtro reduz o número real.

**SSP completo — O(K × C × U):** onde K é o número de iterações (proporcional ao número de clusters que precisam complementar demandas), C o número de clusters e U o número de ocorrências. Com fluxo em bloco, K é muito menor que a demanda total D — cada iteração esgota ou satisfaz completamente pelo menos um par cluster–UP.

| Parâmetro | C1 | C2 | C3 |
|---|---|---|---|
| Ocorrências (U) | 10 | 30 | 59 |
| Clusters (C) | 12 | 12 | 12 |
| Tempo total | 57 ms | < 1 ms | 20 ms |

O Cenário 1 apresenta maior tempo total (48 ms para Avião) apesar de ter menos ocorrências, porque a demanda alta por UP exige mais iterações de complementação entre clusters — cada augmentação percorre todos os pares do grafo. Nos Cenários 2 e 3, a demanda menor por UP é frequentemente coberta em uma única augmentação, reduzindo o número de iterações do laço while e, consequentemente, o tempo de execução.

### 6.5 Fator de severidade no custo logístico

O custo de cada aresta no grafo é calculado como `distância × fatorSeveridade`, onde:

| Severidade | Fator |
|---|---|
| Alta | 0.5 |
| Média | 1.0 |
| Baixa | 2.0 |

Esse fator é usado exclusivamente pelo Dijkstra para decidir qual cluster escolher — UPs de alta severidade ficam "mais próximas" artificialmente, sendo preferidas mesmo que a distância real seja maior. O custo total reportado no output usa sempre a distância Haversine real (sem fator), para ser comparável com o Network Simplex.


## 7. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.

ESTER, M. et al. A density-based algorithm for discovering clusters in large spatial databases with noise. *Proceedings of KDD-96*, 1996.
