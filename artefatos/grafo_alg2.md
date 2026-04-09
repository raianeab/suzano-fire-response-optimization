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
    long    id;
    No      origem;              // cluster
    No      destino;             // UP
    double  custoLogistico;      // dist × fatorSeveridade (usado pelo NS)
    int     capacidadeInferior;  // lower bound (normalmente 0)
    int     capacidadeSuperior;  // rastreadores disponíveis do tipo no cluster
    int     fluxo;               // quantidade alocada
    Estado  estado;              // ARVORE | LOWER | UPPER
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

As ocorrências são ordenadas por severidade antes da construção do grafo, idêntico ao grafo_alg1. A ordenação por si só não garante prioridade no Network Simplex — ao contrário do SSP, que processa ocorrências em sequência, o NS resolve tudo simultaneamente. A prioridade é imposta via **fator de severidade** nas arestas (ver seção 4.2).


## 4. Construção do Grafo

### 4.1 Estrutura geral

```java
public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                      List<OcorrenciaIncendio> ocorrencias,
                                      String tipoRecurso,
                                      Map<String, Double> distanciaMaximaPorGrupo) {
    Grafo g = new Grafo(tipoRecurso);

    // Nós de origem com demanda negativa (oferta = -disponibilidade)
    for (Cluster c : clusters) {
        int disp = c.getDisponibilidade(tipoRecurso);
        if (disp <= 0) continue;
        g.adicionarNoOrigem(c.getId());
        g.getNoPorId(c.getId()).setDemanda(-disp);
    }

    // Nós de destino com demanda positiva
    for (OcorrenciaIncendio oc : ocorrencias) {
        int demanda = oc.getDemanda(tipoRecurso);
        if (demanda > 0)
            g.adicionarNoDestino(oc.getId(), demanda);
    }

    // Arestas com custo ponderado por severidade
    for (Cluster c : clusters) {
        for (OcorrenciaIncendio oc : ocorrencias) {
            double dist = calcularHaversine(...);
            if (dist > distMax) continue;
            double fator = fatorSeveridade(oc.getSeveridade()); // 0.5 / 1.0 / 2.0
            g.adicionarAresta(c.getId(), oc.getId(), dist * fator, disp);
        }
    }

    // Balanceamento — ver seção 4.3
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

O custo armazenado na aresta é `distância × fator`. O custo real em km é recalculado externamente para fins de comparação com o SSP.

### 4.3 Balanceamento do grafo

O Network Simplex exige `somaOferta == somaDemanda`. Como isso raramente ocorre naturalmente, o `ConstrutorGrafo` adiciona nós artificiais:

**Oferta > Demanda:** nó transbordo com demanda = excesso e arestas de custo 0 de cada origem.

**Demanda > Oferta:** nó fonte com oferta = déficit e arestas de custo 0 para cada destino.

Custo 0 (não Big-M) para evitar ciclos degenerados com as arestas do `InicializadorRede`. Nós adicionados via `adicionarNoArtificial` para não serem tratados como origens/destinos reais pelo inicializador.


## 5. Algoritmo — Network Simplex

### 5.1 O que é o Network Simplex e como funciona

O **Network Simplex** é uma especialização do algoritmo Simplex para Fluxo de Custo Mínimo em redes. Resolve o problema **globalmente** — considera todos os clusters e todas as UPs simultaneamente. Mantém uma **árvore geradora básica** e pivota arestas até a otimalidade.

A cada iteração:

1. Calcula **potenciais** π via BFS na árvore
2. Calcula **custo reduzido** `c̄ij = cij − πi + πj` de cada aresta não-básica
3. Seleciona aresta entrante pela **regra de Dantzig** (maior violação)
4. Determina o ciclo e a **aresta sainte** percorrendo até o LCA
5. **Pivota** — envia delta de fluxo e atualiza a árvore

### 5.2 Por que Network Simplex

- Solução **ótima global** — minimiza custo total considerando todas as alocações simultaneamente
- Teorema da Integralidade de Fluxo — soluções inteiras quando capacidades e demandas são inteiras
- Maximiza a utilização do estoque disponível em cenários de escassez

### 5.3 Condições de otimalidade

- `c̄ij ≥ 0` para arestas **LOWER**
- `c̄ij ≤ 0` para arestas **UPPER**
- `c̄ij = 0` para arestas **ARVORE**

### 5.4 Output — rastreador representativo

O output identifica cada cluster pelo **rastreador representativo** — o primeiro rastreador do tipo encontrado na lista interna do cluster, sem filtro de disponibilidade. Mesmo padrão do grafo_alg1:

- Sempre o mesmo rastreador para aquele cluster e tipo, independente de quantas UPs atende
- ID real do xlsx — não um índice sequencial
- Usado só para identificação no output; controle de disponibilidade é rastreador a rastreador

### 5.5 Estrutura de arquivos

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

O NS resolve globalmente: C1→OC1 com fluxo=2, C2→OC2 com fluxo=2, C1→OC2 com fluxo=1. Custo real: (2×48) + (2×42) + (1×310) = **490 km** — idêntico ao SSP neste caso.

### 6.2 Resultados com dados reais — 3 cenários de carga

Execução com 541 rastreadores sintéticos, 12 clusters, filtro aereo=600 km e terrestre=400 km. Custo total = `soma(distância_real × quantidade)` sem fator, comparável com o SSP.

**Tabela 1 — Cenário 1: 10 ocorrências, demanda alta por UP**

| Recurso | Estoque | Alocado | Demanda | OK | PARCIAL | ALERTA | Custo total (km) | Tempo |
|---|---|---|---|---|---|---|---|---|
| Avião | 66 | 54 | 91 | 6 | 0 | 4 | 24.737,99 | 52 ms |
| Helicóptero | 50 | 45 | 70 | 6 | 1 | 3 | 18.912,31 | 13 ms |
| Veículo 4x4 | 88 | 34 | 117 | 2 | 2 | 6 | 10.962,79 | 4 ms |
| Veículo 4x2 | 101 | 31 | 140 | 2 | 2 | 6 | 9.612,18 | 2 ms |
| Veículo Pipa | 137 | 53 | 178 | 2 | 2 | 6 | 17.656,99 | 0 ms |
| Veículo Multi Uso | 99 | 31 | 126 | 1 | 2 | 7 | 9.786,39 | 2 ms |
| **Total** | **541** | **248** | **722** | **19** | **9** | **32** | — | **127 ms** |

> **Nota:** T6CV, T6CN e T8BI ficam em ALERTA para todos os tipos de recurso — estão fora do raio de alcance (>600 km aéreo, >400 km terrestre) de qualquer cluster.

**Tabela 2 — Cenário 2: 30 ocorrências, demanda média por UP**

| Recurso | Estoque | Alocado | Demanda | OK | PARCIAL | ALERTA | Custo total (km) | Tempo |
|---|---|---|---|---|---|---|---|---|
| Avião | 66 | 54 | 74 | 21 | 1 | 8 | 22.862,84 | 11 ms |
| Helicóptero | 50 | 45 | 73 | 19 | 1 | 10 | 18.438,59 | 10 ms |
| Veículo 4x4 | 88 | 39 | 113 | 10 | 1 | 19 | 13.049,88 | 3 ms |
| Veículo 4x2 | 101 | 35 | 126 | 8 | 2 | 20 | 11.023,56 | 4 ms |
| Veículo Pipa | 137 | 58 | 151 | 11 | 0 | 19 | 19.513,74 | 2 ms |
| Veículo Multi Uso | 99 | 35 | 121 | 8 | 1 | 21 | 11.353,80 | 2 ms |
| **Total** | **541** | **266** | **658** | **77** | **6** | **97** | — | **40 ms** |

**Tabela 3 — Cenário 3: 59 ocorrências, demanda baixa (stress)**

| Recurso | Estoque | Alocado | Demanda | OK | PARCIAL | ALERTA | Custo total (km) | Tempo |
|---|---|---|---|---|---|---|---|---|
| Avião | 66 | 54 | 85 | 37 | 0 | 22 | 22.631,64 | 25 ms |
| Helicóptero | 50 | 45 | 87 | 32 | 0 | 27 | 18.552,37 | 18 ms |
| Veículo 4x4 | 88 | 34 | 90 | 24 | 0 | 35 | 11.066,26 | 6 ms |
| Veículo 4x2 | 101 | 31 | 96 | 19 | 0 | 40 | 9.896,09 | 5 ms |
| Veículo Pipa | 137 | 53 | 143 | 21 | 1 | 37 | 17.476,45 | 5 ms |
| Veículo Multi Uso | 99 | 31 | 95 | 19 | 1 | 39 | 10.215,63 | 5 ms |
| **Total** | **541** | **248** | **596** | **152** | **2** | **200** | — | **74 ms** |

**Classificação de atendimento para o front-end:**

| Status | Condição | Uso sugerido no front |
|---|---|---|
| `[OK]` | demanda totalmente satisfeita | marcador verde |
| `[PARCIAL]` | recebeu recursos, mas não o suficiente | marcador amarelo |
| `[ALERTA]` | nenhum recurso alocado | marcador vermelho |

**Exemplo de output de alocações — Avião, Cenário 1:**

```
Rastreador 001       -> T2AC     | Qtd: 1
Rastreador 029       -> T8BC     | Qtd: 5
Rastreador 079       -> T1CE     | Qtd: 4
Rastreador 117       -> T2AC     | Qtd: 2
Rastreador 153       -> T1CE     | Qtd: 2
Rastreador 153       -> T6A1     | Qtd: 2
Rastreador 250       -> T6A1     | Qtd: 4
Rastreador 250       -> T8BC     | Qtd: 1
Rastreador 301       -> T1CE     | Qtd: 4
Rastreador 333       -> T3BH     | Qtd: 4
Rastreador 333       -> T6A1     | Qtd: 2
Rastreador 389       -> T2AC     | Qtd: 7
Rastreador 389       -> T3BB     | Qtd: 1
Rastreador 389       -> T8BC     | Qtd: 4
Rastreador 448       -> T3BB     | Qtd: 7
Rastreador 448       -> T6A1     | Qtd: 6
Rastreador 522       -> T3BH     | Qtd: 4
```

Cada linha identifica o cluster pelo rastreador representativo — mesmo padrão do grafo_alg1. O mesmo representante pode aparecer em múltiplas linhas quando o cluster atende mais de uma UP, pois o NS distribui recursos globalmente entre todas as UPs simultaneamente.

### 6.3 Complexidade do algoritmo

**DBSCAN — O(N²):** executado uma vez ao iniciar.

**Construção do grafo — O(C × U):** C clusters × U ocorrências. O filtro de distância reduz o número real de arestas.

**Network Simplex — O(K × C × U)** por iteração de pivô, onde K é o número de pivôs até a convergência.

| Parâmetro | C1 | C2 | C3 |
|---|---|---|---|
| Ocorrências (U) | 10 | 30 | 59 |
| Clusters (C) | 12 | 12 | 12 |
| Tempo total | 127 ms | 40 ms | 74 ms |

O Cenário 3 foi o mais lento porque o maior número de ocorrências aumenta o tamanho do grafo e o número de pivôs necessários. O Cenário 1, apesar de ter menos ocorrências, tem demanda alta por UP exigindo mais pivôs por par cluster–UP.

### 6.4 Fator de severidade no custo logístico

| Severidade | Fator |
|---|---|
| Alta | 0,5 |
| Média | 1,0 |
| Baixa | 2,0 |

Usado exclusivamente pelo NS para guiar a alocação. O custo total reportado usa sempre a distância Haversine real sem fator, para ser comparável com o SSP.


## 7. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.

ESTER, M. et al. A density-based algorithm for discovering clusters in large spatial databases with noise. *Proceedings of KDD-96*, 1996.

ORLIN, J. B. A faster strongly polynomial minimum cost flow algorithm. *Operations Research*, v. 41, n. 2, p. 338–350, 1993.
