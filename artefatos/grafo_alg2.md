# Estrutura do Grafo e Algoritmo — Min-Cost Flow (Network Simplex)

A fundamentação matemática completa — variáveis, parâmetros, função objetivo, restrições e índices de custo e prioridade — está documentada em [`/artefatos/modelagem_matematica.md`].


## 1. Estrutura de Dados do Grafo

O problema é modelado como um **grafo de fluxo de custo mínimo** `G = (V, E)`, onde os nós de origem são clusters de rastreadores (oferta) e os nós de destino são UPs (Unidades Produtivas) com ocorrência ativa (demanda). O grafo é **unificado** — todos os clusters e todas as UPs entram em um único grafo por tipo de recurso, permitindo que o Network Simplex resolva a alocação global de uma vez.

### 1.1 Modelo de rastreador e cluster

Idêntico ao grafo_alg1: cada rastreador representa uma unidade de um tipo específico de recurso, a unidade de alocação é o cluster, e a capacidade de cada aresta é a disponibilidade do cluster para o tipo solicitado. Ver seção 1.1 da documentação do grafo_alg1 para detalhes.

### 1.2 Clusterização via DBSCAN

Idêntico ao grafo_alg1: DBSCAN com raio=5 km, minPts=2, produzindo 12 clusters com os dados de validação. Ver seção 1.2 da documentação do grafo_alg1.

### 1.3 Filtro de distância máxima por grupo

Idêntico ao grafo_alg1: filtro por grupo de recurso configurado pelo operador. Ver seção 1.3 da documentação do grafo_alg1.

### 1.4 Classes utilizadas

| Classe | Papel no grafo |
|---|---|
| `Rastreadores` | Unidade individual — tipo, coordenadas e estado (disponível/alocado) |
| `Cluster` | Nó de origem — agrupa rastreadores próximos, calcula centroide, gerencia disponibilidade |
| `DBScan` | Agrupa rastreadores em clusters por proximidade geográfica |
| `UnidadeProdutiva` | Nó de destino — coordenadas e hierarquia territorial |
| `OcorrenciaIncendio` | Associa UP a um foco ativo; fornece demanda por recurso, coordenadas e severidade |
| `No` | Nó do grafo NS — carrega demanda, potencial dual e ponteiros de árvore |
| `Aresta` | Aresta com custo, capacidade, fluxo, estado (ARVORE/LOWER/UPPER) e reversa |
| `Grafo` | Grafo de fluxo com nós de origem, destino e artificiais |
| `ConstrutorGrafo` | Constrói o grafo com filtro de distância e fator de severidade |
| `InicializadorRede` | Gera solução básica inicial via Big-M |
| `ArvoreBase` | Mantém a árvore geradora básica e executa pivôs |
| `NetworkSimplex` | Executa o algoritmo principal |
| `ResultadoNetworkSimplex` | Encapsula status, custo, alocação e déficit |
| `ResultadoAlocacao` | Estrutura de saída com alocações, distâncias reais e status de atendimento |

### 1.5 Arestas

Cada aresta `(i, j)` com `i` sendo o cluster e `j` a UP carrega:

```java
class Aresta {
    long   id;
    No     origem;               // cluster
    No     destino;              // UP
    double custoLogistico;       // dist × fatorSeveridade (usado pelo NS)
    int    capacidadeInferior;   // lower bound (normalmente 0)
    int    capacidadeSuperior;   // rastreadores disponíveis do tipo no cluster
    int    fluxo;                // quantidade alocada
    Estado estado;               // ARVORE | LOWER | UPPER
    boolean reversa;             // true para arestas do grafo residual
}
```

O custo logístico armazenado na aresta inclui o fator de severidade (ver seção 4.2). O custo real em km é recalculado no `Main` via Haversine para fins de comparação com o SSP.


## 2. Leitura dos Dados de Entrada

Idêntico ao grafo_alg1. Ver seção 2 da documentação do grafo_alg1.


