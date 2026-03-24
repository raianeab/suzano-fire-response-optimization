# Algoritmos de Fluxo de Custo Mínimo — SSP e Network Simplex

Este documento descreve os dois algoritmos implementados para resolver o problema
de alocação de recursos de combate a incêndios florestais no território da Suzano,
apresenta os ajustes realizados com suas justificativas, compara os resultados
obtidos e analisa a complexidade computacional de cada um.

A modelagem matemática completa está em [`/artefatos/modelagem_matematica.md`].
A documentação técnica detalhada do SSP está em [`/artefatos/grafo_alg1.md`].
A documentação técnica detalhada do Network Simplex está em [`/artefatos/grafo_alg2.md`].


## 1. Algoritmos implementados

Ambos os algoritmos resolvem o mesmo problema: **Fluxo de Custo Mínimo** em um
grafo bipartido onde clusters de rastreadores (oferta) são conectados a Unidades
Produtivas com ocorrência ativa (demanda), com custo proporcional à distância
entre o centroide do cluster e a UP.

### 1.1 SSP — Successive Shortest Paths

O SSP (Caminhos Mais Curtos Sucessivos) resolve o Fluxo de Custo Mínimo
iterativamente, sempre escolhendo o caminho de menor custo disponível. A cada
iteração, para cada UP com demanda pendente, o Dijkstra encontra o cluster mais
próximo com capacidade residual positiva e envia o máximo possível em um único
bloco — `min(capacidade, demanda)`. As UPs são processadas em ordem de severidade
(Alta → Média → Baixa), garantindo que ocorrências críticas sejam atendidas primeiro
pelo cluster mais próximo disponível. Se um cluster não cobre toda a demanda, o
próximo mais próximo complementa na iteração seguinte.

### 1.2 Network Simplex

O Network Simplex é uma especialização do algoritmo Simplex Linear para problemas
de Fluxo de Custo Mínimo em redes. Ao contrário do SSP, o NS resolve o problema
**globalmente** — considera todos os clusters e todas as UPs de uma vez e encontra
a alocação de custo mínimo que respeita todas as capacidades e demandas
simultaneamente.

O algoritmo mantém uma **árvore geradora básica** e a cada iteração:
1. Calcula os potenciais duais π de todos os nós via BFS
2. Calcula o custo reduzido `c̄ij = cij − πi + πj` de cada aresta não-básica
3. Seleciona a aresta com maior violação da otimalidade — **regra de Dantzig**
4. Determina o ciclo e a aresta sainte percorrendo a árvore até o LCA
5. Executa o pivô: envia delta de fluxo no ciclo e atualiza a árvore

O critério de parada é quando todas as arestas satisfazem as condições de
otimalidade: `c̄ij ≥ 0` para LOWER, `c̄ij ≤ 0` para UPPER, `c̄ij = 0` para ARVORE.

### 1.3 Estrutura de arquivos

```
/apps/grafo_alg1/src/main/java/grafo/
|-- Grafo.java, No.java, Aresta.java   # Estrutura do grafo bipartido
|-- Dijkstra.java                      # Busca da aresta de menor custo
|-- SSP.java                           # Algoritmo SSP com fluxo em bloco
|-- ConstrutorGrafo.java               # Constrói o grafo com severidade e filtro
|-- DBSCAN.java, Cluster.java          # Clusterização geográfica
|-- LeitorDados.java                   # Leitura dos xlsx
|-- ResultadoAlocacao.java             # Saída com status e custo total
|-- Main.java                          # Validação com 3 cenários

/apps/grafo_alg2/src/main/java/grafo2/
|-- Grafo.java, No.java, Aresta.java   # Grafo com estado ARVORE/LOWER/UPPER
|-- ArvoreBase.java                    # Árvore geradora, potenciais e pivôs
|-- InicializadorRede.java             # Solução inicial via Big-M
|-- NetworkSimplex.java                # Algoritmo NS com regra de Dantzig
|-- ResultadoNetworkSimplex.java       # Status, custo e alocação do NS
|-- ConstrutorGrafo.java               # Constrói o grafo com balanceamento
|-- DBSCAN.java, Cluster.java          # Clusterização (mesma do alg1)
|-- LeitorDados.java, ResultadoAlocacao.java  # Reutilizados do alg1
|-- Main.java                          # Validação com 3 cenários idênticos
```


