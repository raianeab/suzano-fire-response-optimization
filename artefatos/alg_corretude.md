# Análise de Corretude do Algoritmo

## 1. Introdução

&emsp;Este documento apresenta uma análise de corretude dos algoritmos **Network Simplex** e **Dijkstra aplicado no Successive Shortest Path (SSP)**. A análise será conduzida por meio da definição de um **invariante de laço** e da aplicação do método de **indução**, garantindo que ambos os algoritmos produzem uma solução correta ao final de suas execuções.

---

## 2. Descrição do Algoritmo

### 2.1 Network Simplex

&emsp;O algoritmo tem como objetivo resolver o problema de **fluxo de custo mínimo**, determinando uma alocação de fluxo que respeite as restrições de capacidade e conservação, ao mesmo tempo em que minimiza o custo total da rede.

&emsp;De forma resumida, ele funciona da seguinte maneira:

- Inicializa uma **árvore básica viável** que satisfaz oferta e demanda  
- Enquanto existir violação de otimalidade:
  - Seleciona uma **aresta entrante** (Regra de Dantzig)  
  - Forma um **ciclo** ao inserir essa aresta  
  - Calcula o **delta máximo de fluxo** permitido  
  - Identifica a **aresta sainte**  
  - Realiza o **pivot**, atualizando a solução  
- Termina quando não há mais violações de custo reduzido  

---

### 2.2 Successive Shortest Path (SSP)

&emsp;O algoritmo tem como objetivo ().

&emsp;De forma resumida, ele funciona da seguinte maneira:

()

---

## 3. Invariante do Laço

### 3.1 Network Simplex

&emsp;O invariante do laço principal do algoritmo é:

&emsp;A cada início de iteração, a solução corrente é uma **solução viável básica em árvore**: o fluxo respeita as restrições de conservação em todos os nós, as capacidades de todas as arestas, e a estrutura de suporte forma uma árvore geradora com exatamente **n − 1** arestas básicas. Além disso, os **potenciais duais** associados aos nós da árvore são consistentes com os custos das arestas básicas, isto é, para toda aresta básica *(i, j)*, vale **πⱼ − πᵢ = cᵢⱼ**.

&emsp;Esse invariante é válido pois garante que:

- O fluxo sempre respeita as **capacidades residuais**, mantendo a solução no domínio viável do problema;
- A **conservação de fluxo** é satisfeita em todo nó, assegurando que oferta e demanda estão equilibradas;
- A estrutura permanece uma **árvore básica geradora**, condição necessária para que os potenciais duais estejam bem definidos e para que o critério de otimalidade por custos reduzidos seja aplicável;
- Os **custos reduzidos** das arestas não-básicas podem ser calculados a partir dos potenciais duais como **c̄ᵢⱼ = cᵢⱼ − πⱼ + πᵢ**, e enquanto existir alguma aresta com **c̄ᵢⱼ < 0**, a solução não é ótima e um pivot válido pode ser executado sem violar o invariante.

---

### 3.2 Successive Shortest Path (SSP)

&emsp;O invariante do laço principal do algoritmo é:

()

&emsp;Esse invariante é válido pois garante que().

---

## 4. Prova de Corretude

### 4.1 Network Simplex

#### 4.1.1 Inicialização

&emsp;Antes da primeira iteração, o algoritmo constrói uma solução inicial por meio de um **nó artificial** conectado a todos os nós da rede. Para cada nó com oferta **bᵢ > 0**, cria-se uma aresta artificial do nó artificial para *i* com fluxo *bᵢ*; para cada nó com demanda **bᵢ < 0**, cria-se uma aresta de *i* para o nó artificial com fluxo *|bᵢ|*. Todas essas arestas recebem custo suficientemente alto (big-M), de modo que qualquer solução ótima real as exclua. O conjunto dessas **n** arestas artificiais, junto com o nó artificial, forma uma árvore geradora com exatamente **n − 1** arestas básicas (uma por nó original).

&emsp;Nesse ponto, o invariante é verdadeiro porque:

- **Conservação de fluxo**: por construção, cada nó *i* tem seu excesso ou déficit exatamente suprido pela aresta artificial correspondente, satisfazendo a equação de balanço em todos os nós;
- **Capacidade das arestas**: as arestas artificiais têm capacidade ilimitada (ou suficientemente grande), portanto nenhuma restrição é violada;
- **Estrutura de árvore**: as n − 1 arestas artificiais formam uma árvore geradora conexa e acíclica;
- **Consistência dos potenciais duais**: os potenciais são inicializados como **πᵢ = cᵢₐᵣₜ** para todo nó *i*, satisfazendo **πⱼ − πᵢ = cᵢⱼ** para cada aresta básica.

---

#### 4.1.2 Manutenção

&emsp;Em cada iteração:

- Uma aresta entrante com custo reduzido negativo é escolhida  
- Um ciclo é formado  
- O fluxo é ajustado respeitando capacidades  
- Uma aresta sainte é removida  

&emsp;Assim:

- a conservação de fluxo é mantida  
- as capacidades não são violadas  
- a estrutura continua sendo uma árvore  

&emsp;Logo, o invariante é preservado.

---

#### 4.1.3 Término

&emsp;O algoritmo termina quando não existe nenhuma aresta não-básica com custo reduzido negativo, ou seja, **c̄ᵢⱼ ≥ 0** para toda aresta *(i, j)* não pertencente à árvore.

&emsp;Nesse momento, com base no invariante, podemos afirmar que:

- A solução corrente é **viável** — satisfaz conservação de fluxo e restrições de capacidade;
- Os potenciais duais **π** são bem definidos e consistentes com a árvore;
- Para toda aresta básica *(i, j)*: **c̄ᵢⱼ = 0** (por definição de potencial dual);
- Para toda aresta não-básica *(i, j)* com **fᵢⱼ = 0**: **c̄ᵢⱼ ≥ 0**;
- Para toda aresta não-básica *(i, j)* com **fᵢⱼ = uᵢⱼ**: **c̄ᵢⱼ ≤ 0**.

&emsp;Essas três condições correspondem exatamente às **condições de complementaridade de folga** do problema dual de fluxo de custo mínimo, que são necessárias e suficientes para a otimalidade (pelo Teorema da Dualidade Forte em programação linear). Em particular, qualquer redirecionamento de fluxo em qualquer ciclo da rede teria custo não-negativo, pois todo ciclo *C* satisfaz **∑(i,j)∈C c̄ᵢⱼ ≥ 0**.

&emsp;Logo, **o algoritmo produz uma solução ótima para o problema de fluxo de custo mínimo**.

---

### 4.2 Successive Shortest Path (SSP)

#### 4.2.1 Inicialização

&emsp;Antes da primeira iteração, temos que:

()

&emsp;Nesse ponto, o invariante é verdadeiro porque ().

---

#### 4.2.2 Manutenção

&emsp;Supondo que o invariante seja verdadeiro no início de uma iteração qualquer, analisamos a execução do laço:

- O que acontece na iteração  
- Como os valores são atualizados  

&emsp;Após essa atualização, o invariante continua sendo verdadeiro, pois ().

---

#### 4.2.3 Término

&emsp;O algoritmo termina quando ().

&emsp;Nesse momento, com base no invariante, podemos afirmar que:

- conclusão()

&emsp;Logo, o algoritmo produz uma solução correta para o problema proposto.