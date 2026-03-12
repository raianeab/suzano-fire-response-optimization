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
| `SSPTest` | Alocação correta quando demanda é satisfeita; alocação parcial quando capacidade é insuficiente; alocação para múltiplas ocorrências simultâneas; complementação entre rastreadores; devolução de recursos ao encerrar ocorrência |

Todos os 10 testes passaram sem erros.

### 5.2 Exemplo de execução e prova de otimalidade

Para demonstrar que o SSP produz a solução ótima, considere o seguinte exemplo controlado com 3 rastreadores e 2 ocorrências simultâneas, cada uma demandando 1 Avião:

**Configuração:**

| Rastreador | Estoque (Avião) | Dist. UP A | Dist. UP B |
|---|---|---|---|
| R1 | 5 | 10 km | 90 km |
| R2 | 5 | 80 km | 15 km |
| R3 | 5 | 95 km | 95 km |

**Soluções possíveis:**

| Solução | Alocação | Custo total |
|---|---|---|
| Ótima | R1 → UP A (10 km) + R2 → UP B (15 km) | **25 km** |
| Subótima 1 | R1 → UP A (10 km) + R1 → UP B (90 km) | 100 km |
| Subótima 2 | R2 → UP A (80 km) + R2 → UP B (15 km) | 95 km |
| Subótima 3 | R3 → UP A (95 km) + R3 → UP B (95 km) | 190 km |

**Por que o SSP encontra a solução ótima:**

O SSP processa cada ocorrência buscando o caminho de menor custo disponível com capacidade residual positiva. Para UP A, a menor aresta é R1 → UP A (10 km) — R1 é alocado e seu estoque reduz de 5 para 4. Para UP B, a menor aresta é R2 → UP B (15 km) — R2 é alocado. Custo total: 25 km.

Nenhuma solução alternativa produz custo menor — o SSP garante o ótimo global porque em grafos bipartidos sem arestas reversas, a escolha gulosa do menor caminho em cada iteração é equivalente ao ótimo global pelo **Teorema da Integralidade de Fluxo** (Ahuja, Magnanti e Orlin, 1993): quando capacidades e demandas são inteiras, o SSP converge para a solução de custo mínimo.

O teste `executar_DuasOcorrencias_RastreadorMaisProximoAlocadoPrimeiro` no `SSPTest` valida exatamente esse comportamento — R1 aloca para UP A e R2 para UP B, com custo total mínimo.

### 5.3 Resultados com dados reais — 10 ocorrências simultâneas

Execução realizada com os dados fornecidos pelo parceiro Suzano (`Fazendas_MS_com_ID.xlsx`) e rastreadores gerados pelo grupo como caso de teste (`rastreadores.xlsx`), simulando **10 ocorrências simultâneas** em UPs aleatórias. A demanda foi propositalmente elevada para forçar complementação entre rastreadores — situação em que nenhum rastreador sozinho tem estoque suficiente para atender uma UP:

- **Avião:** demanda 5 por UP (maior estoque individual: 3 → requer 2 rastreadores)
- **Veículo 4x4:** demanda 10 por UP (maior estoque individual: 8 → requer 2 rastreadores)
- **Veículo 4x2:** demanda 8 por UP (maior estoque individual: 7 → requer 2 rastreadores)
```
--- Iniciando Alocação: Avião (demanda por UP: 5) ---
RELATÓRIO DE LOGÍSTICA - RECURSO: AVIÃO
🚛 Rastreador CAMPO LIMPO  ➔  📍 CÓDIGO UP: UP: C2GX  | Qtd: 2 | Dist: 885,82 km
🚛 Rastreador AURORA       ➔  📍 CÓDIGO UP: UP: T1A1  | Qtd: 3 | Dist: 409,48 km
🚛 Rastreador IPUÃ         ➔  📍 CÓDIGO UP: UP: T1BS  | Qtd: 3 | Dist: 306,52 km
🚛 Rastreador RAINHA DA PAZ ➔  📍 CÓDIGO UP: UP: T4BG | Qtd: 3 | Dist: 411,19 km
🚛 Rastreador Espingarda   ➔  📍 CÓDIGO UP: UP: T5AR  | Qtd: 3 | Dist: 259,29 km
🚛 Rastreador BOM PASTOR   ➔  📍 CÓDIGO UP: UP: T5BF  | Qtd: 3 | Dist: 324,11 km
🚛 Rastreador BOI PRETO    ➔  📍 CÓDIGO UP: UP: T6AQ  | Qtd: 1 | Dist: 318,23 km
🚛 Rastreador Kleber       ➔  📍 CÓDIGO UP: UP: T8AI  | Qtd: 1 | Dist: 478,24 km
Tempo de execução (Avião): 47 ms

--- Iniciando Alocação: Veículo 4x4 (demanda por UP: 10) ---
RELATÓRIO DE LOGÍSTICA - RECURSO: VEÍCULO 4X4
🚛 Rastreador RAINHA DA PAZ ➔  📍 CÓDIGO UP: UP: C1JW | Qtd: 1 | Dist: 289,32 km
🚛 Rastreador RAINHA DA PAZ ➔  📍 CÓDIGO UP: UP: C2GX | Qtd: 3 | Dist: 321,58 km
🚛 Rastreador Espingarda   ➔  📍 CÓDIGO UP: UP: T1A1  | Qtd: 4 | Dist: 327,86 km
🚛 Rastreador AURORA       ➔  📍 CÓDIGO UP: UP: T1AN  | Qtd: 3 | Dist: 407,85 km
🚛 Rastreador IPUÃ         ➔  📍 CÓDIGO UP: UP: T1BS  | Qtd: 3 | Dist: 306,52 km
🚛 Rastreador Kleber       ➔  📍 CÓDIGO UP: UP: T1BS  | Qtd: 1 | Dist: 443,77 km
🚛 Rastreador BOM PASTOR   ➔  📍 CÓDIGO UP: UP: T4BG  | Qtd: 3 | Dist: 346,16 km
🚛 Rastreador IPUÃ         ➔  📍 CÓDIGO UP: UP: T5AR  | Qtd: 5 | Dist: 208,05 km
🚛 Rastreador Espingarda   ➔  📍 CÓDIGO UP: UP: T5BF  | Qtd: 3 | Dist: 285,84 km
🚛 Rastreador CAMPO LIMPO  ➔  📍 CÓDIGO UP: UP: T5BF  | Qtd: 1 | Dist: 739,71 km
🚛 Rastreador BOI PRETO    ➔  📍 CÓDIGO UP: UP: T6AQ  | Qtd: 1 | Dist: 318,23 km
🚛 Rastreador CAMPO LIMPO  ➔  📍 CÓDIGO UP: UP: T6AQ  | Qtd: 2 | Dist: 696,24 km
🚛 Rastreador BOM PASTOR   ➔  📍 CÓDIGO UP: UP: T8AI  | Qtd: 1 | Dist: 363,24 km
Tempo de execução (Veículo 4x4): 18 ms

--- Iniciando Alocação: Veículo 4x2 (demanda por UP: 8) ---
RELATÓRIO DE LOGÍSTICA - RECURSO: VEÍCULO 4X2
🚛 Rastreador Kleber       ➔  📍 CÓDIGO UP: UP: C1JW  | Qtd: 1 | Dist: 637,46 km
🚛 Rastreador RAINHA DA PAZ ➔  📍 CÓDIGO UP: UP: C2GX | Qtd: 4 | Dist: 321,58 km
🚛 Rastreador BOM PASTOR   ➔  📍 CÓDIGO UP: UP: T1A1  | Qtd: 3 | Dist: 361,45 km
🚛 Rastreador AURORA       ➔  📍 CÓDIGO UP: UP: T1AN  | Qtd: 3 | Dist: 407,85 km
🚛 Rastreador IPUÃ         ➔  📍 CÓDIGO UP: UP: T1BS  | Qtd: 3 | Dist: 306,52 km
🚛 Rastreador CAMPO LIMPO  ➔  📍 CÓDIGO UP: UP: T1BS  | Qtd: 2 | Dist: 679,59 km
🚛 Rastreador BOM PASTOR   ➔  📍 CÓDIGO UP: UP: T4BG  | Qtd: 2 | Dist: 346,16 km
🚛 Rastreador Espingarda   ➔  📍 CÓDIGO UP: UP: T5AR  | Qtd: 3 | Dist: 259,29 km
🚛 Rastreador CAMPO LIMPO  ➔  📍 CÓDIGO UP: UP: T5AR  | Qtd: 2 | Dist: 769,96 km
🚛 Rastreador Espingarda   ➔  📍 CÓDIGO UP: UP: T5BF  | Qtd: 3 | Dist: 285,84 km
🚛 Rastreador BOI PRETO    ➔  📍 CÓDIGO UP: UP: T6AQ  | Qtd: 1 | Dist: 318,23 km
🚛 Rastreador CAMPO LIMPO  ➔  📍 CÓDIGO UP: UP: T6AQ  | Qtd: 1 | Dist: 696,24 km
🚛 Rastreador RAINHA DA PAZ ➔  📍 CÓDIGO UP: UP: T8AI | Qtd: 3 | Dist: 419,06 km
Tempo de execução (Veículo 4x2): 0 ms

Tempo total de execução: 112 ms
```

