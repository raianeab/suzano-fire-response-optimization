# Análise de Corretude do Algoritmo

## 1. Introdução

&emsp;Este documento apresenta uma análise de corretude dos algoritmos **Network Simplex** e **Dijkstra aplicado no Successive Shortest Path (SSP)**. A análise será conduzida por meio da definição de um **invariante de laço** e da aplicação do método de **indução**, garantindo que ambos os algoritmos produzem uma solução correta ao final de suas execuções.

---

## 2. Descrição do Algoritmo

### 2.1 Network Simplex

&emsp;O algoritmo tem como objetivo resolver o problema de fluxo de custo mínimo, determinando uma alocação de fluxo que respeite as restrições de capacidade e conservação, ao mesmo tempo em que minimiza o custo total da rede.

&emsp;De forma resumida, ele funciona da seguinte maneira:

- Inicializa uma árvore básica viável que satisfaz oferta e demanda  
- Enquanto existir violação de otimalidade:
- Seleciona uma aresta entrante 
- Forma um ciclo ao inserir essa aresta  
- Calcula o delta máximo de fluxo permitido  
- Identifica a aresta sainte  
- Realiza o pivot, atualizando a solução  
- Termina quando não há mais violações de custo reduzido  

---

### 2.2 Successive Shortest Path (SSP)

&emsp;O algoritmo tem como objetivo resolver o problema de fluxo de custo mínimo em um grafo bipartido, no qual cada augmentação envia fluxo diretamente de um nó de origem para um nó de destino por meio de uma única aresta. Em cada iteração, o algoritmo escolhe a aresta viável de menor custo entre as disponíveis na iteração e envia por ela o maior fluxo possível, respeitando a capacidade residual da aresta e a demanda restante do destino.

&emsp;De forma resumida, ele funciona da seguinte maneira:

- Enquanto existir demanda não atendida:
- Percorre todas as arestas viáveis do grafo
- Seleciona a aresta viável de menor custo entre as disponíveis na iteração
- Calcula o fluxo a ser enviado como o mínimo entre a capacidade residual e a demanda restante
- Atualiza o fluxo da aresta e a demanda do destino
- Termina quando toda a demanda é atendida ou quando não há mais arestas viáveis

---

## 3. Invariante do Laço

### 3.1 Network Simplex

&emsp;O invariante do laço principal do algoritmo é:

I = {

∀(i,j): lᵢⱼ ≤ fᵢⱼ ≤ uᵢⱼ : fluxo respeita limites inferior e superior

∀v ∈ V: conservação de fluxo : fluxo que entra = fluxo que sai (exceto fontes/sumidouros)

T é árvore básica com n − 1 arestas : solução é uma base viável

π consistente : potenciais duais válidos

c̄ᵢⱼ definido : custos reduzidos bem definidos

}

Assim:{I} while (∃ (i,j) tal que c̄ᵢⱼ < 0) {C} {I ∧ ¬B}

Onde:

- V: conjunto de nós
- E: conjunto de arestas
- (i, j): aresta que conecta o nó i ao nó j
- fᵢⱼ: fluxo na aresta (i, j)
- lᵢⱼ: limite inferior da aresta (i, j)
- uᵢⱼ: limite superior (capacidade) da aresta (i, j)
- T: conjunto de arestas básicas (base), formando uma árvore geradora
- n: número de nós do grafo
- πᵢ: potencial dual associado ao nó i
- cᵢⱼ: custo da aresta (i, j)
- c̄ᵢⱼ: custo reduzido da aresta (i, j), definido a partir dos potenciais π
- c̄ᵢⱼ < 0: indica aresta candidata a entrar na base (melhora de custo possível)
- B: condição do laço (existe aresta não básica com custo reduzido negativo)
- C: operação de pivoteamento da base (entrada e saída de arestas na árvore)

A cada início de iteração, a solução corrente é uma solução básica viável em árvore: para toda aresta vale **lᵢⱼ ≤ fᵢⱼ ≤ uᵢⱼ**, a conservação de fluxo é satisfeita em todos os nós, as arestas básicas formam uma árvore geradora com **n − 1** arestas, e os potenciais duais **π** são consistentes com os custos das arestas básicas, de modo que os custos reduzidos **c̄ᵢⱼ** estão bem definidos.

&emsp;Esse invariante é válido pois garante que:

- o fluxo permanece dentro dos limites viáveis;  
- a conservação de fluxo é preservada;  
- a estrutura continua sendo uma árvore básica;  
- os custos reduzidos podem ser usados para detectar se ainda existe melhoria possível.  

---

### 3.2 Successive Shortest Path (SSP)

&emsp;O invariante do laço principal do algoritmo é:

I = {

∀e: 0 ≤ f(e) ≤ c(e) : fluxo em cada aresta respeita sua capacidade (não negativo e não excede o limite)


∀d: δ(d) ≥ 0 : demanda restante de cada destino nunca é negativa

∀o: Σ f_out(o) ≤ σ(o) : somatório do fluxo que sai da origem o não excede sua oferta inicial

}

