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

Cada linha representa um recurso físico com sua localização geográfica atual.

### 1.2 Clusterização via DBSCAN

Antes de construir o grafo, os rastreadores são agrupados geograficamente pelo algoritmo **DBSCAN** (Density-Based Spatial Clustering of Applications with Noise). O DBSCAN agrupa rastreadores que estão dentro de um raio de **5 km** entre si, formando clusters que representam concentrações naturais de recursos no território.

Parâmetros utilizados:

- **Raio:** 5 km — distância máxima entre dois rastreadores para serem considerados vizinhos
- **minPts:** 2 — número mínimo de rastreadores para formar um cluster
- Rastreadores isolados (ruído) são encapsulados em **clusters individuais de tamanho 1**, garantindo que nenhum recurso seja descartado

O DBSCAN é executado **uma única vez ao iniciar o sistema**, com base nos rastreadores cadastrados no xlsx. Os clusters formados permanecem fixos durante toda a sessão.

### 1.3 Clusters como nós de origem

Cada cluster age como uma unidade de oferta no grafo — equivalente ao rastreador do modelo anterior, mas agora representando um agrupamento dinâmico de recursos próximos. O custo logístico de um cluster para uma UP é calculado pela distância Haversine entre o **centroide geográfico do cluster** e a UP.

A capacidade de um cluster para um tipo de recurso é a **contagem de rastreadores disponíveis** daquele tipo dentro do cluster. Quando um rastreador é alocado, o cluster escolhe internamente o primeiro disponível do tipo e o marca como indisponível.

### 1.4 Classes utilizadas

| Classe | Papel no grafo |
|---|---|
| `Rastreadores` | Unidade individual de recurso — carrega tipo, coordenadas e estado de disponibilidade |
| `Cluster` | Nó de origem — agrupa rastreadores próximos, calcula centroide, gerencia alocação interna |
| `DBSCAN` | Agrupa rastreadores em clusters por proximidade geográfica |
| `UnidadeProdutiva` | Nó de destino — carrega coordenadas e hierarquia territorial |
| `OcorrenciaIncendio` | Associa uma UP a um foco ativo; fornece demanda por recurso, coordenadas e severidade |

### 1.5 Arestas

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

O formato do `rastreadores.xlsx` foi simplificado em relação ao modelo anterior: em vez de colunas de quantidade por tipo de recurso, cada linha representa um único rastreador instalado em um veículo específico. A coluna `Tipo` indica qual recurso aquele rastreador representa.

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

Um grafo é construído para cada tipo de recurso presente nas ocorrências ativas. O `ConstrutorGrafo` percorre todos os pares cluster–ocorrência e cria uma aresta direta para cada par válido:

```java
public Grafo construirGrafoIndividual(List<Cluster> clusters,
                                      List<OcorrenciaIncendio> ocorrencias,
                                      String tipoRecurso) {
    Grafo g = new Grafo();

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

    // Arestas — distância do centroide do cluster à UP
    // Capacidade = quantidade de rastreadores disponíveis do tipo no cluster
    for (Cluster c : clusters) {
        int disponibilidade = c.getDisponibilidade(tipoRecurso);
        if (disponibilidade <= 0) continue;
        for (OcorrenciaIncendio oc : ocorrencias) {
            if (oc.getDemanda(tipoRecurso) <= 0) continue;
            double dist = calcularHaversine(
                    c.getCentroideLatitude(), c.getCentroideLongitude(),
                    oc.getLatitude(), oc.getLongitude()
            );
            g.adicionarAresta(c.getId(), oc.getId(), dist, disponibilidade);
        }
    }

    return g;
}
```

O método `construirGrafoIndividual` é chamado diretamente para o tipo de recurso sendo processado, evitando o problema de inferência de tipo a partir das ocorrências quando múltiplos tipos acumulam ao longo do loop de execução.


## 5. Algoritmo — Successive Shortest Paths (SSP)

### 5.1 O que é o SSP e como funciona