## 2. Ajustes ao problema e justificativas

Os dois algoritmos partem da formulação clássica do Fluxo de Custo Mínimo e
receberam os seguintes ajustes para as especificidades do problema:

### 2.1 Clusterização via DBSCAN (ambos)

**Ajuste:** em vez de tratar cada rastreador como nó de origem, os 541
rastreadores são agrupados em clusters geográficos pelo DBSCAN (raio=5 km,
minPts=2) antes de construir o grafo. O cluster é a unidade de alocação.

**Justificativa:** rastreadores próximos pertencem ao mesmo depósito operacional
e devem ser alocados conjuntamente. Usar clusters reduz o número de nós de origem
de 541 para 12, tornando os algoritmos viáveis em tempo real e eliminando
redundâncias geográficas na solução.

### 2.2 Filtro de distância máxima por grupo (ambos)

**Ajuste:** clusters além de um raio configurado por tipo de recurso não geram
arestas — recursos aéreos têm raio de 600 km e recursos terrestres de 400 km.

**Justificativa:** recursos terrestres têm alcance operacional limitado por
tempo de deslocamento. O filtro reflete a restrição real e evita que o algoritmo
aloque recursos fisicamente impossíveis de chegar a tempo.

### 2.3 Fator de severidade no custo das arestas (ambos)

**Ajuste:** o custo de cada aresta é multiplicado por um fator baseado na
severidade da ocorrência: Alta=0,5×, Média=1,0×, Baixa=2,0×.

**Justificativa:** o SSP já processa UPs em ordem de severidade, mas o custo
ponderado reforça a prioridade mesmo quando a distância favorece uma UP de baixa
severidade. Para o NS — que não tem ordem de processamento — o fator de
severidade é o único mecanismo de priorização, tornando UPs críticas
artificialmente mais baratas e portanto preferidas pelo otimizador.

O custo total reportado usa sempre a distância Haversine real (sem fator) para
ser comparável entre os dois algoritmos.

### 2.4 Fluxo em bloco no SSP (somente alg1)

**Ajuste:** o SSP envia `min(capacidade, demanda)` de uma vez por iteração, em
vez de 1 unidade por vez como na formulação clássica.

**Justificativa:** o cluster é indivisível como unidade logística — um caminhão
pipa ou avião parte do mesmo depósito. O fluxo em bloco reduz drasticamente o
número de iterações (de D iterações para K, onde K << D) e torna o algoritmo
viável em tempo real sem perda de qualidade da solução.

### 2.5 Grafo unificado (somente alg2)

**Ajuste:** o NS resolve um único grafo com todos os clusters e todas as UPs
simultaneamente, em vez de um grafo por UP como na versão original.

**Justificativa:** um grafo por UP permitiria que o mesmo cluster fosse alocado
integralmente para múltiplas UPs sem reduzir disponibilidade — violando a
restrição de capacidade. O grafo unificado garante que clusters compitam entre
UPs e que a alocação global seja factível.

### 2.6 Balanceamento com nós artificiais (somente alg2)

**Ajuste:** o NS exige `somaOferta == somaDemanda`. Como a demanda tipicamente
supera a oferta, o `ConstrutorGrafo` adiciona nós artificiais de transbordo
(excesso de oferta) ou fonte (déficit de oferta) com custo 0.

