# Análise de Corretude do Algoritmo

## 1. Introdução

## 1. Introdução

&emsp;Este documento apresenta uma análise de corretude dos algoritmos **Network Simplex** e **Dijkstra aplicado no Successive Shortest Path (SSP)**. A análise será conduzida por meio da definição de um **invariante de laço** e da aplicação do método de **indução**, garantindo que ambos os algoritmos produzem uma solução correta ao final de suas execuções.

---

## 2. Descrição do Algoritmo

### 2.1 Network Simplex

&emsp;O algoritmo tem como objetivo ().

&emsp;De forma resumida, ele funciona da seguinte maneira:

()

---

### 2.2 Successive Shortest Path (SSP)

&emsp;O algoritmo tem como objetivo ().

&emsp;De forma resumida, ele funciona da seguinte maneira:

()

---

## 3. Invariante do Laço

### 3.1 Network Simplex

&emsp;O invariante do laço principal do algoritmo é:

()

&emsp;Esse invariante é válido pois garante que().

---

### 3.2 Successive Shortest Path (SSP)

&emsp;O invariante do laço principal do algoritmo é:

()

&emsp;Esse invariante é válido pois garante que().

---

## 4. Prova de Corretude

### 4.1 Network Simplex

#### 4.1.1 Inicialização

&emsp;Antes da primeira iteração, temos que:

()

&emsp;Nesse ponto, o invariante é verdadeiro porque ().

---

#### 4.1.2 Manutenção

&emsp;Supondo que o invariante seja verdadeiro no início de uma iteração qualquer, analisamos a execução do laço:

- O que acontece na iteração  
- Como os valores são atualizados  

&emsp;Após essa atualização, o invariante continua sendo verdadeiro, pois ().

---

#### 4.1.3 Término

&emsp;O algoritmo termina quando ().

&emsp;Nesse momento, com base no invariante, podemos afirmar que:

- conclusão()

&emsp;Logo, o algoritmo produz uma solução correta para o problema proposto.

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