O **Successive Shortest Paths (SSP)** é um algoritmo para resolução de problemas de **Fluxo de Custo Mínimo** (Ahuja, Magnanti e Orlin, 1993). A ideia central é simples: em vez de tentar resolver o problema de alocação inteiro de uma vez, o SSP resolve **um caminho de cada vez**, sempre escolhendo o de menor custo disponível.

O funcionamento segue três passos repetidos até que toda a demanda seja satisfeita ou não haja mais capacidade disponível:

1. **Encontrar o caminho de menor custo** — para cada ocorrência com demanda pendente, o Dijkstra busca o cluster mais próximo com rastreadores disponíveis do tipo solicitado.
2. **Alocar um rastreador do cluster** — o cluster escolhe internamente o primeiro rastreador disponível do tipo e o marca como alocado. O fluxo da aresta aumenta em 1.
3. **Atualizar o estado** — reduz a demanda da ocorrência e sincroniza a capacidade das arestas do cluster para refletir a disponibilidade real restante.

Esse processo garante que, a cada iteração, o custo incremental adicionado à solução é o mínimo possível — o que, pelo **Teorema da Integralidade de Fluxo**, leva à solução de custo mínimo global quando capacidades e demandas são inteiras.

Como cada rastreador é uma unidade indivisível, o fluxo por aresta é sempre **0 ou 1** por iteração — o SSP aloca um rastreador por vez, em ordem de proximidade.

### 5.2 Por que SSP

O SSP é um algoritmo clássico da literatura para resolução de problemas de **Fluxo de Custo Mínimo** (Ahuja, Magnanti e Orlin, 1993), que é exatamente a classe do problema modelado. Vantagens diretas para este caso:

- Estrutura compatível com o grafo bipartido construído;
- Pelo Teorema da Integralidade de Fluxo, produz soluções naturalmente inteiras quando capacidades e demandas são inteiras — sem necessidade de variáveis binárias;
- Complexidade polinomial, viável para execução em tempo real.

### 5.3 Simplificações justificadas