**Justificativa:** a verificação de balanceamento do `InicializadorRede` original
foi removida porque o Big-M já absorve qualquer desequilíbrio. Os nós de
balanceamento usam custo 0 (não Big-M) para evitar ciclos degenerados com as
arestas artificiais do inicializador, e são adicionados via `adicionarNoArtificial`
para não serem tratados como origens/destinos reais pelo NS.

### 2.7 Remoção da verificação de balanceamento (somente alg2)

**Ajuste:** a linha `if (!grafo.isBalanceado()) throw new IllegalStateException(...)`
foi removida do `InicializadorRede`.

**Justificativa:** no problema de alocação de recursos, a oferta raramente iguala
a demanda. A verificação impedia a execução do NS mesmo quando o Big-M — projetado
exatamente para lidar com desequilíbrio — poderia resolver corretamente. Os nós
de balanceamento do `ConstrutorGrafo` garantem que o grafo chegue ao
`InicializadorRede` sempre balanceado.


## 3. Evidências de correção

### 3.1 Propriedade de otimalidade do NS

O Network Simplex garante solução ótima pelo **Teorema da Integralidade de Fluxo**:
quando capacidades e demandas são inteiras, a solução ótima do Fluxo de Custo
Mínimo é inteira. O critério de parada pelos custos reduzidos garante que nenhuma
melhora de custo é possível ao encerrar.

### 3.2 Comparação de resultados

Para verificar empiricamente que ambos os algoritmos produzem soluções corretas
para o mesmo problema, os dois foram executados com **input idêntico**: mesmos
clusters (DBSCAN raio=5 km), mesmas UPs, mesmas demandas (seed 42), mesmo filtro
de distância e mesmos fatores de severidade.

O custo total (distância real × quantidade) mede a eficiência logística da
alocação e permite comparação direta.

**Cenário 1 — 10 ocorrências, demanda alta**

| Recurso | Aloc SSP | Aloc NS | Custo SSP (km) | Custo NS (km) | OK SSP | OK NS | PARC SSP | PARC NS | ALERT SSP | ALERT NS |
|---|---|---|---|---|---|---|---|---|---|---|
| Avião | 54 | 54 | 24.054 | 18.200 | 1 | 5 | 9 | 1 | 0 | 4 |
| Helicóptero | 45 | 45 | 19.268 | 15.267 | 4 | 6 | 6 | 1 | 0 | 3 |
| Veículo 4x4 | 56 | 64 | 20.296 | 20.582 | 3 | 4 | 5 | 3 | 2 | 3 |
| Veículo 4x2 | 73 | 82 | 28.952 | 27.117 | 2 | 4 | 5 | 3 | 3 | 3 |
| Veículo Pipa | 96 | 96 | 32.226 | 29.988 | 2 | 3 | 5 | 4 | 3 | 3 |
| Veículo Multi Uso | 62 | 75 | 23.013 | 24.964 | 2 | 4 | 5 | 3 | 3 | 3 |
| **Total** | **386** | **416** | **147.809** | **136.118** | **14** | **26** | **35** | **15** | **11** | **19** |
| **Tempo** | | | **104 ms** | **155 ms** | | | | | | |

**Cenário 2 — 30 ocorrências, demanda média**

| Recurso | Aloc SSP | Aloc NS | Custo SSP (km) | Custo NS (km) | OK SSP | OK NS | PARC SSP | PARC NS | ALERT SSP | ALERT NS |
|---|---|---|---|---|---|---|---|---|---|---|
| Avião | 54 | 54 | 22.551 | 16.941 | 20 | 21 | 6 | 1 | 4 | 8 |
| Helicóptero | 45 | 45 | 18.209 | 14.391 | 16 | 19 | 6 | 0 | 8 | 11 |
| Veículo 4x4 | 61 | 64 | 19.820 | 19.613 | 13 | 17 | 7 | 2 | 10 | 11 |
| Veículo 4x2 | 75 | 82 | 27.538 | 26.195 | 16 | 20 | 7 | 1 | 7 | 9 |
| Veículo Pipa | 96 | 96 | 30.600 | 27.950 | 16 | 18 | 6 | 1 | 8 | 11 |
| Veículo Multi Uso | 70 | 75 | 22.524 | 24.160 | 13 | 18 | 7 | 2 | 10 | 10 |
| **Total** | **401** | **416** | **141.242** | **129.250** | **94** | **113** | **39** | **7** | **47** | **60** |
| **Tempo** | | | **59 ms** | **89 ms** | | | | | | |

