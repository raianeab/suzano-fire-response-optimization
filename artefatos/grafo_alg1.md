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

O grafo é construído chamando `construirGrafoIndividual` diretamente para o tipo de recurso sendo processado. O método `construirGrafos` — que retorna uma lista de grafos inferindo os tipos a partir das ocorrências — não é utilizado no fluxo principal, pois quando as ocorrências acumulam múltiplos tipos de recurso ao longo do loop de execução, `grafos.get(0)` retornaria o grafo do primeiro tipo registrado, não necessariamente o tipo atual.


## 4. Algoritmo — Successive Shortest Paths (SSP)

### 4.1 O que é o SSP e como funciona

O **Successive Shortest Paths (SSP)** é um algoritmo para resolução de problemas de **Fluxo de Custo Mínimo** (Ahuja, Magnanti e Orlin, 1993). A ideia central é simples: em vez de tentar resolver o problema de alocação inteiro de uma vez, o SSP resolve **um caminho de cada vez**, sempre escolhendo o de menor custo disponível.

O funcionamento segue três passos repetidos até que toda a demanda seja satisfeita ou não haja mais capacidade disponível:

1. **Encontrar o caminho de menor custo** — para cada ocorrência com demanda pendente, o Dijkstra busca o rastreador mais próximo com capacidade residual positiva para aquele tipo de recurso.
2. **Enviar o máximo fluxo possível** — envia a menor quantidade entre a capacidade residual do rastreador e a demanda restante da ocorrência.
3. **Atualizar o estado** — reduz a demanda da ocorrência, reduz o estoque do rastreador e sincroniza a capacidade das arestas para refletir o estoque real.

Esse processo garante que, a cada iteração, o custo incremental adicionado à solução é o mínimo possível — o que, pelo **Teorema da Integralidade de Fluxo**, leva à solução de custo mínimo global quando capacidades e demandas são inteiras.

### 4.2 Por que SSP

O SSP é um algoritmo clássico da literatura para resolução de problemas de **Fluxo de Custo Mínimo** (Ahuja, Magnanti e Orlin, 1993), que é exatamente a classe do problema modelado. Vantagens diretas para este caso:

- Estrutura compatível com o grafo bipartido construído;
- Pelo Teorema da Integralidade de Fluxo, produz soluções naturalmente inteiras quando capacidades e demandas são inteiras — sem necessidade de variáveis binárias;
- Complexidade polinomial, viável para execução em tempo real.

### 4.3 Simplificações justificadas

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

### 4.4 Implementação do SSP

```java
public ResultadoAlocacao executar(Grafo g, List<Rastreadores> rastreadores, String tipoRecurso) {
    ResultadoAlocacao resultado = new ResultadoAlocacao();

    Map<Long, Rastreadores> rastreadorPorId = new HashMap<>();
    for (Rastreadores r : rastreadores)
        rastreadorPorId.put(r.getId(), r);

    while (g.temDemandaInsatisfeita()) {
        boolean enviouFluxo = false;

        for (No destino : g.getNosDestino()) {
            if (destino.getDemanda() <= 0)
                continue;

            Aresta aresta = dijkstra.menorCaminho(g, destino.getId());
            if (aresta == null)
                continue;
            if (aresta.getCapacidadeResidual() <= 0)
                continue;

            int fluxo = Math.min(
                    aresta.getCapacidadeResidual(),
                    destino.getDemanda()
            );

            aresta.setFluxo(aresta.getFluxo() + fluxo);
            destino.setDemanda(destino.getDemanda() - fluxo);

            Rastreadores r = rastreadorPorId.get(aresta.getRastreadorId());
            if (r != null) {
                r.reduzirRecurso(tipoRecurso, fluxo);
                sincronizarCapacidadeArestas(g, aresta.getRastreadorId(), r.getDisponibilidade(tipoRecurso));
            }

            resultado.adicionarAlocacao(aresta.getRastreadorId(), aresta.getUpId(), fluxo);
            resultado.registrarDistancia(aresta.getRastreadorId(), aresta.getUpId(), aresta.getCustoLogistico());

            enviouFluxo = true;
        }

        if (!enviouFluxo)
            break;
    }

    return resultado;
}
```