**Dijkstra sem Bellman-Ford e sem potenciais de Johnson:** A formulação geral do SSP usa Bellman-Ford na primeira iteração para calcular potenciais de Johnson, garantindo custos não-negativos no grafo residual. Nesta implementação, como o grafo é bipartido com um único nível de arestas (cluster → UP) e não há priorização entre ocorrências, o algoritmo nunca precisa desfazer uma alocação já feita. Portanto, arestas reversas nunca são criadas e custos negativos nunca ocorrem, tornando Bellman-Ford e potenciais de Johnson desnecessários.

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

    // Registra demanda original antes de alocar — necessário para
    // classificar o atendimento após o SSP (atendida, parcial, nao atendida)
    for (No destino : g.getNosDestino())
        resultado.registrarDemandaOriginal(destino.getId(), destino.getDemanda());

    while (g.temDemandaInsatisfeita()) {
        boolean enviouFluxo = false;

        for (No destino : g.getNosDestino()) {
            if (destino.getDemanda() <= 0)
                continue;

            Aresta aresta = dijkstra.menorCaminho(g, destino.getId());
            if (aresta == null) continue;
            if (aresta.getCapacidadeResidual() <= 0) continue;

            Cluster cluster = clusterPorId.get(aresta.getRastreadorId());
            if (cluster == null) continue;

            // Aloca um rastreador do cluster — o cluster escolhe internamente
            Rastreadores rastreadorAlocado = cluster.alocarRastreador(tipoRecurso);
            if (rastreadorAlocado == null) continue;

            // Fluxo sempre 1 — rastreador é unidade indivisível
            aresta.setFluxo(aresta.getFluxo() + 1);
            destino.setDemanda(destino.getDemanda() - 1);

            sincronizarCapacidadeArestas(g, cluster.getId(),
                    cluster.getDisponibilidade(tipoRecurso));

            // Registra o rastreador individual no resultado
            resultado.adicionarAlocacao(rastreadorAlocado.getId(), destino.getId(), 1);
            resultado.registrarDistancia(rastreadorAlocado.getId(), destino.getId(),
                    aresta.getCustoLogistico());

            enviouFluxo = true;
        }

        if (!enviouFluxo) break;
    }

    // Registra demandas restantes para classificacao do atendimento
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
|-- ConstrutorGrafo.java      # Construcao do grafo a partir dos clusters e ocorrencias
|-- LeitorDados.java          # Leitura dos arquivos xlsx do parceiro
|-- ResultadoAlocacao.java    # Estrutura de saida com alocacoes, agregacoes e status
|-- Main.java                 # Ponto de entrada — execucao do algoritmo
```


## 6. Testes e Resultados

### 6.1 Testes unitários

Testes unitários foram implementados em `/apps/grafo_alg1/src/test/java/grafo/` cobrindo os três componentes principais:

| Classe de teste | O que verifica |
|---|---|
| `ConstrutorGrafoTest` | Geração correta de grafos por tipo de recurso; exclusão de clusters sem o recurso necessário; exclusão de clusters com rastreadores todos alocados |
| `DijkstraTest` | Seleção da aresta de menor custo; comportamento com capacidade zero; comportamento sem arestas |
| `SSPTest` | Alocação correta quando demanda é satisfeita; alocação parcial quando capacidade é insuficiente; alocação para múltiplas ocorrências simultâneas; complementação entre clusters; liberação de rastreadores ao encerrar ocorrência; verificação de que apenas rastreadores alocados são marcados como indisponíveis |

Todos os 10 testes passaram sem erros.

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

**Grafo construído:**

```
C1 (cap=3) --  48 km --> OC1 — C2DO (dem=2)  [Alta]
C1 (cap=3) -- 310 km --> OC2 — C1EL (dem=3)  [Baixa]
C2 (cap=2) -- 290 km --> OC1 — C2DO (dem=2)  [Alta]
C2 (cap=2) --  42 km --> OC2 — C1EL (dem=3)  [Baixa]
```

**Execução passo a passo do SSP:**

*Iteração 1 — processando OC1 (C2DO, Alta, demanda = 2):*
- Dijkstra compara custos para OC1: C1=48 km (menor), C2=290 km
- Cluster selecionado: C1 (48 km)
- C1.alocarRastreador("Aviao") → retorna R1, marca R1 como indisponivel
- fluxo(C1->OC1) = 1, demanda(OC1) = 1, disponibilidade(C1) = 2
- Sincroniza arestas de C1: cap passa a refletir disponibilidade = 2

*Iteração 1 — processando OC2 (C1EL, Baixa, demanda = 3):*
- Dijkstra compara custos para OC2: C1=310 km, C2=42 km (menor)
- Cluster selecionado: C2 (42 km)
- C2.alocarRastreador("Aviao") → retorna R4, marca R4 como indisponivel
- fluxo(C2->OC2) = 1, demanda(OC2) = 2, disponibilidade(C2) = 1

*Iteração 2 — processando OC1 (demanda = 1):*
- C1 ainda tem disponibilidade = 2 → C1.alocarRastreador → R2
- fluxo(C1->OC1) = 2, demanda(OC1) = 0 — satisfeita

*Iteração 2 — processando OC2 (demanda = 2):*
- C2 tem disponibilidade = 1 → C2.alocarRastreador → R5
- fluxo(C2->OC2) = 2, demanda(OC2) = 1
- C2 esgotado — próxima iteração usará C1

*Iteração 3 — processando OC2 (demanda = 1):*
- C2 esgotado (capacidadeResidual = 0)
- C1 ainda tem disponibilidade = 1 → C1.alocarRastreador → R3
- fluxo(C1->OC2) = 1, demanda(OC2) = 0 — satisfeita

*Verificação de término:*
- OC1: demanda = 0 — satisfeita
- OC2: demanda = 0 — satisfeita

**Resultado final:**

| Rastreador | Cluster | UP | Distância |
|---|---|---|---|
| R1 | C1 (48 km de C2DO) | OC1 — C2DO | 48 km |
| R2 | C1 (48 km de C2DO) | OC1 — C2DO | 48 km |
| R4 | C2 (42 km de C1EL) | OC2 — C1EL | 42 km |
| R5 | C2 (42 km de C1EL) | OC2 — C1EL | 42 km |
| R3 | C1 (310 km de C1EL) | OC2 — C1EL | 310 km |

**Custo logístico total: (2 x 48 km) + (2 x 42 km) + (1 x 310 km) = 96 + 84 + 310 = 490 km**

A ocorrência de **Alta severidade** (OC1) foi processada primeiro, garantindo que os clusters mais próximos foram alocados para ela. C2 — mais próximo de OC2 — foi parcialmente consumido por OC2 antes de seu estoque esgotar, e C1 complementou com o rastreador restante.

### 6.3 Resultados com dados reais — 10 ocorrências simultâneas

Execução realizada com os dados do parceiro Suzano (`Fazendas_MS_com_ID.xlsx`) e rastreadores de teste (`rastreadores.xlsx`), simulando **10 ocorrências simultâneas** em UPs fixas com severidades e demandas geradas por seed fixa (42) para reprodutibilidade.

**UPs utilizadas:** C1CH, T1CE, T2AC, T3BB, T3BH, T6A1, T6CN, T6CV, T8BC e T8BI.

**Severidades geradas e ordem de processamento:**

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

**Demandas por tipo (variáveis por ocorrência):**
- Avião: 2 a 3 unidades por UP — estoque total 19, demanda total 25
- Veículo 4x4: 5 a 8 unidades por UP — estoque total 44, demanda total 64
- Veículo 4x2: 5 a 9 unidades por UP — estoque total 46, demanda total 67

```
--- Iniciando Alocação: Avião (demanda total: 25 | por UP: variavel) ---