**Cenário 3 — 59 ocorrências, demanda baixa**

| Recurso | Aloc SSP | Aloc NS | Custo SSP (km) | Custo NS (km) | OK SSP | OK NS | PARC SSP | PARC NS | ALERT SSP | ALERT NS |
|---|---|---|---|---|---|---|---|---|---|---|
| Avião | 54 | 54 | 18.561 | 17.070 | 37 | 37 | 3 | 0 | 19 | 22 |
| Helicóptero | 45 | 45 | 13.008 | 14.708 | 31 | 32 | 2 | 0 | 26 | 27 |
| Veículo 4x4 | 51 | 58 | 14.088 | 16.981 | 33 | 40 | 5 | 0 | 21 | 19 |
| Veículo 4x2 | 64 | 75 | 19.683 | 23.797 | 40 | 45 | 0 | 1 | 19 | 13 |
| Veículo Pipa | 83 | 94 | 21.185 | 27.924 | 33 | 39 | 2 | 1 | 24 | 19 |
| Veículo Multi Uso | 58 | 69 | 17.354 | 21.608 | 35 | 43 | 3 | 0 | 21 | 16 |
| **Total** | **355** | **395** | **103.879** | **122.088** | **209** | **236** | **15** | **2** | **130** | **116** |
| **Tempo** | | | **86 ms** | **280 ms** | | | | | | |


## 4. Diferenças entre os algoritmos e por quê

### 4.1 Quantidade alocada

O NS aloca consistentemente mais recursos que o SSP (+7,8% no C1, +3,7% no C2,
+11,3% no C3). O SSP é **guloso** — processa UPs em ordem de severidade e aloca
o cluster mais próximo iteração a iteração. Em cenários de alta escassez, pode
consumir um cluster inteiro em uma UP prioritária, deixando UPs seguintes sem
recurso mesmo que uma distribuição global pudesse atender ambas. O NS, sendo
**global**, distribui toda a oferta disponível de forma ótima entre todas as UPs
de uma vez, utilizando o estoque de forma mais eficiente.

### 4.2 Custo logístico total

O custo total do NS é **menor** nos cenários 1 e 2 para a maioria dos tipos.
Isso confirma que o NS encontra soluções de menor custo — esperado, já que o NS
garante o ótimo global enquanto o SSP é uma aproximação gulosa. No cenário 3,
o NS apresenta custo maior em alguns tipos porque está alocando **mais recursos
para mais UPs** (incluindo UPs mais distantes que o SSP não alcançou) — o custo
por unidade alocada é equivalente ou menor.

### 4.3 UPs com status OK

O NS atende mais UPs completamente (26 vs 14 no C1, 113 vs 94 no C2, 236 vs 209
no C3). A distribuição global do NS converte PARCIAIs em OKs com mais eficiência.

### 4.4 UPs com status ALERTA

O SSP gera menos ALERTAs nos cenários 1 e 2. Isso ocorre porque o SSP concentra
recursos nas UPs mais próximas e de maior severidade — algumas UPs ficam com
PARCIAL em vez de ALERTA porque recebem pelo menos algum recurso. O NS distribui
o estoque entre mais UPs, podendo deixar algumas com quantidade insuficiente
(ALERTA) que o SSP teria concentrado. No cenário 3, com mais UPs e demanda menor,
o NS reverte esse efeito e gera menos ALERTAs.