### 4.5 Estrutura de arquivos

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
| `SSPTest` | Alocação correta quando demanda é satisfeita; alocação parcial quando capacidade é insuficiente; alocação para múltiplas ocorrências simultâneas; complementação entre rastreadores; devolução de recursos ao encerrar ocorrência |

Todos os 10 testes passaram sem erros.

### 5.2 Demonstração passo a passo — caso de teste controlado

Para demonstrar como o SSP encontra a solução ótima, considere um caso controlado com **3 rastreadores** e **2 ocorrências simultâneas**, processando um único recurso: **Avião**.

**Definição de solução ótima:** uma solução é ótima quando **respeita as ofertas** (não aloca além do estoque de cada rastreador), **atende as demandas** (satisfaz a quantidade solicitada por cada ocorrência) e tem **custo mínimo** (minimiza a distância logística total percorrida).

**Configuração do caso:**

| Rastreador | Estoque (Avião) |
|---|---|
| R1 — Espingarda | 3 |
| R2 — IPUÃ | 3 |
| R3 — Kleber | 1 |

| Ocorrência | UP | Demanda (Avião) |
|---|---|---|
| OC1 | C2DO | 2 |
| OC2 | C1EL | 3 |

**Matriz de distâncias (Haversine):**

| | OC1 — C2DO | OC2 — C1EL |
|---|---|---|
| R1 — Espingarda | **48 km** | 310 km |
| R2 — IPUÃ | 290 km | **42 km** |
| R3 — Kleber | 580 km | 820 km |

**Grafo construído:**

```
R1 — Espingarda (cap=3) --  48 km --> OC1 — C2DO (dem=2)
R1 — Espingarda (cap=3) -- 310 km --> OC2 — C1EL (dem=3)
R2 — IPUA       (cap=3) -- 290 km --> OC1 — C2DO (dem=2)
R2 — IPUA       (cap=3) --  42 km --> OC2 — C1EL (dem=3)
R3 — Kleber     (cap=1) -- 580 km --> OC1 — C2DO (dem=2)
R3 — Kleber     (cap=1) -- 820 km --> OC2 — C1EL (dem=3)
```

**Execução passo a passo do SSP:**

*Iteração 1 — processando OC1 (C2DO, demanda = 2):*
- Dijkstra percorre todas as arestas chegando em OC1 e compara custos:
  - R1 -> OC1: 48 km (menor)
  - R2 -> OC1: 290 km
  - R3 -> OC1: 580 km
- Aresta selecionada: R1 -> OC1 (48 km)
- Fluxo enviado: min(cap_residual=3, demanda=2) = 2
- Estado após alocação:
  - fluxo(R1->OC1) = 2, cap_residual(R1->OC1) = 1
  - demanda(OC1) = 0 — satisfeita
  - estoque(R1) = 3 - 2 = 1
  - Sincroniza arestas de R1: cap(R1->OC2) passa a refletir estoque restante = 1

*Iteração 1 — processando OC2 (C1EL, demanda = 3):*
- Dijkstra percorre todas as arestas chegando em OC2 e compara custos:
  - R1 -> OC2: 310 km (cap_residual = 1)
  - R2 -> OC2: 42 km (menor)
  - R3 -> OC2: 820 km
- Aresta selecionada: R2 -> OC2 (42 km)
- Fluxo enviado: min(cap_residual=3, demanda=3) = 3
- Estado após alocação:
  - fluxo(R2->OC2) = 3, cap_residual(R2->OC2) = 0
  - demanda(OC2) = 0 — satisfeita
  - estoque(R2) = 3 - 3 = 0

*Verificação de término:*
- OC1: demanda = 0 — satisfeita
- OC2: demanda = 0 — satisfeita
- Nenhuma demanda restante — algoritmo encerra. R3 não foi necessário.

**Resultado final:**

| Alocação | Quantidade | Distância |
|---|---|---|
| R1 (Espingarda) -> OC1 (C2DO) | 2 Aviões | 48 km |
| R2 (IPUÃ) -> OC2 (C1EL) | 3 Aviões | 42 km |