RELATORIO DE LOGISTICA - RECURSO: AVIAO
Rastreador 030      ->  CODIGO UP: UP: C1CH   | Qtd: 1 | Dist: 185,43 km
Rastreador 155      ->  CODIGO UP: UP: C1CH   | Qtd: 1 | Dist: 540,59 km
Rastreador 389      ->  CODIGO UP: UP: T1CE   | Qtd: 1 | Dist: 292,84 km
Rastreador 153      ->  CODIGO UP: UP: T1CE   | Qtd: 1 | Dist: 396,76 km
Rastreador 117      ->  CODIGO UP: UP: T2AC   | Qtd: 1 | Dist: 219,88 km
Rastreador 333      ->  CODIGO UP: UP: T2AC   | Qtd: 1 | Dist: 426,70 km
Rastreador 301      ->  CODIGO UP: UP: T3BB   | Qtd: 1 | Dist: 280,24 km
Rastreador 001      ->  CODIGO UP: UP: T3BB   | Qtd: 1 | Dist: 506,49 km
Rastreador 391      ->  CODIGO UP: UP: T3BH   | Qtd: 1 | Dist: 253,67 km
Rastreador 154      ->  CODIGO UP: UP: T3BH   | Qtd: 1 | Dist: 348,67 km
Rastreador 390      ->  CODIGO UP: UP: T6A1   | Qtd: 1 | Dist: 264,08 km
Rastreador 335      ->  CODIGO UP: UP: T6A1   | Qtd: 1 | Dist: 401,54 km
Rastreador 303      ->  CODIGO UP: UP: T6CN   | Qtd: 1 | Dist: 317,65 km
Rastreador 190      ->  CODIGO UP: UP: T6CN   | Qtd: 1 | Dist: 693,33 km
Rastreador 302      ->  CODIGO UP: UP: T6CV   | Qtd: 1 | Dist: 330,51 km
Rastreador 191      ->  CODIGO UP: UP: T6CV   | Qtd: 1 | Dist: 685,71 km
Rastreador 029      ->  CODIGO UP: UP: T8BC   | Qtd: 1 | Dist: 275,00 km
Rastreador 334      ->  CODIGO UP: UP: T8BC   | Qtd: 1 | Dist: 410,33 km
Rastreador 031      ->  CODIGO UP: UP: T8BI   | Qtd: 1 | Dist: 272,79 km

  STATUS DE ATENDIMENTO:

  [OK] Ocorrencias totalmente atendidas (5):
    UP: T2AC — demanda: 2 | alocado: 2
    UP: T3BB — demanda: 2 | alocado: 2
    UP: T8BC — demanda: 2 | alocado: 2
    UP: T3BH — demanda: 2 | alocado: 2
    UP: T6A1 — demanda: 2 | alocado: 2

  [PARCIAL] Ocorrencias parcialmente atendidas (5):
    UP: C1CH  — demanda: 3 | alocado: 2 | faltaram: 1
    UP: T6CV  — demanda: 3 | alocado: 2 | faltaram: 1
    UP: T6CN  — demanda: 3 | alocado: 2 | faltaram: 1
    UP: T1CE  — demanda: 3 | alocado: 2 | faltaram: 1
    UP: T8BI  — demanda: 3 | alocado: 1 | faltaram: 2