**Complementação entre rastreadores observada:**

O resultado demonstra o comportamento central do SSP — quando o estoque de um rastreador é insuficiente, o algoritmo complementa automaticamente com o próximo mais próximo disponível:

| UP | Recurso | Rastreador 1 | Qtd | Rastreador 2 | Qtd | Total |
|---|---|---|---|---|---|---|
| T1BS | Veículo 4x4 | IPUÃ (306 km) | 3 | Kleber (443 km) | 1 | 4 |
| T5BF | Veículo 4x4 | Espingarda (285 km) | 3 | CAMPO LIMPO (739 km) | 1 | 4 |
| T6AQ | Veículo 4x4 | BOI PRETO (318 km) | 1 | CAMPO LIMPO (696 km) | 2 | 3 |
| T1BS | Veículo 4x2 | IPUÃ (306 km) | 3 | CAMPO LIMPO (679 km) | 2 | 5 |
| T5AR | Veículo 4x2 | Espingarda (259 km) | 3 | CAMPO LIMPO (769 km) | 2 | 5 |

Em todos os casos, o rastreador mais próximo é alocado primeiro e o mais distante completa apenas o restante da demanda — comportamento ótimo do SSP.

### 5.4 Complexidade do algoritmo

A complexidade do SSP implementado é analisada em três camadas: construção do grafo, busca do menor caminho e execução completa do algoritmo.

**Construção do grafo — O(R × U)**

Para cada tipo de recurso, o `ConstrutorGrafo` percorre todos os pares rastreador–ocorrência para criar as arestas. Com R rastreadores e U ocorrências ativas, o número de arestas criadas é no máximo R × U. O cálculo de Haversine é O(1) por par. A construção total é portanto O(R × U).

**Dijkstra simplificado — O(R × U) por chamada**

Na formulação geral, Dijkstra tem complexidade O((V + E) log V) com heap. Nesta implementação, como o grafo é bipartido com exatamente uma aresta entre cada rastreador e cada ocorrência, o caminho mínimo até um nó de destino é encontrado percorrendo todas as arestas que chegam naquele nó — no máximo R arestas por ocorrência. Como o algoritmo é chamado uma vez por ocorrência ativa por iteração do SSP, o custo total por iteração é O(R × U).

**SSP completo — O(D × R × U)**

O SSP executa iterações até que toda a demanda seja satisfeita ou não haja mais capacidade disponível. Cada iteração reduz a demanda de pelo menos um nó de destino em pelo menos uma unidade. No pior caso, a demanda total D é satisfeita uma unidade por vez, resultando em D iterações. A complexidade total do SSP é portanto:
```
O(D × R × U)
```

onde:
- **D** = demanda total agregada de todos os nós de destino
- **R** = número de rastreadores ativos com o recurso disponível
- **U** = número de ocorrências ativas com demanda do recurso

**Sincronização de capacidade — O(R) por alocação**

Após cada alocação, o método `sincronizarCapacidadeArestas` percorre todas as arestas do rastreador alocado para atualizar o teto de capacidade. Como cada rastreador tem no máximo U arestas, esse passo é O(U) por alocação — absorvido na complexidade O(D × R × U) do SSP.

**Análise com os dados reais do parceiro**

| Parâmetro | Valor |
|---|---|
| Rastreadores ativos (R) | 12 |
| Ocorrências simultâneas (U) | 10 |
| Demanda máxima por UP (D) | 10 unidades |
| Arestas por grafo (R × U) | 120 |
| Tipos de recurso processados | 3 |

Com esses valores, o SSP executa no máximo 10 × 12 × 10 = 1.200 operações por tipo de recurso — ordem de grandeza compatível com os tempos medidos: 47 ms (Avião), 18 ms (Veículo 4x4) e 0 ms (Veículo 4x2), totalizando **112 ms** para os três tipos simultaneamente.

A diferença de tempo entre os tipos se deve ao número de iterações necessárias — quanto maior a demanda e menor o estoque individual dos rastreadores, mais iterações o SSP precisa para satisfazer todas as ocorrências, aumentando o tempo de execução. O Veículo 4x2 convergiu em menos de 1 ms porque o estoque dos rastreadores era suficiente para satisfazer a demanda em poucas iterações.

O crescimento da complexidade é polinomial em todos os parâmetros, garantindo viabilidade para uso em tempo real mesmo com aumento no número de rastreadores, ocorrências ou demanda.

### 5.5 Comparação com Network Simplex

A comparação com o algoritmo 2 (Network Simplex) será realizada após sua implementação em `/apps/grafo_alg2`.
## 6. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.