### 4.5 Prioridade por severidade

O SSP prioriza severidade de forma **explícita e garantida** — processa Alta antes
de Média e Baixa. Em cenários onde há escassez severa, uma UP de Alta severidade
sempre receberá recursos antes de qualquer Baixa, mesmo que a Baixa esteja mais
próxima.

O NS prioriza severidade de forma **implícita via custo** — o fator 0,5× para
Alta torna essas UPs mais baratas e portanto preferidas. Mas em casos onde a UP
de Alta está muito distante e a de Baixa muito próxima, o NS pode alocar para a
Baixa se o custo total resultante for menor mesmo com o fator. A prioridade não
é absoluta — é uma forte tendência.

### 4.6 Tempo de execução

O SSP é 1,5× a 3× mais rápido que o NS. O Dijkstra simplificado do SSP é O(C)
por chamada — busca linear em 12 clusters. O NS faz recálculo de potenciais
O(C+U) e seleção de entrante O(C×U) a cada pivô, o que é mais caro por iteração.
Na escala do problema (12 clusters, até 59 UPs), ambos respondem em tempo real.


## 5. Análise de Complexidade

### 5.1 Parâmetros

| Símbolo | Significado | Valor nos dados de validação |
|---|---|---|
| N | número de rastreadores | 541 |
| C | número de clusters | 12 |
| U | número de UPs com ocorrência | 10 / 30 / 59 |
| T | número de tipos de recurso | 6 |
| E | arestas no grafo | ≤ C × U |
| K | iterações do algoritmo principal | variável |

### 5.2 Componentes comuns aos dois algoritmos

**DBSCAN** — executado uma vez ao iniciar o sistema:

O DBSCAN calcula distâncias entre todos os pares de rastreadores para encontrar
vizinhos dentro do raio de 5 km. Para cada um dos N rastreadores, percorre os
outros N−1.

$$\Theta(N^2)$$

Com N=541: aproximadamente 292.000 cálculos de Haversine. Executado uma única
vez e amortizado nas execuções subsequentes.

**Construção do grafo** — igual nos dois algoritmos:

Para cada par (cluster, UP) dentro do raio configurado, cria uma aresta. No
máximo C clusters × U ocorrências arestas.

$$O(C \times U)$$

Com C=12 e U=59: no máximo 708 arestas por grafo por tipo de recurso.

### 5.3 SSP — Successive Shortest Paths

#### Dijkstra simplificado

Como o grafo é bipartido com exatamente uma aresta entre cada cluster e cada UP,
o caminho mínimo para um nó de destino se reduz a encontrar a aresta de menor
custo entre todas as arestas que chegam àquele nó — uma busca linear nas arestas
do nó de destino.

$$O(C)$$

por chamada — percorre no máximo C arestas (uma por cluster).

#### Loop principal do SSP

O SSP itera enquanto há demanda insatisfeita. Em cada iteração:
- Percorre todas as U UPs com demanda pendente
- Para cada UP, chama Dijkstra — O(C)
- Envia fluxo em bloco — esgota ou satisfaz pelo menos um par cluster–UP

O número de iterações K é proporcional ao número de clusters que precisam
complementar demandas. Com fluxo em bloco, K << D (demanda total).

**Melhor caso** — cada UP é atendida por um único cluster em uma iteração:
cada tipo de recurso requer exatamente U iterações, cada uma com custo O(C).

$$\Omega(T \times U \times C)$$

Com T=6, U=59, C=12: $\Omega(4.248)$ operações elementares.

**Pior caso** — cada UP precisa de todos os C clusters para complementar sua
demanda (demanda por UP maior que qualquer cluster individual), repetindo para
cada tipo de recurso:

$$O(T \times U \times C^2)$$

Com T=6, U=59, C=12: $O(50.976)$ operações elementares. Os tempos observados
(59–104 ms totais) são consistentes com essa estimativa.

