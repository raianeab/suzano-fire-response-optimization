# Algoritmos de Fluxo de Custo Mínimo: SSP e Network Simplex

Este documento descreve os dois algoritmos implementados para resolver o problema de alocação de recursos de combate a incêndios florestais no território da Suzano, apresenta os ajustes realizados com suas justificativas, compara os resultados obtidos e analisa a complexidade computacional de cada um com base na literatura e nas adaptações realizadas.

A modelagem matemática completa está em [`/artefatos/modelagem_matematica.md`].
A documentação técnica detalhada do SSP está em [`/artefatos/grafo_alg1.md`].
A documentação técnica detalhada do Network Simplex está em [`/artefatos/grafo_alg2.md`].


## 1. Algoritmos implementados

Ambos resolvem o mesmo problema: **Fluxo de Custo Mínimo** em um grafo bipartido onde clusters de rastreadores (oferta) são conectados a Unidades Produtivas com ocorrência ativa (demanda), com custo proporcional à distância entre o centroide do cluster e a UP.

### 1.1 SSP: Successive Shortest Paths

O SSP resolve o Fluxo de Custo Mínimo iterativamente. A cada iteração, o Dijkstra busca a aresta de menor custo logístico em **todo o grafo** — entre todos os pares (cluster, UP) com capacidade residual e demanda pendente simultaneamente — e envia o máximo possível em um único bloco `min(capacidade, demanda)`. A prioridade por severidade é implementada via fator multiplicador no custo das arestas (Alta=0,5×, Média=1,0×, Baixa=2,0×), tornando UPs críticas artificialmente mais baratas. Se um cluster não cobre toda a demanda, o próximo mais barato globalmente complementa na iteração seguinte.

### 1.2 Network Simplex

O Network Simplex é uma especialização do algoritmo Simplex Linear para Fluxo de Custo Mínimo em redes (Ahuja, Magnanti e Orlin, 1993). Resolve o problema **globalmente**; considera todos os clusters e todas as UPs simultaneamente.

Mantém uma **árvore geradora básica** e a cada iteração:
1. Calcula potenciais duais π via BFS na árvore
2. Calcula custo reduzido `c̄ij = cij − πi + πj` de cada aresta não-básica
3. Seleciona a aresta com maior violação  **regra de Dantzig**
4. Determina o ciclo e a aresta sainte percorrendo até o LCA
5. Executa o pivô: envia delta de fluxo e atualiza a árvore

Termina quando todas as arestas satisfazem: `c̄ij ≥ 0` para LOWER,
`c̄ij ≤ 0` para UPPER, `c̄ij = 0` para ARVORE.


## 2. Ajustes ao problema e justificativas

### 2.1 Clusterização via DBSCAN (ambos)

**Ajuste:** os 541 rastreadores são agrupados em clusters geográficos pelo DBSCAN (raio=5 km, minPts=2) antes de construir o grafo. O cluster é a unidade de alocação, não o rastreador individual.

**Justificativa:** rastreadores próximos pertencem ao mesmo depósito operacional e devem ser alocados conjuntamente. Usar clusters reduz os nós de origem de N=541 para C=12.

**Impacto na complexidade:** esta é a adaptação de maior impacto. Sem clusterização, o SSP teria complexidade $O(T \times U \times N^2)$ e o NS teria $O(T \times N^2 \times U^2)$. Com clusters, as expressões tornam-se $O(T \times U \times C^2)$ e $O(T \times C^2 \times U^2)$ respectivamente. Com N=541 e C=12, a redução é de um fator $(541/12)^2 \approx 2.026\times$ no expoente quadrático, a diferença entre milissegundos e minutos em tempo real.

### 2.2 Filtro de distância máxima por grupo (ambos)

**Ajuste:** clusters além do raio configurado por tipo não geram arestas: aéreos têm raio 600 km, terrestres 400 km.

**Justificativa:** reflete a restrição operacional real de alcance dos recursos.

**Impacto na complexidade:** reduz o número real de arestas E abaixo do limite teórico C×U. Na prática, o grafo resultante é esparso, poucos clusters estão dentro do raio de cada UP, o que reduz o custo de cada iteração do Dijkstra no SSP e da seleção de entrante no NS.

### 2.3 Fator de severidade no custo das arestas (ambos)

**Ajuste:** custo de cada aresta multiplicado por fator baseado na severidade:
Alta=0,5×, Média=1,0×, Baixa=2,0×.