## 3. Pré-processamento — DBSCAN e Prioridade por Severidade

### 3.1 Clusterização

Idêntico ao grafo_alg1. Com os dados de validação (541 rastreadores sintéticos), o DBSCAN formou **12 clusters**. Ver seção 3.1 da documentação do grafo_alg1 para a tabela completa.

### 3.2 Ordenação por severidade

As ocorrências são ordenadas por severidade antes da construção do grafo, idêntico ao grafo_alg1:

```java
ocorrencias.sort(Comparator.comparingInt(oc -> {
    switch (oc.getSeveridade()) {
        case "Alta":  return 0;
        case "Média": return 1;
        default:      return 2;
    }
}));
```

A ordenação por si só não garante prioridade no Network Simplex — ao contrário do SSP, que processa ocorrências em sequência, o NS resolve tudo simultaneamente. A prioridade é imposta via **fator de severidade** nas arestas (ver seção 4.2).


## 4. Construção do Grafo

### 4.1 Estrutura geral

```java
public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                      List<OcorrenciaIncendio> ocorrencias,
                                      String tipoRecurso,
                                      Map<String, Double> distanciaMaximaPorGrupo) {
    Grafo g = new Grafo(tipoRecurso);

    String grupo   = resolverGrupo(tipoRecurso);
    double distMax = Double.MAX_VALUE;
    if (distanciaMaximaPorGrupo != null && distanciaMaximaPorGrupo.containsKey(grupo))
        distMax = distanciaMaximaPorGrupo.get(grupo);

    // Nós de origem — clusters com disponibilidade > 0
    // Demanda negativa: convenção do NS (oferta = -disponibilidade)
    for (Cluster c : clusters) {
        int disp = c.getDisponibilidade(tipoRecurso);
        if (disp <= 0) continue;
        g.adicionarNoOrigem(c.getId());
        g.getNoPorId(c.getId()).setDemanda(-disp);
    }

    // Nós de destino — ocorrências com demanda pelo recurso
    for (OcorrenciaIncendio oc : ocorrencias) {
        int demanda = oc.getDemanda(tipoRecurso);
        if (demanda > 0)
            g.adicionarNoDestino(oc.getId(), demanda);
    }

    // Arestas com fator de severidade
    for (Cluster c : clusters) {
        int disp = c.getDisponibilidade(tipoRecurso);
        if (disp <= 0) continue;
        for (OcorrenciaIncendio oc : ocorrencias) {
            if (oc.getDemanda(tipoRecurso) <= 0) continue;
            double dist = calcularHaversine(...);
            if (dist > distMax) continue;
            double fatorSeveridade;
            switch (oc.getSeveridade()) {
                case "Alta":  fatorSeveridade = 0.5; break;
                case "Média": fatorSeveridade = 1.0; break;
                default:      fatorSeveridade = 2.0; break;
            }
            g.adicionarAresta(c.getId(), oc.getId(), dist * fatorSeveridade, disp);
        }
    }

    // Balanceamento (ver seção 4.3)
    ...
    return g;
}
```

### 4.2 Fator de severidade

O Network Simplex minimiza custo total — sem intervenção, trataria todas as ocorrências igualmente. Para impor prioridade por severidade, o custo de cada aresta é multiplicado por um fator:

| Severidade | Fator | Efeito |
|---|---|---|
| Alta | 0,5× | Custo percebido pela metade — NS prefere atender estas primeiro |
| Média | 1,0× | Custo real — sem alteração |
| Baixa | 2,0× | Custo dobrado — NS evita alocar aqui enquanto houver alternativas |

O custo armazenado na aresta é `distância × fator`. O custo real em km é recalculado externamente para fins de comparação.

### 4.3 Balanceamento do grafo

O Network Simplex exige que a soma das ofertas seja igual à soma das demandas (`somaOferta == somaDemanda`). Como isso raramente ocorre naturalmente, o `ConstrutorGrafo` adiciona nós artificiais de balanceamento:

**Oferta > Demanda:** adiciona nó transbordo fictício com demanda = excesso e arestas de custo 0 de cada origem para ele. O excesso de oferta é absorvido sem distorcer o ótimo real.

**Demanda > Oferta:** adiciona nó fonte fictício com oferta = déficit e arestas de custo 0 dele para cada destino. O NS aloca o máximo possível; o déficit residual é reportado como `[PARCIAL]` ou `[ALERTA]`.

```java
if (desequilibrio < 0) {
    // Oferta > Demanda
    No transbordo = g.adicionarNoArtificial(idTransbordo);
    transbordo.setDemanda(-desequilibrio);
    for (No origem : g.getNosOrigem())
        g.adicionarArestaArtificial(origem, transbordo, 0.0, Math.abs(origem.getDemanda()));

} else if (desequilibrio > 0) {
    // Demanda > Oferta
    No fonte = g.adicionarNoArtificial(idFonte);
    fonte.setDemanda(-desequilibrio);
    for (No destino : g.getNosDestino())
        g.adicionarArestaArtificial(fonte, destino, 0.0, desequilibrio);
}
```

**Por que custo 0 e não Big-M:** usar Big-M nos nós de balanceamento criaria dois caminhos de custo idêntico com as arestas artificiais do `InicializadorRede`, causando ciclos degenerados no pivoteamento.

**Por que `adicionarNoArtificial` e não `adicionarNoOrigem/Destino`:** nós de balanceamento não devem ser tratados pelo `InicializadorRede` como origens ou destinos reais. Se fossem adicionados às listas reais, o inicializador criaria arestas Big-M para eles, causando os mesmos ciclos degenerados.


## 5. Algoritmo — Network Simplex

### 5.1 O que é o Network Simplex e como funciona

O **Network Simplex** é uma especialização do algoritmo Simplex para problemas de Fluxo de Custo Mínimo em redes. Ao contrário do SSP (que é guloso e iterativo), o NS resolve o problema **globalmente** — considera todos os clusters e todas as UPs simultaneamente e encontra a alocação de custo mínimo que respeita todas as capacidades e demandas de uma vez.

O algoritmo mantém uma **árvore geradora básica** da rede e pivota arestas até que nenhuma melhoria seja possível (condição de otimalidade pelos custos reduzidos).

### 5.2 Por que Network Simplex

O Network Simplex é o estado da arte para Fluxo de Custo Mínimo em redes esparsas (Ahuja, Magnanti e Orlin, 1993):

- Solução **ótima global** — minimiza o custo total considerando todas as alocações simultaneamente
- Pelo Teorema da Integralidade de Fluxo, produz soluções inteiras quando capacidades e demandas são inteiras
- Na prática, complexidade quase-linear — muito eficiente para grafos esparsos como o bipartido construído
- Maximiza a utilização do estoque disponível em cenários de escassez — ao contrário do SSP guloso, distribui recursos de forma global sem desperdiçar capacidade

### 5.3 Etapas do algoritmo

```
1. Inicialização (InicializadorRede)
   └── Cria nó artificial raiz
   └── Cria arestas Big-M para todas as origens e destinos reais
   └── Conecta nós de balanceamento à árvore
   └── Define fluxo inicial e calcula potenciais duais

2. Iteração (NetworkSimplex)
   └── Seleciona aresta entrante — regra de Dantzig (maior violação de custo reduzido)
   └── Determina ciclo, delta e aresta sainte — percorre árvore até o LCA
   └── Pivota — envia delta de fluxo e atualiza árvore
   └── Repete até nenhuma violação (solução ótima) ou MAX_ITERACOES

3. Verificação final
   └── Arestas artificiais de origens/destinos reais com fluxo > 0 → déficit real
   └── Arestas de balanceamento com fluxo > 0 → normal (excesso/déficit estrutural)
```

### 5.4 Condições de otimalidade

Para cada aresta não-básica, o custo reduzido `c̄ij = cij − πi + πj` deve satisfazer:

- `c̄ij ≥ 0` para arestas **LOWER** (no limite inferior)
- `c̄ij ≤ 0` para arestas **UPPER** (no limite superior)
- `c̄ij = 0` para arestas **ARVORE** (garantido pelo cálculo de potenciais)

### 5.5 Inicialização Big-M

```java
public ArvoreBase inicializar() {
    // 1. Cria nó artificial raiz
    noArtificial = g.adicionarNoArtificial(idArtificial);

    // 2. Origens → Artificial  (fluxo = oferta)
    for (No no : g.getNosOrigem()) {
        int oferta = Math.abs(no.getDemanda());
        Aresta art = g.adicionarArestaArtificial(no, noArtificial, BIG_M, oferta + 1);
        art.setFluxo(oferta);
        art.setEstado(ARVORE);
    }

    // 3. Artificial → Destinos  (fluxo = demanda)
    for (No no : g.getNosDestino()) {
        Aresta art = g.adicionarArestaArtificial(noArtificial, no, BIG_M, demanda + 1);
        art.setFluxo(demanda);
        art.setEstado(ARVORE);
    }

    // 4. Conecta nós de balanceamento à árvore (evita potencial 0 distorcido)
    for (No no : g.getTodosNos()) {
        if (no.getPai() != null) continue; // já conectado
        // cria aresta Big-M para/de noArtificial conforme sinal da demanda
    }

    // 5. Arestas reais → LOWER (não-básicas)
    // 6. Calcula potenciais duais via BFS
}
```

### 5.6 Envio de fluxo no ciclo (ArvoreBase)

O ciclo orientado quando `aumentando=true` (aresta LOWER, u→v) é: **u →(entrante)→ v → lca → u**.

A orientação de cada aresta no caminho determina se o fluxo aumenta ou diminui:

**Lado u** (ciclo desce `lca→u` — percorremos subindo `u→lca`):
- `aresta pai→atual`: ciclo DIRETO → `+delta`
- `aresta atual→pai`: ciclo REVERSO → `-delta`

**Lado v** (ciclo sobe `v→lca` — percorremos também subindo):
- `aresta atual→pai`: ciclo DIRETO → `+delta`
- `aresta pai→atual`: ciclo REVERSO → `-delta`

Os dois lados usam comparações **opostas** (`pai` vs `atual`) porque o ciclo desce em u e sobe em v. O `determinarPivo` em `NetworkSimplex` espelha exatamente essa mesma lógica para calcular o delta correto antes de enviar fluxo.

### 5.7 Detecção de infactibilidade

Após a convergência, arestas artificiais de **origens e destinos reais** com fluxo > 0 indicam que aquela demanda não pôde ser satisfeita. Arestas de **nós de balanceamento** com fluxo > 0 são normais — representam excesso ou déficit estrutural do grafo.

```java
// Apenas arestas de origens/destinos reais indicam infactibilidade
public boolean solucaoUsaArtificiais() {
    for (Aresta a : arestasArtificiais)  // lista separada das de balanceamento
        if (a.getFluxo() > 0 && a.isBasica()) return true;
    return false;
}
```

### 5.8 Estrutura de arquivos

```
/apps/grafo_alg2/src/main/java/grafo2/
|-- Grafo.java                    # Grafo de fluxo com nós artificiais e balanceamento
|-- No.java                       # Nó com demanda, potencial e ponteiros de árvore
|-- Aresta.java                   # Aresta com estado ARVORE/LOWER/UPPER e reversa
|-- ConstrutorGrafo.java          # Constrói grafo com fator de severidade e balanceamento
|-- InicializadorRede.java        # Solução básica inicial via Big-M
|-- ArvoreBase.java               # Árvore geradora básica, potenciais e pivôs
|-- NetworkSimplex.java           # Algoritmo principal — seleção e pivoteamento
|-- ResultadoNetworkSimplex.java  # Status, custo, alocação e déficit
|-- ResultadoAlocacao.java        # Alocações, distâncias reais e status de atendimento
|-- DBScan.java                   # Clusterização de rastreadores
|-- Cluster.java                  # Nó de origem — agrupa rastreadores
|-- LeitorDados.java              # Leitura dos arquivos xlsx
|-- Main.java                     # Validação com 3 cenários de carga
```


