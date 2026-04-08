# Análise de Corretude do Algoritmo

## 1. Introdução

&emsp;Este documento apresenta uma análise de corretude do algoritmo (), utilizado para ()).

&emsp;A análise será conduzida por meio da definição de um **invariante de laço** e da aplicação do método de **indução**, garantindo que o algoritmo produz uma solução correta ao final de sua execução.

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

No início de cada iteração do laço principal, todas as alocações realizadas até aquele momento são válidas: o fluxo registrado em cada aresta nunca excede sua capacidade, a demanda restante de cada nó de destino nunca é negativa e representa exatamente a parcela ainda não atendida, e os recursos já alocados correspondem apenas à disponibilidade real dos clusters.

0 ≤ f(e) ≤ c(e)

δ(d) ≥ 0

δ(d) = δ₀(d) − ∑_{e ∈ In(d)} f(e)

c(e) − f(e) ≥ 0

∑_{e ∈ Out(o)} f(e) ≤ σ₀(o)

&emsp;em que:

f(e) representa o fluxo atualmente enviado pela aresta (e);

c(e) representa a capacidade atual da aresta (e);

δ(d) representa a demanda restante do destino (d);

δ₀(d) representa a demanda inicial do destino (d);

In(d) é o conjunto das arestas que chegam ao destino (d);

Out(o) é o conjunto das arestas que saem do cluster (o);

σ₀(o) representa a disponibilidade inicial do cluster (o).

&emsp;Esse invariante é válido pois garante que:

 Esse invariante é válido pois garante que, a cada passo do algoritmo, o estado da solução permanece consistente com as restrições do problema. Assim, nenhuma iteração produz uma alocação impossível, já que o fluxo enviado é sempre limitado pela capacidade residual da aresta e pela demanda restante do destino, preservando a corretude parcial da solução construída até o momento.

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

- Para toda aresta e, o fluxo é inicializado como zero, ou seja, f(e) = 0;
- A capacidade das arestas c(e) corresponde à disponibilidade inicial dos clusters;
- Para todo destino d, a demanda restante é igual à demanda inicial, isto é, δ(d) = δ₀(d);
- Nenhuma alocação foi realizada até esse momento.

&emsp;Nesse ponto, o invariante é verdadeiro porque todas as restrições são satisfeitas trivialmente: como não há fluxo enviado, temos 0 ≤ f(e) ≤ c(e) para toda aresta, e como nenhuma demanda foi atendida ainda, vale δ(d) = δ₀(d) ≥ 0. Além disso, não houve consumo de recursos dos clusters, garantindo que a solução inicial é válida e consistente com as condições do problema.

---

#### 4.2.2 Manutenção

&emsp;Supondo que o invariante seja verdadeiro no início de uma iteração qualquer, analisamos a execução do laço:

- Para cada destino d com demanda positiva, o algoritmo busca uma aresta válida de menor custo logístico com capacidade residual positiva;
- O fluxo enviado é definido como o mínimo entre a capacidade residual da aresta e a demanda restante do destino, ou seja, fluxo = min(capacidadeResidual, demanda);
- O fluxo da aresta é atualizado, aumentando f(e);
- A demanda do destino é reduzida, atualizando δ(d);
- A disponibilidade do cluster é atualizada conforme os recursos alocados;
- As capacidades das arestas são sincronizadas com a nova disponibilidade do cluster.

&emsp;Após essa atualização, o invariante continua sendo verdadeiro, pois:

- O fluxo em cada aresta continua respeitando sua capacidade, já que o valor enviado é limitado pela capacidade residual, garantindo que f(e) ≤ c(e);
- A demanda do destino não se torna negativa, pois a redução é limitada pelo valor da própria demanda, garantindo que δ(d) ≥ 0;
- A relação δ(d) = δ₀(d) − fluxo_recebido(d) continua válida, pois toda redução de demanda corresponde exatamente ao fluxo enviado;
- A capacidade residual das arestas permanece não negativa, mantendo a consistência entre fluxo e capacidade;
- Nenhum recurso é alocado além da disponibilidade dos clusters, pois a sincronização das capacidades garante que futuras alocações respeitem o estoque disponível.

&emsp;Dessa forma, todas as propriedades do invariante são preservadas após cada iteração, mantendo a validade da solução parcial ao longo da execução do algoritmo.

---

#### 4.2.3 Término

&emsp;O algoritmo termina quando não existe mais nenhum destino com demanda positiva, isto é, quando g.temDemandaInsatisfeita() é falso, ou quando não é possível enviar fluxo adicional em uma iteração.

&emsp;Nesse momento, com base no invariante, podemos afirmar que:

- Todo fluxo atribuído respeita as capacidades das arestas, ou seja, 0 ≤ f(e) ≤ c(e);
- A demanda restante de cada destino é não negativa, isto é, δ(d) ≥ 0;
- Para todo destino d, a demanda foi totalmente atendida (δ(d) = 0) ou não pôde ser completamente atendida devido à limitação de capacidade das arestas e disponibilidade dos clusters;
- Todas as alocações realizadas são válidas e consistentes com as restrições do problema.

&emsp;Logo, o algoritmo produz uma solução correta para o problema proposto, pois constrói uma alocação viável que atende as demandas na medida do possível, respeitando integralmente as restrições de capacidade e disponibilidade.