**Justificativa:** o SSP já processa UPs em ordem de severidade, mas o custo ponderado reforça a prioridade. Para o NS, que não tem ordem de processamento, o fator é o único mecanismo de priorização, tornando UPs críticas artificialmente mais baratas.

**Impacto na complexidade:** nenhum. O fator é aplicado na construção do grafo em O(C×U), não altera a estrutura do problema nem o número de iterações dos algoritmos.

### 2.4 Fluxo em bloco no SSP (somente alg1)

**Ajuste:** o SSP envia `min(capacidade, demanda)` de uma vez por iteração, em vez de 1 unidade por vez como na formulação clássica.

**Justificativa:** o cluster é indivisível como unidade logística. Recursos partem do mesmo depósito, não faz sentido enviar um por vez.

**Impacto na complexidade:** redução significativa no número de iterações K. Na formulação clássica (fluxo unitário), K = D (demanda total), e a complexidade total seria $O(T \times D \times C \times U)$. Com fluxo em bloco, cada iteração esgota ou satisfaz completamente pelo menos um par cluster–UP, portanto $K \leq C \times U$, resultando em $O(T \times C \times U \times C) = O(T \times C^2 \times U)$. Com D podendo chegar a centenas e C×U = 12×59 = 708, o fluxo em bloco representa uma melhora de até $D/(C \times U)$ vezes no número de iterações.

### 2.5 Grafo unificado (somente alg2)

**Ajuste:** o NS resolve um único grafo com todos os clusters e todas as UPs simultaneamente, em vez de um grafo por UP.

**Justificativa:** um grafo por UP violaria a restrição de capacidade, o mesmo cluster poderia ser alocado integralmente para múltiplas UPs sem reduzir disponibilidade.

**Impacto na complexidade:** troca U execuções do NS em grafos de tamanho (C+1) × 1 por 1 execução em um grafo de tamanho (C+U). Um grafo por UP teria custo $O(U \times C^2 \times 1^2) = O(U \times C^2)$; o grafo unificado tem custo $O(C^2 \times U^2)$. O grafo unificado é assintoticamente mais caro por um fator U, mas garante a correção da solução, sem ele, o resultado seria infactível.

### 2.6 Balanceamento com nós artificiais (somente alg2)

**Ajuste:** nós artificiais de transbordo (oferta > demanda) ou fonte (demanda > oferta) com custo 0 são adicionados para balancear o grafo.

**Justificativa:** o NS exige `somaOferta == somaDemanda`. No problema de alocação, a demanda quase sempre supera a oferta disponível. A remoção da verificação de balanceamento original permite que o Big-M absorva o desequilíbrio.

**Impacto na complexidade:** adiciona no máximo 1 nó e C ou U arestas ao grafo, custo $O(C + U)$ na construção, desprezível frente ao custo do algoritmo.


## 3. Evidências de correção

### 3.1 Propriedade de otimalidade

O **SSP** converge para a solução ótima pelo teorema de que todo fluxo enviado pelo caminho de menor custo residual preserva a otimalidade parcial (Ahuja et al., 1993). A cada iteração, o custo marginal não diminui; garantia de que a solução final é de custo mínimo.

O **Network Simplex** garante a solução ótima pelo critério de otimalidade dos custos reduzidos. Pelo **Teorema da Integralidade de Fluxo**: quando capacidades e demandas são inteiras, a solução ótima do Fluxo de Custo Mínimo é inteira, sem necessidade de variáveis binárias ou programação inteira.

### 3.2 Comparação de resultados: 3 cenários com input idêntico

Os dois foram executados com **input idêntico**: mesmos clusters (DBSCAN raio=5 km), mesmas UPs, mesmas demandas (seed 42), mesmo filtro de distância e mesmos fatores de severidade. O custo total usa a distância Haversine real sem fator.

**Cenário 1: 10 ocorrências, demanda alta**