## 6. Testes e Resultados

### 6.1 Demonstração passo a passo

Mesmo caso controlado do grafo_alg1 — **2 clusters**, **2 ocorrências**, **Avião**:

| Cluster | Aviões | Centroide |
|---|---|---|
| C1 | 3 | (-54,70, -22,81) |
| C2 | 2 | (-49,10, -16,90) |

| Ocorrência | Severidade | Demanda |
|---|---|---|
| OC1 — C2DO | Alta | 2 |
| OC2 — C1EL | Baixa | 3 |

**Custos percebidos pelo NS** (distância × fator):

| | OC1 (Alta, ×0,5) | OC2 (Baixa, ×2,0) |
|---|---|---|
| C1 | 48 × 0,5 = **24** | 310 × 2,0 = 620 |
| C2 | 290 × 0,5 = 145 | 42 × 2,0 = **84** |

O NS resolve globalmente: C1→OC1 com fluxo=2, C2→OC2 com fluxo=2, C1→OC2 com fluxo=1. Custo percebido total: (2×24) + (2×84) + (1×620) = 836. Custo real: (2×48) + (2×42) + (1×310) = 490 km — idêntico ao SSP neste caso, pois ambos chegam à mesma alocação ótima.

### 6.2 Resultados com dados reais — 3 cenários de carga

Execução com 541 rastreadores sintéticos, 12 clusters, filtro aereo=600 km e terrestre=400 km. Custo total em km calculado como `soma(distância_real × quantidade)` — sem fator de severidade, comparável diretamente com o SSP.

**Tabela 1 — Cenário 1: 10 ocorrências, demanda alta por UP**

| Recurso | Estoque | Alocado | Demanda | OK | PARCIAL | ALERTA | Custo total (km) | Tempo |
|---|---|---|---|---|---|---|---|---|
| Avião | 66 | 54 | 91 | 5 | 1 | 4 | 18.200 | 49 ms |
| Helicóptero | 50 | 45 | 70 | 6 | 1 | 3 | 15.267 | 18 ms |
| Veículo 4x4 | 88 | 64 | 117 | 4 | 3 | 3 | 20.582 | 6 ms |
| Veículo 4x2 | 101 | 82 | 140 | 4 | 3 | 3 | 27.117 | 2 ms |
| Veículo Pipa | 137 | 96 | 178 | 3 | 4 | 3 | 29.988 | 1 ms |
| Veículo Multi Uso | 99 | 75 | 126 | 4 | 3 | 3 | 24.964 | 2 ms |
| **Total** | **541** | **416** | **722** | **26** | **15** | **19** | — | **78 ms** |

**Tabela 2 — Cenário 2: 30 ocorrências, demanda média por UP**

| Recurso | Estoque | Alocado | Demanda | OK | PARCIAL | ALERTA | Custo total (km) | Tempo |
|---|---|---|---|---|---|---|---|---|
| Avião | 66 | 54 | 74 | 21 | 1 | 8 | 16.941 | 6 ms |
| Helicóptero | 50 | 45 | 73 | 19 | 0 | 11 | 14.391 | 9 ms |
| Veículo 4x4 | 88 | 64 | 113 | 17 | 2 | 11 | 19.613 | 9 ms |
| Veículo 4x2 | 101 | 82 | 126 | 20 | 1 | 9 | 26.195 | 13 ms |
| Veículo Pipa | 137 | 96 | 151 | 18 | 1 | 11 | 27.950 | 5 ms |
| Veículo Multi Uso | 99 | 75 | 121 | 18 | 2 | 10 | 24.160 | 6 ms |
| **Total** | **541** | **416** | **658** | **113** | **7** | **60** | — | **48 ms** |