Tempo de execucao (Aviao): 70 ms

--- Iniciando Alocação: Veículo 4x4 (demanda total: 64 | por UP: variavel) ---

  STATUS DE ATENDIMENTO:

  [OK] Ocorrencias totalmente atendidas (1):
    UP: T2AC — demanda: 5 | alocado: 5

  [PARCIAL] Ocorrencias parcialmente atendidas (9):
    UP: C1CH  — demanda: 8 | alocado: 4 | faltaram: 4
    UP: T6CV  — demanda: 5 | alocado: 4 | faltaram: 1
    UP: T3BB  — demanda: 6 | alocado: 4 | faltaram: 2
    UP: T8BC  — demanda: 7 | alocado: 4 | faltaram: 3
    UP: T3BH  — demanda: 6 | alocado: 5 | faltaram: 1
    UP: T6CN  — demanda: 8 | alocado: 4 | faltaram: 4
    UP: T1CE  — demanda: 8 | alocado: 5 | faltaram: 3
    UP: T6A1  — demanda: 6 | alocado: 5 | faltaram: 1
    UP: T8BI  — demanda: 5 | alocado: 4 | faltaram: 1

Tempo de execucao (Veiculo 4x4): 17 ms

--- Iniciando Alocação: Veículo 4x2 (demanda total: 67 | por UP: variavel) ---

  STATUS DE ATENDIMENTO:

  [OK] Ocorrencias totalmente atendidas (3):
    UP: T3BH — demanda: 5 | alocado: 5
    UP: T1CE — demanda: 5 | alocado: 5
    UP: T6A1 — demanda: 5 | alocado: 5

  [PARCIAL] Ocorrencias parcialmente atendidas (7):
    UP: T2AC — demanda: 6 | alocado: 5 | faltaram: 1
    UP: C1CH — demanda: 7 | alocado: 5 | faltaram: 2
    UP: T6CV — demanda: 8 | alocado: 4 | faltaram: 4
    UP: T3BB — demanda: 7 | alocado: 4 | faltaram: 3
    UP: T8BC — demanda: 7 | alocado: 5 | faltaram: 2
    UP: T6CN — demanda: 8 | alocado: 4 | faltaram: 4
    UP: T8BI — demanda: 9 | alocado: 4 | faltaram: 5

Tempo de execucao (Veiculo 4x2): 14 ms