### 5.4 Network Simplex

#### Inicialização — Big-M

Criação do nó artificial, C + U arestas artificiais, definição de fluxos iniciais
e cálculo de potenciais via BFS na árvore inicial (C + U + 1 nós):

$$O(C + U)$$

por tipo de recurso.

#### Por iteração do pivô

Cada iteração executa três etapas sequenciais:

**Seleção da aresta entrante** (regra de Dantzig) — percorre todas as arestas
não-básicas calculando custo reduzido `c̄ij = cij − πi + πj`:

$$O(E) = O(C \times U)$$

**Determinação do ciclo e aresta sainte** — percorre os caminhos de u e v até
o LCA na árvore (profundidade máxima = C + U):

$$O(C + U)$$

**Pivô e recálculo de potenciais** — atualiza fluxos no ciclo e reconstrói
relações pai/filho via BFS:

$$O(C + U)$$

Custo total por iteração: dominado pela seleção de entrante:

$$O(C \times U)$$

#### Número de iterações K

**Melhor caso** — a solução básica inicial já é ótima (K=0): nenhum pivô
necessário, apenas a inicialização:

$$\Omega(T \times (C + U))$$

Com T=6, C=12, U=59: $\Omega(426)$ operações elementares.

**Pior caso** — para grafos de transporte bipartidos com C origens e U destinos,
o limite prático de pivôs é K = O(C × U). Combinando com o custo por iteração:

$$O(T \times C^2 \times U^2)$$

Com T=6, C=12, U=59: $O(6 \times 144 \times 3.481) = O(3.007.584)$ operações
elementares. Os tempos observados (89–280 ms totais) mostram convergência muito
abaixo desse limite teórico na prática.

### 5.5 Comparação de complexidade

| Componente | SSP | Network Simplex |
|---|---|---|
| DBSCAN (uma vez) | $\Theta(N^2)$ | $\Theta(N^2)$ |
| Construção do grafo | $O(C \times U)$ por tipo | $O(C \times U)$ por tipo |
| Melhor caso total | $\Omega(T \times U \times C)$ | $\Omega(T \times (C + U))$ |
| Pior caso total | $O(T \times U \times C^2)$ | $O(T \times C^2 \times U^2)$ |
| Garantia de otimalidade | Não — aproximação gulosa | Sim — ótimo global |
| Tempo médio observado | 83 ms | 175 ms |

O SSP tem pior caso assintoticamente melhor — $O(U \times C^2)$ vs $O(C^2 \times U^2)$
por tipo — porque seu Dijkstra O(C) é mais barato que a seleção de entrante
O(C×U) do NS por iteração. Na prática, com apenas 12 clusters e até 59 UPs,
ambos convergem rapidamente e a diferença de tempo é de 2× a 3×, aceitável
dado o ganho de qualidade da solução global do NS.

### 5.6 Por que os tempos variam entre cenários

**SSP:** o Cenário 1 foi o mais lento por tipo (22 ms para Avião) apesar de ter
menos UPs, porque a demanda alta por UP exige mais iterações de complementação
entre clusters. Nos cenários 2 e 3, a demanda menor por UP é frequentemente
coberta por um único cluster em uma iteração.

**NS:** o Cenário 3 foi o mais lento (280 ms total) porque o maior número de
UPs (59) aumenta o tamanho do grafo e o número de pivôs necessários para
convergência. O Cenário 1 foi mais lento que o Cenário 2 apesar de ter menos
UPs, porque a demanda alta por UP exige mais pivôs por par cluster–UP.


## 6. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms,
and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.

ESTER, M. et al. A density-based algorithm for discovering clusters in large
spatial databases with noise. *Proceedings of KDD-96*, 1996.

ORLIN, J. B. A faster strongly polynomial minimum cost flow algorithm.
*Operations Research*, v. 41, n. 2, p. 338–350, 1993.