B = ∃ d com δ(d) > 0 ∧ ∃ aresta viável

C = {

e* : aresta escolhida na iteração 

Δ = min(c(e*) - f(e*), δ(d)) : quantidade de fluxo enviada, limitada pela capacidade residual da aresta e pela demanda do destino

f(e*) ← f(e*) + Δ : atualiza o fluxo na aresta escolhida

δ(d) ← δ(d) - Δ : reduz a demanda restante do destino

σ(o) ← σ(o) - Δ : reduz a oferta disponível da origem

}

Assim: {I} while (∃ d com δ(d) > 0 ∧ ∃ aresta viável) {C} {I ∧ ¬B}

Onde:

- f(e): fluxo na aresta e
- c(e): capacidade da aresta e
- δ(d): demanda restante do destino d
- σ(o): oferta inicial da origem o
- f_out(o): fluxo total que sai da origem o
- e*: aresta viável de menor custo na iteração
- Δ: quantidade de fluxo enviada na iteração, limitada pela capacidade residual da aresta e pela demanda do destino
- B: condição do laço (existe demanda restante e aresta viável)
- C: operação de augmentação de fluxo (atualização de f(e), δ(d) e oferta)

&emsp;No início de cada iteração, a solução corrente é uma **solução viável parcial** do problema, na qual:

- para toda aresta *e*, o fluxo satisfaz **0 ≤ f(e) ≤ c(e)**;
- para todo destino *d*, a demanda restante **δ(d) ≥ 0** representa exatamente a parcela ainda não atendida;
- para toda origem *o*, o fluxo total já enviado não excede sua oferta inicial;
- a variável que representa a melhor escolha da iteração armazena a aresta viável de menor custo entre as disponíveis na iteração entre todas as já examinadas.

&emsp;Esse invariante é válido pois garante que:

- nenhuma alocação viola a capacidade das arestas;
- nenhuma demanda é atendida além do necessário;
- nenhuma origem fornece mais recursos do que sua disponibilidade inicial;
- a cada iteração, a augmentação utiliza a aresta viável de menor custo entre as disponíveis na iteração, evitando escolhas localmente inconsistentes com o critério de custo mínimo adotado.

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

- a solução é viável;  
- os potenciais duais são consistentes;  
- todas as arestas satisfazem as condições de otimalidade por custo reduzido.  

&emsp;Assim, pelas condições de complementaridade de folga do problema de fluxo de custo mínimo, a solução obtida é ótima.

&emsp;Logo, o algoritmo produz uma solução ótima para o problema de fluxo de custo mínimo.

---

### 4.2 Successive Shortest Path (SSP)

#### 4.2.1 Inicialização

&emsp;Antes da primeira iteração, temos que:

- nenhum fluxo foi enviado, isto é, **f(e) = 0** para toda aresta;
- toda a demanda original permanece não atendida;
- nenhuma capacidade foi utilizada;
- nenhuma origem excedeu sua oferta.

&emsp;Nesse ponto, o invariante é verdadeiro porque a solução inicial é viável: todas as capacidades são respeitadas, toda demanda restante é consistente com o fluxo recebido, e ainda não houve nenhuma escolha de aresta que viole o critério do algoritmo. Portanto, todas as condições de I são satisfeitas antes da primeira iteração.

---

#### 4.2.2 Manutenção

&emsp;Supondo que o invariante seja verdadeiro no início de uma iteração qualquer, analisamos a execução do laço C:

- o algoritmo percorre as arestas do grafo e identifica a aresta viável de menor custo entre as disponíveis na iteração;
- calcula o fluxo a ser enviado como o mínimo entre a capacidade residual da aresta e a demanda restante do destino;
- atualiza o fluxo dessa aresta;
- reduz a demanda restante do destino;
- atualiza a disponibilidade da origem correspondente.

&emsp;Após essa atualização, com a execição de c:

- o fluxo continua satisfazendo **0 ≤ f(e) ≤ c(e)**;
- a demanda restante do destino continua não negativa;
- nenhuma origem ultrapassa sua oferta inicial;
- a escolha realizada na iteração continua obedecendo ao critério de menor custo entre as disponíveis na iteração entre as arestas viáveis.

&emsp;Logo, o invariante é preservado.

---

#### 4.2.3 Término

&emsp;O algoritmo termina quando:

- toda a demanda foi atendida, ou
- não existe mais nenhuma aresta viável com capacidade residual positiva e destino com demanda pendente.

&emsp;Nesse momento, com base no invariante, podemos afirmar que:

- a solução construída é viável;
- não existe mais augmentação possível pelas arestas disponíveis do grafo;
- todas as augmentações realizadas seguiram o critério de escolher a aresta viável de menor custo entre as disponíveis na iteração.

&emsp;Portanto a condição ¬B é satisfeita.