**Custo logístico total: (2 x 48 km) + (3 x 42 km) = 96 km + 126 km = 222 km**

**Por que essa solução é ótima:**

A solução **respeita as ofertas** (R1 alocou 2 de 3, R2 alocou 3 de 3, R3 não foi utilizado), **atende todas as demandas** (OC1 recebeu 2, OC2 recebeu 3) e tem **custo mínimo** — qualquer troca de alocação aumentaria o custo total:

| Alternativa | Custo total |
|---|---|
| Ótima: R1->OC1, R2->OC2 | 222 km |
| Invertida: R2->OC1, R1->OC2 | (2x290 km) + (3x310 km) = 1.510 km |
| Concentrada em R1: R1->OC1 e R1->OC2 | R1 só tem 1 restante após OC1 — não atende OC2 completamente |
| R3 envolvido: R3->OC1, R1->OC2 | (2x580 km) + (3x310 km) = 2.090 km |

O SSP encontrou a solução ótima em **uma única iteração** — escolhendo a aresta de menor custo para cada ocorrência sem necessidade de desfazer nenhuma alocação. Isso é garantido pelo **Teorema da Integralidade de Fluxo** (Ahuja, Magnanti e Orlin, 1993): em grafos bipartidos com capacidades e demandas inteiras, o SSP converge para a solução de custo mínimo que respeita ofertas e atende demandas.

### 5.3 Resultados com dados reais — 10 ocorrências simultâneas

Execução realizada com os dados fornecidos pelo parceiro Suzano (`Fazendas_MS_com_ID.xlsx`) e rastreadores gerados pelo grupo como caso de teste (`rastreadores.xlsx`), simulando **10 ocorrências simultâneas** em UPs fixas. As ocorrências são fixadas por código de UP para garantir reprodutibilidade — qualquer execução com os mesmos arquivos de entrada produz o mesmo resultado.

As UPs utilizadas na validação são: C1CH, T1CE, T2AC, T3BB, T3BH, T6A1, T6CN, T6CV, T8BC e T8BI.

A demanda foi configurada acima do estoque individual máximo de cada rastreador para forçar complementação:

- **Avião:** demanda 5 por UP — estoque total disponível é 19 unidades para 10 ocorrências (total necessário: 50). O algoritmo aloca o máximo possível respeitando o estoque de cada rastreador até esgotá-lo.
- **Veículo 4x4:** demanda 10 por UP — estoque total disponível é 44 unidades (total necessário: 100). O algoritmo esgota todo o estoque distribuindo entre as UPs por ordem de proximidade.
- **Veículo 4x2:** demanda 8 por UP — estoque total disponível é 46 unidades (total necessário: 80). O algoritmo esgota todo o estoque distribuindo entre as UPs por ordem de proximidade.