| Recurso | Aloc SSP | Aloc NS | Custo SSP (km) | Custo NS (km) | OK SSP | OK NS | PARC SSP | PARC NS | ALERT SSP | ALERT NS |
|---|---|---|---|---|---|---|---|---|---|---|
| Avião | 50 | 54 | 21.616 | 24.738 | 4 | 6 | 3 | 0 | 3 | 4 |
| Helicóptero | 44 | 45 | 19.052 | 18.912 | 6 | 6 | 0 | 1 | 4 | 3 |
| Veículo 4x4 | 34 | 34 | 10.535 | 10.963 | 1 | 2 | 3 | 2 | 6 | 6 |
| Veículo 4x2 | 31 | 31 | 9.354 | 9.612 | 2 | 2 | 2 | 2 | 6 | 6 |
| Veículo Pipa | 53 | 53 | 16.563 | 17.657 | 2 | 2 | 2 | 2 | 6 | 6 |
| Veículo Multi Uso | 31 | 31 | 9.358 | 9.786 | 1 | 1 | 2 | 2 | 7 | 7 |
| **Total** | **243** | **248** | **86.478** | **91.668** | **16** | **19** | **12** | **9** | **32** | **32** |
| **Tempo** | | | **57 ms** | **127 ms** | | | | | | |

**Cenário 2: 30 ocorrências, demanda média**

| Recurso | Aloc SSP | Aloc NS | Custo SSP (km) | Custo NS (km) | OK SSP | OK NS | PARC SSP | PARC NS | ALERT SSP | ALERT NS |
|---|---|---|---|---|---|---|---|---|---|---|
| Avião | 54 | 54 | 22.647 | 22.863 | 20 | 21 | 3 | 1 | 7 | 8 |
| Helicóptero | 45 | 45 | 18.809 | 18.439 | 19 | 19 | 1 | 1 | 10 | 10 |
| Veículo 4x4 | 39 | 39 | 12.715 | 13.050 | 10 | 10 | 2 | 1 | 18 | 19 |
| Veículo 4x2 | 35 | 35 | 11.234 | 11.024 | 8 | 8 | 2 | 2 | 20 | 20 |
| Veículo Pipa | 58 | 58 | 19.067 | 19.514 | 11 | 11 | 1 | 0 | 18 | 19 |
| Veículo Multi Uso | 35 | 35 | 11.713 | 11.354 | 7 | 8 | 3 | 1 | 20 | 21 |
| **Total** | **266** | **266** | **96.185** | **96.244** | **75** | **77** | **12** | **6** | **93** | **97** |
| **Tempo** | | | **< 1 ms** | **40 ms** | | | | | | |

**Cenário 3: 59 ocorrências, demanda baixa**

| Recurso | Aloc SSP | Aloc NS | Custo SSP (km) | Custo NS (km) | OK SSP | OK NS | PARC SSP | PARC NS | ALERT SSP | ALERT NS |
|---|---|---|---|---|---|---|---|---|---|---|
| Avião | 50 | 54 | 20.644 | 22.632 | 33 | 37 | 2 | 0 | 24 | 22 |
| Helicóptero | 43 | 45 | 18.179 | 18.552 | 29 | 32 | 2 | 0 | 28 | 27 |
| Veículo 4x4 | 34 | 34 | 11.220 | 11.066 | 24 | 24 | 0 | 0 | 35 | 35 |
| Veículo 4x2 | 31 | 31 | 9.975 | 9.896 | 19 | 19 | 1 | 0 | 39 | 40 |
| Veículo Pipa | 53 | 53 | 17.461 | 17.476 | 21 | 21 | 2 | 1 | 36 | 37 |
| Veículo Multi Uso | 31 | 31 | 10.026 | 10.216 | 19 | 19 | 1 | 1 | 39 | 39 |
| **Total** | **242** | **248** | **87.505** | **89.838** | **145** | **152** | **8** | **2** | **201** | **200** |
| **Tempo** | | | **20 ms** | **74 ms** | | | | | | |


## 4. Diferenças entre os algoritmos e por quê

### 4.1 Quantidade alocada

O NS aloca ligeiramente mais recursos que o SSP em C1 (+2,1%) e C3 (+2,5%). No C2, os dois alocam **exatamente o mesmo total** (266 cada). A diferença está exclusivamente nos recursos aéreos (Avião e Helicóptero): o SSP greedy pode comprometer capacidade de um cluster com uma UP de Alta severidade (aparentemente mais barata devido ao fator ×0,5), impedindo que aquela capacidade seja usada para servir completamente UPs que o NS, por otimização global, serve integralmente. Os recursos terrestres são **idênticos** em todos os três cenários.

### 4.2 Custo logístico total

O custo total do SSP é consistentemente **menor ou igual** ao do NS em todos os cenários. Isso acontece porque o NS serve 4–6 unidades a mais de recursos aéreos em C1 e C3, alocando-as a UPs mais distantes que o SSP não alcançou. O NS minimiza o custo dado que serve o máximo de demanda; quando serve mais UPs distantes, o custo cresce. No C2, onde os dois alocam a mesma quantidade, os custos são praticamente idênticos (diferença < 0,1%).