Tempo total de execucao: 129 ms
```

**Classificação de atendimento e uso pelo front-end:**

O `ResultadoAlocacao` classifica cada ocorrência em três categorias após a execução do SSP, permitindo que o front-end altere a cor do marcador da UP no mapa conforme o status:

| Status | Condição | Uso sugerido no front |
|---|---|---|
| `[OK]` | demanda totalmente satisfeita | marcador verde |
| `[PARCIAL]` | recebeu recursos, mas não o suficiente | marcador amarelo |
| `[ALERTA]` | nenhum recurso alocado | marcador vermelho |

**Agregações disponíveis para o front-end:**

O `ResultadoAlocacao` expõe quatro métodos de agregação para consulta pelo front:

| Método | Retorno |
|---|---|
| `agregarPorUP()` | `Map<Long, Integer>` — total por UP |
| `agregarPorFazenda(upPorId)` | `Map<String, Integer>` — total por fazenda |
| `agregarPorNucleo(upPorId)` | `Map<String, Integer>` — total por núcleo |
| `agregarPorEstado(upPorId)` | `Map<String, Integer>` — total por estado |

Exemplo de saída das agregações para Avião:

```
  Alocacoes por Nucleo:
    CS1: 2 unidade(s)
    MS1: 2 unidade(s)
    MS2: 2 unidade(s)
    MS3: 4 unidade(s)
    MS6: 6 unidade(s)
    MS8: 3 unidade(s)

  Alocacoes por Estado:
    MS: 6 unidade(s)
    SP: 13 unidade(s)
```

### 6.4 Complexidade do algoritmo

A complexidade do SSP implementado é analisada em três camadas: clusterização, construção do grafo e execução do algoritmo.

**DBSCAN — O(N²)**

O DBSCAN percorre todos os pares de rastreadores para calcular vizinhanças. Com N rastreadores, a complexidade é O(N²). Executado uma única vez ao iniciar o sistema, não impacta o tempo de resposta por ocorrência.

**Construção do grafo — O(C x U)**

Para cada tipo de recurso, o `ConstrutorGrafo` percorre todos os pares cluster–ocorrência. Com C clusters e U ocorrências ativas, o número de arestas criadas é no máximo C x U. O cálculo de Haversine é O(1) por par. A construção total é portanto O(C x U).

**Dijkstra simplificado — O(C x U) por chamada**

Como o grafo é bipartido com exatamente uma aresta entre cada cluster e cada ocorrência, o caminho mínimo até um nó de destino é encontrado percorrendo no máximo C arestas por ocorrência. O custo total por iteração do SSP é O(C x U).

**SSP completo — O(D x C x U)**

O SSP executa iterações até que toda a demanda seja satisfeita ou não haja mais capacidade. Cada iteração reduz a demanda de pelo menos um nó de destino em 1 (fluxo sempre 1 por aresta). No pior caso, a demanda total D é satisfeita uma unidade por vez. A complexidade total é:

```
O(D x C x U)
```

onde:
- **D** = demanda total agregada de todos os nós de destino
- **C** = número de clusters formados pelo DBSCAN
- **U** = número de ocorrências ativas com demanda do recurso

**Análise com os dados reais do parceiro**

| Parâmetro | Valor |
|---|---|
| Rastreadores totais (N) | 541 |
| Clusters formados (C) | 12 |
| Ocorrências simultâneas (U) | 10 |
| Demanda total — Avião (D) | 25 unidades |
| Demanda total — Veículo 4x4 (D) | 64 unidades |
| Demanda total — Veículo 4x2 (D) | 67 unidades |
| Arestas por grafo (C x U) | 120 |
| Tipos de recurso processados | 3 |

Com esses valores, o SSP executa no máximo D x 12 x 10 operações por tipo — compatível com os tempos medidos: 70 ms (Avião), 17 ms (Veículo 4x4) e 14 ms (Veículo 4x2), totalizando **129 ms** para os três tipos simultaneamente.

A clusterização reduz o número de nós de origem de 541 rastreadores para 12 clusters — redução de 97% — mantendo a qualidade da solução porque rastreadores dentro do mesmo cluster estão a menos de 5 km entre si.

### 6.5 Comparação com Network Simplex

A comparação com o algoritmo 2 (Network Simplex) será realizada após sua implementação em `/apps/grafo_alg2`.


## 7. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.

ESTER, M. et al. A density-based algorithm for discovering clusters in large spatial databases with noise. *Proceedings of the 2nd International Conference on Knowledge Discovery and Data Mining (KDD-96)*, 1996.
