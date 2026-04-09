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

> A cada início de iteração, a solução corrente é uma **solução básica viável em árvore**: para toda aresta vale **lᵢⱼ ≤ fᵢⱼ ≤ uᵢⱼ**, a conservação de fluxo é satisfeita em todos os nós, as arestas básicas formam uma árvore geradora com **n − 1** arestas, e os potenciais duais **π** são consistentes com os custos das arestas básicas, de modo que os custos reduzidos **c̄ᵢⱼ** estão bem definidos.

&emsp;Esse invariante é válido pois garante que:

- o fluxo permanece dentro dos **limites viáveis**;  
- a **conservação de fluxo** é preservada;  
- a estrutura continua sendo uma **árvore básica**;  
- os **custos reduzidos** podem ser usados para detectar se ainda existe melhoria possível.  

---

### 3.2 Successive Shortest Path (SSP)

&emsp;O invariante do laço principal do algoritmo é:

()

&emsp;Esse invariante é válido pois garante que().

---

## 4. Prova de Corretude

### 4.1 Network Simplex

#### 4.1.1 Inicialização

&emsp;Antes da primeira iteração, o algoritmo constrói uma solução inicial viável por meio de arestas artificiais de custo alto, conectando todos os nós a uma raiz artificial. As arestas reais começam no limite inferior, e as artificiais carregam o fluxo necessário para satisfazer oferta e demanda.

&emsp;Nesse ponto, o invariante é verdadeiro porque:

- o fluxo inicial respeita **lᵢⱼ ≤ fᵢⱼ ≤ uᵢⱼ**;  
- a conservação de fluxo é satisfeita;  
- as arestas básicas formam uma árvore;  
- os potenciais duais podem ser calculados de forma consistente na árvore.  

---

#### 4.1.2 Manutenção

&emsp;Supondo que o invariante seja verdadeiro no início de uma iteração, o algoritmo:

- seleciona uma aresta entrante com violação de custo reduzido;  
- forma o ciclo correspondente;  
- calcula o delta máximo sem violar limites;  
- ajusta o fluxo ao longo do ciclo;  
- remove a aresta sainte e insere a entrante na árvore;  
- recalcula os potenciais duais.  

&emsp;Após essa atualização:

- os fluxos continuam dentro dos limites;  
- a conservação de fluxo é preservada;  
- a estrutura continua sendo uma árvore com **n − 1** arestas básicas;  
- os potenciais e custos reduzidos continuam bem definidos.  

&emsp;Logo, o invariante é preservado.

---

#### 4.1.3 Término

&emsp;O algoritmo termina quando não existe nenhuma aresta não-básica com violação de otimalidade, isto é, quando não há custo reduzido que permita melhorar a solução.

&emsp;Nesse momento, com base no invariante, podemos afirmar que:

- a solução é **viável**;  
- os potenciais duais são consistentes;  
- todas as arestas satisfazem as condições de otimalidade por custo reduzido.  

&emsp;Assim, pelas condições de complementaridade de folga do problema de fluxo de custo mínimo, a solução obtida é **ótima**.

&emsp;Logo, o algoritmo produz uma solução correta para o problema proposto.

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