**Tabela 3 — Cenário 3: 59 ocorrências, demanda baixa (stress)**

| Recurso | Estoque | Alocado | Demanda | OK | PARCIAL | ALERTA | Custo total (km) | Tempo |
|---|---|---|---|---|---|---|---|---|
| Avião | 66 | 54 | 85 | 37 | 0 | 22 | 17.070 | 25 ms |
| Helicóptero | 50 | 45 | 87 | 32 | 0 | 27 | 14.708 | 19 ms |
| Veículo 4x4 | 88 | 58 | 90 | 40 | 0 | 19 | 16.981 | 19 ms |
| Veículo 4x2 | 101 | 75 | 96 | 45 | 1 | 13 | 23.797 | 35 ms |
| Veículo Pipa | 137 | 94 | 143 | 39 | 1 | 19 | 27.924 | 35 ms |
| Veículo Multi Uso | 99 | 69 | 95 | 43 | 0 | 16 | 21.608 | 29 ms |
| **Total** | **541** | **395** | **596** | **236** | **2** | **116** | — | **162 ms** |

**Classificação de atendimento para o front-end:**

| Status | Condição | Uso sugerido no front |
|---|---|---|
| `[OK]` | demanda totalmente satisfeita | marcador verde |
| `[PARCIAL]` | recebeu recursos, mas não o suficiente | marcador amarelo |
| `[ALERTA]` | nenhum recurso alocado | marcador vermelho |

**Exemplo de output de alocações — Avião, Cenário 1:**

```
Cluster 1            -> T2AC     | Qtd: 1
Cluster 2            -> C1CH     | Qtd: 5
Cluster 3            -> T1CE     | Qtd: 4
Cluster 4            -> T2AC     | Qtd: 1
Cluster 4            -> T8BC     | Qtd: 1
Cluster 5            -> T1CE     | Qtd: 1
Cluster 5            -> T3BH     | Qtd: 3
Cluster 7            -> T1CE     | Qtd: 5
Cluster 8            -> T2AC     | Qtd: 2
Cluster 8            -> T6A1     | Qtd: 2
Cluster 9            -> T2AC     | Qtd: 6
Cluster 10           -> C1CH     | Qtd: 3
Cluster 10           -> T8BC     | Qtd: 9
Cluster 11           -> T3BH     | Qtd: 1
Cluster 11           -> T6A1     | Qtd: 6
Cluster 12           -> T3BH     | Qtd: 4
```

Cada linha representa um cluster com a quantidade total enviada para aquela UP. Um cluster pode aparecer em múltiplas linhas quando atende mais de uma UP — o NS distribui globalmente.

### 6.3 Complexidade do algoritmo

**DBSCAN — O(N²):** executado uma vez ao iniciar.

**Construção do grafo — O(C × U):** C clusters × U ocorrências. O filtro de distância reduz o número real de arestas.

**Network Simplex — O(V × E × log V × log(V × C))** no pior caso teórico, onde V = nós, E = arestas e C = custo máximo. Na prática, com grafos esparsos bipartidos, a convergência é muito mais rápida.

| Parâmetro | C1 | C2 | C3 |
|---|---|---|---|
| Ocorrências (U) | 10 | 30 | 59 |
| Clusters (C) | 12 | 12 | 12 |
| Tempo total | 78 ms | 48 ms | 162 ms |

O Cenário 3 foi o mais lento porque o maior número de ocorrências aumenta o tamanho do grafo e o número de pivôs necessários para convergência. O Cenário 1 tem menor contagem de nós mas demanda alta por UP, exigindo mais pivôs por par cluster–UP.


## 7. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.

ESTER, M. et al. A density-based algorithm for discovering clusters in large spatial databases with noise. *Proceedings of KDD-96*, 1996.

ORLIN, J. B. A faster strongly polynomial minimum cost flow algorithm. *Operations Research*, v. 41, n. 2, p. 338–350, 1993.