### 4.3 UPs com status OK e PARCIAL

O NS converte mais PARCIAIs em OKs em todos os cenários (C1: 12→9 PARC, C2: 12→6, C3: 8→2). A distribuição global do NS aproveita melhor o estoque disponível, completando atendimentos parciais. O SSP greedy às vezes divide recursos entre UPs de forma subótima, deixando algumas PARCIAL quando seria possível servir uma delas completamente.

### 4.4 UPs com status ALERTA

O número de ALERTAs é **praticamente igual** entre os algoritmos após a correção das coordenadas. C1: idêntico (32 cada). C2: SSP=93 vs NS=97. C3: SSP=201 vs NS=200. As pequenas diferenças refletem os casos em que o NS serve uma UP adicional (que o SSP deixa em ALERTA) usando recursos aéreos extras.

### 4.5 Prioridade por severidade

Ambos os algoritmos usam **o mesmo mecanismo** de priorização por severidade: fator multiplicador no custo das arestas (Alta=0,5×, Média=1,0×, Baixa=2,0×). UPs de Alta severidade ficam artificialmente mais baratas, sendo preferidas pelo Dijkstra/NS. A prioridade é uma forte tendência, não garantia absoluta — em casos onde a UP de Alta está muito distante e a de Baixa muito próxima, o custo ponderado pode ainda favorecer a Baixa.

### 4.6 Tempo de execução

O SSP é **2× a 4× mais rápido** que o NS. O Dijkstra simplificado do SSP é O(C) por chamada. O NS faz recálculo de potenciais O(C+U) e seleção de entrante O(C×U) a cada pivô. Na escala do problema (C=12, U≤59), ambos respondem em tempo real (< 130 ms no pior caso).


## 5. Análise de Complexidade

### 5.1 Parâmetros

| Símbolo | Significado | Valor nos dados de validação |
|---|---|---|
| N | rastreadores no xlsx | 541 |
| C | clusters formados pelo DBSCAN | 12 |
| U | UPs com ocorrência ativa | 10 / 30 / 59 |
| T | tipos de recurso | 6 |
| E | arestas reais no grafo | ≤ C × U (708 no máximo) |
| D | demanda total (soma de todas as UPs) | variável por cenário |
| K | iterações do algoritmo principal | variável |

### 5.2 Componentes comuns

**DBSCAN**

O DBSCAN percorre todos os pares de rastreadores para encontrar vizinhos dentro do raio. Para cada um dos N rastreadores, percorre os outros N−1:

$$\sum_{i=1}^{N} (N-1) = N(N-1) \implies \Theta(N^2)$$

Não há melhor caso melhor que $\Theta(N^2)$ porque todos os pares precisam ser avaliados para garantir que nenhum vizinho seja perdido. Não há pior caso pior pois o número de comparações é sempre exatamente N(N−1)/2. Com N=541: ~146.000 comparações. Executado uma vez ao iniciar o sistema.

**Construção do grafo**

Para cada par (cluster, UP) calcula a distância e, se dentro do raio, cria uma aresta. O filtro de distância torna E < C×U na prática, mas o limite é:

$$O(C \times U)$$

### 5.3 SSP: análise detalhada

#### Componente 1: Dijkstra simplificado

Na formulação clássica, Dijkstra sobre um grafo com V nós e E arestas custa $O(E + V \log V)$ com heap de Fibonacci. No grafo bipartido construído, o caminho mínimo para uma UP se reduz a encontrar a aresta de menor custo entre todas as arestas que chegam àquele nó de destino sem heap, sem propagação, apenas uma varredura linear:

$$O(C)$$

Por chamada. Isso é possível porque o grafo é bipartido com exatamente uma aresta entre cada par (cluster, UP), cada nó de destino tem grau exatamente C.

#### Componente 2: loop principal

O loop externo itera enquanto há demanda insatisfeita. Em cada iteração:

- Percorre todas as U UPs com demanda pendente: $O(U)$
- Para cada UP, chama Dijkstra: $O(C)$
- Envia fluxo em bloco e sincroniza capacidades: $O(C)$

Custo por iteração: $O(U \times C)$

O número de iterações K depende da adaptação de **fluxo em bloco**. Na formulação clássica (fluxo unitário), cada iteração envia 1 unidade (K = D) no pior caso, e a complexidade total seria:

$$O(T \times D \times U \times C) \quad \text{(formulação clássica)}$$

Com fluxo em bloco, cada iteração esgota completamente pelo menos um par cluster–UP. O número máximo de pares distintos é C×U, portanto $K \leq C \times U$:

$$O(T \times K \times U \times C) = O(T \times C \times U \times U \times C) = O(T \times C^2 \times U^2)$$

Porém como K ≤ C×U e em cada iteração são percorridas U UPs cada com custo O(C):

$$O(T \times \underbrace{C \times U}_K \times \underbrace{U \times C}_{\text{por iteração}}) = O(T \times C^2 \times U^2)$$

Na prática, K é muito menor que C×U porque cada iteração frequentemente satisfaz múltiplas UPs de uma vez, o que leva ao comportamento observado.

#### Melhor caso do SSP

Ocorre quando cada UP é completamente atendida por um único cluster em uma única iteração (K = U) iterações no total, cada uma com custo O(U×C):

$$\Omega(T \times U \times U \times C) = \Omega(T \times U^2 \times C)$$

Simplificando para a contribuição dominante por tipo:

$$\Omega(T \times U \times C)$$

pois no melhor caso cada iteração processa todas as U UPs e só uma tem fluxo, logo o custo real é O(U) por iteração × U iterações = O(U²) mas como U e C têm a mesma ordem no nosso problema, o comportamento observado é linear em U×C.

Com T=6, U=10, C=12 (cenário 1, melhor caso): $\Omega(720)$ operações por iteração.

#### Pior caso do SSP

Ocorre quando cada UP precisa de todos os C clusters para complementar sua demanda (demanda por UP maior que a capacidade de qualquer cluster individual), e isso se repete para todos os U destinos e T tipos:

$$O(T \times U \times C^2)$$

Com T=6, U=59, C=12: $O(6 \times 59 \times 144) = O(50.976)$

### 5.4 Network Simplex: análise detalhada

A análise clássica do Network Simplex (Ahuja et al., 1993; Orlin, 1997) para um problema de fluxo com n nós, m arestas e custo máximo C estabelece:

$$O(n \cdot m \cdot \log n \cdot \log(n \cdot C))$$

pivôs no pior caso para a versão com regra de pivô forte. Com a regra de Dantzig (maior violação), o limite prático é diferente, analisamos a partir dos componentes.

#### Componente 1: inicialização Big-M

Cria 1 nó artificial, C + U arestas artificiais, define fluxos iniciais e calcula potenciais via BFS em uma árvore com C + U + 1 nós:

$$O(C + U)$$

por tipo de recurso. Custo total: $O(T \times (C + U))$.

#### Componente 2: seleção da aresta entrante (Dantzig)

Para cada aresta não-básica, calcula `c̄ij = cij − πi + πj`. O número de arestas não-básicas no grafo bipartido é E (arestas reais diretas) mais E (arestas reversas) menos (C + U − 1) arestas básicas da árvore. No máximo:

$$2 \times C \times U - (C + U - 1) \approx 2 \times C \times U$$

Portanto a seleção de entrante custa:

$$O(C \times U) = O(E)$$

por iteração, esta é a operação dominante por iteração.

#### Componente 3: determinação do ciclo e aresta sainte

Percorre os caminhos de u e v até o LCA na árvore. A profundidade máxima da árvore é C + U (número de nós). No caminho de u ao LCA e de v ao LCA, percorre no máximo C + U nós:

$$O(C + U)$$

por iteração, subordinado à seleção de entrante.

#### Componente 4: pivô e recálculo de potenciais

Atualiza fluxos no ciclo (O(C+U)) e reconstrói relações pai/filho via BFS na árvore (O(C+U)):

$$O(C + U)$$

por iteração, também subordinado.

#### Custo por iteração

Somando os quatro componentes, a seleção de entrante domina:

$$O(C \times U) + O(C + U) + O(C + U) = O(C \times U)$$

#### Número de iterações K

Para grafos de transporte bipartidos (problema de transporte clássico), o número de soluções básicas viáveis distintas é limitado por $\binom{C+U-1}{C}$. Com a regra de Dantzig, o limite prático observado na literatura é $K = O(C \times U)$ pivôs (Ahuja et al., 1993).

A adaptação de **grafo unificado** (seção 2.5) aumenta C+U de C+1 (um grafo por UP) para C+U, o que aumenta o número máximo de iterações. Porém a solução num único grafo é mais eficiente globalmente do que U execuções independentes.