```
--- Iniciando Alocação: Avião (demanda por UP: 5) ---

RELATÓRIO DE LOGÍSTICA - RECURSO: AVIÃO
Rastreador Espingarda    ->  CODIGO UP: UP: C1CH  | Qtd: 3 | Dist: 184,35 km
Rastreador IPUA          ->  CODIGO UP: UP: T1CE  | Qtd: 3 | Dist: 292,78 km
Rastreador BOI PRETO     ->  CODIGO UP: UP: T2AC  | Qtd: 1 | Dist: 220,88 km
Rastreador BOM PASTOR    ->  CODIGO UP: UP: T3BB  | Qtd: 3 | Dist: 279,14 km
Rastreador AURORA        ->  CODIGO UP: UP: T3BH  | Qtd: 3 | Dist: 348,47 km
Rastreador RAINHA DA PAZ ->  CODIGO UP: UP: T6A1  | Qtd: 3 | Dist: 400,95 km
Rastreador Kleber        ->  CODIGO UP: UP: T6CN  | Qtd: 1 | Dist: 496,55 km
Rastreador CAMPO LIMPO   ->  CODIGO UP: UP: T6CV  | Qtd: 2 | Dist: 685,52 km

Tempo de execução (Avião): 44 ms

--- Iniciando Alocação: Veículo 4x4 (demanda por UP: 10) ---

RELATÓRIO DE LOGÍSTICA - RECURSO: VEÍCULO 4X4
Rastreador Espingarda    ->  CODIGO UP: UP: C1CH  | Qtd: 7 | Dist: 184,35 km
Rastreador CAMPO LIMPO   ->  CODIGO UP: UP: C1CH  | Qtd: 3 | Dist: 862,02 km
Rastreador IPUA          ->  CODIGO UP: UP: T1CE  | Qtd: 8 | Dist: 292,78 km
Rastreador BOI PRETO     ->  CODIGO UP: UP: T2AC  | Qtd: 1 | Dist: 220,88 km
Rastreador SAO CARLOS    ->  CODIGO UP: UP: T3BB  | Qtd: 7 | Dist: 256,22 km
Rastreador BOM PASTOR    ->  CODIGO UP: UP: T3BH  | Qtd: 4 | Dist: 291,76 km
Rastreador RAINHA DA PAZ ->  CODIGO UP: UP: T6A1  | Qtd: 4 | Dist: 400,95 km
Rastreador AURORA        ->  CODIGO UP: UP: T6CN  | Qtd: 1 | Dist: 389,03 km
Rastreador LCD           ->  CODIGO UP: UP: T6CV  | Qtd: 1 | Dist: 408,87 km
Rastreador LAGOA COMPRIDA ->  CODIGO UP: UP: T8BC | Qtd: 2 | Dist: 510,89 km
Rastreador LAGEADO       ->  CODIGO UP: UP: T8BI  | Qtd: 6 | Dist: 514,88 km

Tempo de execução (Veículo 4x4): 7 ms

--- Iniciando Alocação: Veículo 4x2 (demanda por UP: 8) ---

RELATÓRIO DE LOGÍSTICA - RECURSO: VEÍCULO 4X2
Rastreador Espingarda    ->  CODIGO UP: UP: C1CH  | Qtd: 6 | Dist: 184,35 km
Rastreador LAGEADO       ->  CODIGO UP: UP: C1CH  | Qtd: 2 | Dist: 628,64 km
Rastreador IPUA          ->  CODIGO UP: UP: T1CE  | Qtd: 3 | Dist: 292,78 km
Rastreador CAMPO LIMPO   ->  CODIGO UP: UP: T1CE  | Qtd: 5 | Dist: 688,55 km
Rastreador BOI PRETO     ->  CODIGO UP: UP: T2AC  | Qtd: 1 | Dist: 220,88 km
Rastreador SAO CARLOS    ->  CODIGO UP: UP: T3BB  | Qtd: 6 | Dist: 256,22 km
Rastreador BOM PASTOR    ->  CODIGO UP: UP: T3BH  | Qtd: 5 | Dist: 291,76 km
Rastreador RAINHA DA PAZ ->  CODIGO UP: UP: T6A1  | Qtd: 7 | Dist: 400,95 km
Rastreador AURORA        ->  CODIGO UP: UP: T6CN  | Qtd: 3 | Dist: 389,03 km
Rastreador LCD           ->  CODIGO UP: UP: T6CV  | Qtd: 3 | Dist: 408,87 km
Rastreador Kleber        ->  CODIGO UP: UP: T8BC  | Qtd: 1 | Dist: 495,94 km
Rastreador LAGOA COMPRIDA ->  CODIGO UP: UP: T8BI | Qtd: 4 | Dist: 504,44 km

Tempo de execução (Veículo 4x2): 6 ms

Tempo total de execução: 142 ms
```

**Complementação entre rastreadores observada:**

Quando o estoque de um rastreador é insuficiente para atender sozinho a demanda de uma UP, o algoritmo complementa automaticamente com o próximo mais próximo disponível:

| UP | Recurso | Rastreador 1 | Qtd | Rastreador 2 | Qtd | Total atendido |
|---|---|---|---|---|---|---|
| C1CH | Veículo 4x4 | Espingarda (184 km) | 7 | CAMPO LIMPO (862 km) | 3 | 10 |
| C1CH | Veículo 4x2 | Espingarda (184 km) | 6 | LAGEADO (628 km) | 2 | 8 |
| T1CE | Veículo 4x2 | IPUÃ (292 km) | 3 | CAMPO LIMPO (688 km) | 5 | 8 |