#### Combinando: custo total do NS

$$\underbrace{O(C \times U)}_{\text{custo/iteração}} \times \underbrace{O(C \times U)}_{\text{iterações}} = O(C^2 \times U^2)$$

Para T tipos de recurso, adicionando a inicialização:

$$O(T \times (C^2 \times U^2 + C + U)) = O(T \times C^2 \times U^2)$$

#### Melhor caso do NS

Ocorre quando a solução básica inicial gerada pelo Big-M já é ótima, nenhum pivô é necessário (K=0). Isso acontece quando todos os custos reduzidos já satisfazem as condições de otimalidade na inicialização. Nesse caso, apenas a inicialização e o cálculo de potenciais são executados:

$$\Omega(T \times (C + U))$$

Com T=6, C=12, U=10 (cenário 1): $\Omega(132)$ operações, correspondente ao cenário onde a alocação mais próxima para cada UP já é globalmente ótima.

#### Pior caso do NS

Ocorre quando cada pivô envolve o maior ciclo possível (percorrendo toda a árvore) e o máximo de iterações é atingido:

$$O(T \times C^2 \times U^2)$$

Com T=6, C=12, U=59: $O(6 \times 144 \times 3.481) = O(3.007.584)$

### 5.5 Comparação de complexidade

| Componente | SSP | Network Simplex |
|---|---|---|
| DBSCAN (uma vez) | $\Theta(N^2)$ | $\Theta(N^2)$ |
| Construção do grafo | $O(T \times C \times U)$ | $O(T \times C \times U)$ |
| Melhor caso total | $\Omega(T \times U \times C)$ | $\Omega(T \times (C + U))$ |
| Pior caso total | $O(T \times U \times C^2)$ | $O(T \times C^2 \times U^2)$ |
| Garantia de otimalidade | Não — aproximação gulosa | Sim — ótimo global |
| Tempo médio observado | ~26 ms | ~80 ms |

**O SSP tem pior caso assintoticamente melhor** $O(U \times C^2)$ vs $O(C^2 \times U^2)$ por tipo. A diferença é um fator U no expoente. Isso acontece porque o Dijkstra simplificado do SSP é O(C) por chamada, a busca linear em C clusters é mais barata que a seleção de entrante O(C×U) do NS, que precisa avaliar todas as arestas não básicas.

**O NS tem melhor caso melhor** $\Omega(C+U)$ vs $\Omega(U \times C)$. Se a solução inicial já for ótima (K=0), o NS termina após apenas a inicialização, enquanto o SSP sempre precisa de pelo menos U iterações para verificar todas as UPs.

### 5.6 Impacto das adaptações na complexidade (resumo)

| Adaptação | Algoritmo | Impacto |
|---|---|---|
| DBSCAN: N→C | Ambos | Reduz expoente de $N^2$ para $C^2$ — fator ~2.026× |
| Filtro de distância | Ambos | Reduz E abaixo de C×U — constante prática |
| Fator de severidade | Ambos | Nenhum impacto assintótico |
| Fluxo em bloco | SSP | Reduz K de D para ≤ C×U — melhora $O(D \times U \times C)$ para $O(C^2 \times U^2)$ |
| Grafo unificado | NS | Aumenta U de 1 para U — necessário para correção |
| Balanceamento | NS | Adiciona O(C+U) — desprezível |

### 5.7 Por que os tempos observados ficam bem abaixo do pior caso

Para ambos os algoritmos, os tempos observados (< 1–127 ms) estão muito abaixo do pior caso teórico por dois motivos:

**Esparsidade do grafo:** o filtro de distância elimina muitas arestas, na prática, cada UP está dentro do raio de apenas 3 a 8 dos 12 clusters, não de todos os 12. Isso reduz E consideravelmente abaixo de C×U.

**Convergência rápida na prática:** o pior caso do SSP assume que cada UP precisa de todos os C clusters, o que raramente ocorre. O pior caso do NS assume K = C×U pivôs, mas grafos de transporte bipartidos convertem tipicamente em K = O(C+U) pivôs na prática (Ahuja et al., 1993), muito abaixo de O(C×U).


## 6. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.

ESTER, M. et al. A density-based algorithm for discovering clusters in large spatial databases with noise. *Proceedings of KDD-96*, 1996.

ORLIN, J. B. A faster strongly polynomial minimum cost flow algorithm. *Operations Research*, v. 41, n. 2, p. 338–350, 1993.