C1CH é a única UP que teve sua demanda totalmente atendida em Veículo 4x4 — o rastreador mais próximo (Espingarda, 184 km) alocou o máximo do seu estoque e o segundo mais próximo disponível complementou o restante. Para as demais UPs, o estoque total dos rastreadores disponíveis foi insuficiente para cobrir a demanda de 10 unidades por UP — o algoritmo distribui o que há priorizando sempre o rastreador de menor distância.

### 5.4 Complexidade do algoritmo

A complexidade do SSP implementado é analisada em três camadas: construção do grafo, busca do menor caminho e execução completa do algoritmo.

**Construção do grafo — O(R x U)**

Para cada tipo de recurso, o `ConstrutorGrafo` percorre todos os pares rastreador–ocorrência para criar as arestas. Com R rastreadores e U ocorrências ativas, o número de arestas criadas é no máximo R x U. O cálculo de Haversine é O(1) por par. A construção total é portanto O(R x U).

**Dijkstra simplificado — O(R x U) por chamada**

Na formulação geral, Dijkstra tem complexidade O((V + E) log V) com heap. Nesta implementação, como o grafo é bipartido com exatamente uma aresta entre cada rastreador e cada ocorrência, o caminho mínimo até um nó de destino é encontrado percorrendo todas as arestas que chegam naquele nó — no máximo R arestas por ocorrência. Como o algoritmo é chamado uma vez por ocorrência ativa por iteração do SSP, o custo total por iteração é O(R x U).

**SSP completo — O(D x R x U)**

O SSP executa iterações até que toda a demanda seja satisfeita ou não haja mais capacidade disponível. Cada iteração reduz a demanda de pelo menos um nó de destino em pelo menos uma unidade. No pior caso, a demanda total D é satisfeita uma unidade por vez, resultando em D iterações. A complexidade total do SSP é portanto:

```
O(D x R x U)
```

onde:
- **D** = demanda total agregada de todos os nós de destino
- **R** = número de rastreadores ativos com o recurso disponível
- **U** = número de ocorrências ativas com demanda do recurso

**Sincronização de capacidade — O(U) por alocação**

Após cada alocação, o método `sincronizarCapacidadeArestas` percorre todas as arestas do rastreador alocado para atualizar o teto de capacidade. Como cada rastreador tem no máximo U arestas, esse passo é O(U) por alocação — absorvido na complexidade O(D x R x U) do SSP.

**Análise com os dados reais do parceiro**

| Parâmetro | Valor |
|---|---|
| Rastreadores ativos (R) | 12 |
| Ocorrências simultâneas (U) | 10 |
| Demanda por UP — Avião | 5 unidades |
| Demanda por UP — Veículo 4x4 | 10 unidades |
| Demanda por UP — Veículo 4x2 | 8 unidades |
| Estoque total — Avião | 19 unidades |
| Estoque total — Veículo 4x4 | 44 unidades |
| Estoque total — Veículo 4x2 | 46 unidades |
| Arestas por grafo (R x U) | 120 |
| Tipos de recurso processados | 3 |

Com esses valores, o SSP executa no máximo D x 12 x 10 operações por tipo de recurso — ordem de grandeza compatível com os tempos medidos: 44 ms (Avião), 7 ms (Veículo 4x4) e 6 ms (Veículo 4x2), totalizando **142 ms** para os três tipos simultaneamente.

A diferença de tempo entre os tipos reflete o número de iterações necessárias — quanto maior o estoque total disponível, mais iterações o SSP realiza para distribuí-lo entre as ocorrências. O crescimento da complexidade é polinomial em todos os parâmetros, garantindo viabilidade para uso em tempo real mesmo com aumento no número de rastreadores, ocorrências ou demanda.

### 5.5 Comparação com Network Simplex

A comparação com o algoritmo 2 (Network Simplex) será realizada após sua implementação em `/apps/grafo_alg2`.


## 6. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.
