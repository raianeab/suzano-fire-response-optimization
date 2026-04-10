# Análise de Corretude dos Algoritmos

## 1. Introdução

&emsp;Este documento apresenta a análise de corretude formal dos algoritmos **Network Simplex** e **Successive Shortest Paths (SSP)**, ambos aplicados ao problema de Fluxo de Custo Mínimo. A análise é conduzida pela definição precisa do **invariante de laço** de cada algoritmo e pela aplicação de **indução matemática** sobre esse invariante, conforme a estrutura clássica de Cormen et al. (2009, Seção 2.1): prova de (i) inicialização — P(0) —, (ii) manutenção — P(k−1) ⟹ P(k) — e (iii) término.

&emsp;O **Network Simplex** é um algoritmo de pivoteamento em bases viáveis para o Fluxo de Custo Mínimo em grafos direcionados gerais G = (V, E). Cada solução mantida pelo algoritmo é uma **solução básica em árvore**: as arestas básicas formam uma árvore geradora de G, e os potenciais duais associados a essa árvore definem os custos reduzidos de todas as demais arestas. O algoritmo itera realizando trocas de base (pivôs) enquanto existir uma aresta com custo reduzido negativo, e termina quando as condições de otimalidade dual estão satisfeitas (Ahuja, Magnanti e Orlin, 1993, Cap. 10).

&emsp;O **SSP** é analisado na sua estrutura clássica (Ahuja, Magnanti e Orlin, 1993, Cap. 9), aplicada ao grafo bipartido do sistema. Nesse grafo, os nós à esquerda são **clusters de rastreadores** denotados Cᵢ, onde i identifica o cluster que representam concentrações geográficas de recursos disponíveis (oferta). Os nós à direita são **Unidades Produtivas com ocorrência ativa**, denotadas Uⱼ, onde j identifica a UP (demanda). Cada aresta (Cᵢ, Uⱼ) conecta diretamente um cluster a uma UP, de modo que todo caminho aumentante tem comprimento exatamente 1. Nessa topologia, o passo clássico de Dijkstra sobre o grafo residual reduz-se à busca global da aresta de menor custo logístico disponível, sem necessidade de fila de prioridade, mas semanticamente equivalente ao SSP clássico. Como cada augmentação ocorre em arestas diretas de comprimento 1 (sem caminhos com múltiplos arcos), o passo de Dijkstra reduz-se à busca do mínimo global. A garantia de que nenhum re-roteamento posterior pode reduzir o custo é dada formalmente pelo Lema 2 (ausência de ciclos negativos no grafo residual) na Seção 5.2.
## 2. Definições e Notação

### 2.1 Network Simplex

| Símbolo | Significado |
|---|---|
| G = (V, E) | grafo direcionado do problema de fluxo |
| fᵢⱼ | fluxo na aresta (i, j) |
| lᵢⱼ, uᵢⱼ | limites inferior e superior de capacidade da aresta (i, j) |
| cᵢⱼ | custo unitário da aresta (i, j) |
| bᵥ | balanço do nó v (positivo: oferta; negativo: demanda) |
| T | conjunto das arestas básicas (formam árvore geradora) |
| n | número de nós (inclui a raiz artificial r quando presente) |
| πᵥ | potencial dual do nó v |
| c̄ᵢⱼ = cᵢⱼ − πᵢ + πⱼ | custo reduzido da aresta (i, j) |

### 2.2 Successive Shortest Paths (SSP)

| Símbolo | Significado |
|---|---|
| G = (S ∪ D, E) | grafo bipartido: S = clusters (oferta), D = UPs (demanda) |
| f^(k) | função de fluxo após a k-ésima augmentação |
| σᵢ | oferta total do cluster i (rastreadores disponíveis do tipo) |
| disp^(k)(i) | disponibilidade residual do cluster i após k augmentações: disp^(k)(i) = σᵢ − Σⱼ f^(k)(i,j) |
| cost(i, j) | custo logístico da aresta (i, j) = distância × fatorSeveridade |
| δ^(k)(j) | demanda restante da UP j após k augmentações |
| Fₖ | volume total de fluxo enviado após k augmentações: Fₖ = F_{k−1} + Δₖ |
| (i\*, j\*) | aresta de menor custo logístico disponível escolhida na iteração k |
| Δₖ | fluxo enviado na iteração k: Δₖ = min(disp^(k−1)(i\*), δ^(k−1)(j\*)) |
| cost(f) | custo total do fluxo f: Σ_{(i,j)∈E} cost(i,j) · f(i,j) |

## 3. Invariante do Laço

### 3.1 Network Simplex

&emsp;Seja P_NS(k) o predicado que deve valer no início de cada iteração k do laço principal:

```
P_NS(k):

  (NS1)  ∀(i,j) ∈ E:    lᵢⱼ ≤ fᵢⱼ ≤ uᵢⱼ
                         [fluxo respeita capacidades]

  (NS2)  ∀v ∈ V:         Σ_{(u,v)∈E} f_{uv}  −  Σ_{(v,w)∈E} f_{vw}  =  bᵥ
                         [conservação de fluxo em todos os nós]

  (NS3)  T ⊂ E  com  |T| = n − 1  e  T forma árvore geradora de G
                         [solução básica viável em árvore]

  (NS4)  ∀(i,j) ∈ T:     c̄ᵢⱼ = 0  (i.e., cᵢⱼ = πᵢ − πⱼ)
                         [potenciais duais consistentes com a árvore]
```

&emsp;Notação do laço:

```
  B  =  (∃(i,j)∉T: fᵢⱼ=lᵢⱼ ∧ c̄ᵢⱼ<0) ∨ (∃(i,j)∉T: fᵢⱼ=uᵢⱼ ∧ c̄ᵢⱼ>0)
  C  =  pivoteamento: entrada de (i*,j*) na base, saída de (i°,j°)

  { P_NS(k) }  while B do C  { P_NS(k) ∧ ¬B }
```

&emsp;O invariante P_NS(k) capta o estado de uma **solução básica viável**: a árvore T indexa uma base viável do sistema linear (NS1–NS2); os potenciais π, definidos a partir de T via NS4, são consistentes com os custos básicos e permitem calcular c̄ᵢⱼ para toda aresta. A condição B captura os dois casos de não-otimalidade: uma aresta não-básica em seu limite inferior (fᵢⱼ = lᵢⱼ) com c̄ᵢⱼ < 0 indica que aumentar seu fluxo reduz o custo; uma aresta não-básica em seu limite superior (fᵢⱼ = uᵢⱼ) com c̄ᵢⱼ > 0 indica que diminuir seu fluxo reduz o custo. Enquanto B for verdadeiro, existe direção de melhoria de custo e o pivoteamento é aplicado.

### 3.2 Successive Shortest Paths (SSP)

&emsp;Seja P_SSP(k) o predicado que deve valer no início de cada iteração k do laço principal:

```
P_SSP(k):

  (S1)  ∀(i,j) ∈ E:    f^(k)(i,j) ≥ 0
                        [fluxo não negativo]

  (S2)  ∀j ∈ D:         δ^(k)(j) = δ(j) − Σᵢ f^(k)(i,j)  ≥  0
                        [demanda restante é consistente e não negativa]

  (S3)  ∀i ∈ S:         Σⱼ f^(k)(i,j)  ≤  σᵢ
                        [oferta do cluster i não foi excedida]

  (S4)  ∀f' viável com  Σ_{(i,j)} f'(i,j) = Fₖ:   cost(f^(k)) ≤ cost(f')
                        [f^(k) tem custo mínimo entre todos os fluxos viáveis
                         com o mesmo volume total Fₖ — otimalidade parcial]
```

&emsp;Notação do laço:

```
  B  =  ∃ j ∈ D  com  δ^(k)(j) > 0  ∧  ∃ i ∈ S  com  disp^(k)(i) > 0
  C  =  augmentação em (i*,j*): f^(k)(i*,j*) ← f^(k)(i*,j*) + Δₖ;
         δ^(k)(j*) ← δ^(k)(j*) − Δₖ

  { P_SSP(k) }  while B do C  { P_SSP(k) ∧ ¬B }
```

&emsp;As condições S1 e S3 juntas garantem **viabilidade** do fluxo parcial, S1 impõe não-negatividade aresta a aresta e S3 impõe o limite superior de oferta por cluster, o que implica f^(k)(i,j) ≤ σᵢ para cada aresta individualmente. A condição S2 garante consistência das demandas. A condição S4 é o núcleo do SSP: ao augmentar sempre pela aresta de menor custo global disponível, o fluxo acumulado é ótimo para o volume enviado até o momento. A justificativa formal de S4 está na Seção 5.2.

## 4. Prova de Corretude — Network Simplex

&emsp;Provamos que P_NS(k) vale para todo k ≥ 0 e que, ao término, a solução produzida é ótima.

### 4.1 Caso Base — P_NS(0)

&emsp;Antes da primeira iteração, o algoritmo constrói uma **solução básica inicial** por meio de arestas artificiais de custo M ≫ 0, conectadas a uma raiz artificial r:

1. Toda aresta real (i,j) recebe fᵢⱼ = lᵢⱼ (limite inferior).
2. Para cada nó v com balanço residual bᵥ' ≠ 0 (após aplicar os limites inferiores), insere-se uma aresta artificial (r, v) ou (v, r) carregando |bᵥ'| unidades de fluxo.
3. As arestas artificiais formam, junto às reais fixadas, uma árvore geradora T₀ com n−1 arestas, onde n = |V ∪ {r}| é o número total de nós do grafo augmentado (incluindo a raiz artificial r).
4. Os potenciais π⁰ são calculados por DFS em T₀: π⁰_r = 0 e, para cada (i,j) ∈ T₀, define-se πⱼ⁰ = πᵢ⁰ − cᵢⱼ.

&emsp;Verificação de cada condição:

- **(NS1)**: por construção, lᵢⱼ ≤ fᵢⱼ⁰ ≤ uᵢⱼ para toda aresta real; as artificiais operam em [0, ∞).
- **(NS2)**: cada nó v tem balanço satisfeito, a demanda/oferta residual de v é coberta pela aresta artificial incidente.
- **(NS3)**: T₀ tem exatamente n−1 arestas (com n = |V ∪ {r}|) e é conexo por construção, é uma árvore geradora.
- **(NS4)**: para toda (i,j) ∈ T₀, tem-se πⱼ⁰ = πᵢ⁰ − cᵢⱼ por definição do DFS, logo c̄ᵢⱼ = cᵢⱼ − πᵢ⁰ + πⱼ⁰ = cᵢⱼ − πᵢ⁰ + (πᵢ⁰ − cᵢⱼ) = 0.

&emsp;Portanto **P_NS(0) é verdadeiro**. □

### 4.2 Passo Indutivo — P_NS(k−1) ⟹ P_NS(k)

&emsp;**Hipótese de indução**: suponha que P_NS(k−1) vale ao início da iteração k. Mostramos que, após o corpo do laço (pivoteamento), P_NS(k) vale.

&emsp;O corpo do laço C executa:

1. **Seleção**: escolhe (i\*, j\*) ∉ T violando a otimalidade: c̄_{i\*j\*} < 0 se f_{i\*j\*} = l_{i\*j\*}, ou c̄_{i\*j\*} > 0 se f_{i\*j\*} = u_{i\*j\*}.
2. **Ciclo**: inserir (i\*, j\*) em T cria um único ciclo simples C (propriedade de árvore geradora). C é o caminho em T de j\* até i\*, acrescido da aresta (i\*, j\*).
3. **Delta**: δ = min{ uᵢⱼ − fᵢⱼ para arestas de C no sentido de (i\*, j\*) } ∪ { fᵢⱼ − lᵢⱼ para arestas no sentido contrário }.
4. **Atualização**: para cada aresta (i,j) ∈ C, fᵢⱼ ← fᵢⱼ + δ ou fᵢⱼ ← fᵢⱼ − δ conforme orientação. Ao menos uma aresta (i°, j°) atinge seu limite e torna-se a aresta sainte.
5. **Base**: T_k = (T_{k−1} ∪ {(i\*,j\*)}) \ {(i°,j°)}.
6. **Potenciais**: recalcula-se π^(k) por DFS no subtree modificado.

&emsp;Verificação de cada condição após o pivoteamento:

- **(NS1)**: δ é definido como o mínimo das capacidades residuais no ciclo, nenhuma aresta em C viola lᵢⱼ ≤ fᵢⱼ ≤ uᵢⱼ. Arestas fora de C têm fluxo inalterado.
- **(NS2)**: o ajuste de fluxo ao longo de C é uma **circulação**: em cada nó v ∈ C, exatamente dois arcos de C são incidentes (um de entrada e um de saída em relação ao sentido do ciclo), e ambos variam ±δ com sinais opostos — o balanço bᵥ é preservado. Para nós fora de C, o fluxo não muda.
- **(NS3)**: T_k = T_{k−1} ∪ {(i\*,j\*)} \ {(i°,j°)}. A remoção de (i°,j°) divide T_{k−1} em dois componentes; a aresta (i\*,j\*) percorria o ciclo C e conecta exatamente esses dois componentes — os reconecta. Portanto T_k é conexo com n−1 arestas: é árvore geradora.
- **(NS4)**: após a atualização da base, o DFS em T_k redefine π^(k) de modo que, para toda (i,j) ∈ T_k, c̄ᵢⱼ = cᵢⱼ − πᵢ^(k) + πⱼ^(k) = 0 por definição.

&emsp;Logo **P_NS(k) é verdadeiro**. □

### 4.3 Término e Otimalidade

&emsp;**Término**: o algoritmo termina quando ¬B, ou seja, c̄ᵢⱼ ≥ 0 para toda aresta não-básica. Para garantir terminação em tempo finito com dados inteiros: δ > 0 a cada iteração não-degenerada, diminuindo estritamente o custo; em casos degenerados (δ = 0), uma regra anti-ciclagem (e.g., regra de Bland) garante que nenhuma base se repita e, portanto, impede ciclagem. O número de bases viáveis é finito, logo o algoritmo termina. (Ahuja, Magnanti e Orlin, 1993, Cap. 10)

&emsp;**Pós-condição** (P_NS(k) ∧ ¬B):

&emsp;Com P_NS(k) válido e ¬B, verificam-se as **condições de otimalidade por custo reduzido** (Ahuja et al., 1993, Cap. 9):

| Tipo de aresta | Condição de otimalidade |
|---|---|
| (i,j) ∈ T (básica) | c̄ᵢⱼ = 0 — satisfeito por NS4 |
| (i,j) ∉ T com fᵢⱼ = lᵢⱼ | c̄ᵢⱼ ≥ 0 — satisfeito por ¬B |
| (i,j) ∉ T com fᵢⱼ = uᵢⱼ | c̄ᵢⱼ ≤ 0 — satisfeito via aresta reversa no grafo residual |

&emsp;Quando as três condições valem simultaneamente para todas as arestas, não existe nenhuma direção de melhoria de custo viável: qualquer redistribuição de fluxo que respeite as restrições de capacidade necessariamente manteria ou aumentaria o custo total. Essas condições caracterizam a viabilidade primal e dual e satisfazem as condições de complementaridade de folga. Portanto f^(k) é ótimo. □

## 5. Prova de Corretude — SSP

&emsp;Provamos que P_SSP(k) vale para todo k ≥ 0 e que, ao término, o fluxo produzido é ótimo (ou maximamente viável ao mínimo custo quando oferta < demanda).

### 5.1 Caso Base — P_SSP(0)

&emsp;Antes da primeira iteração, f^(0)(i, j) = 0 para toda aresta (i, j) ∈ E e δ^(0)(j) = δ(j) para todo j ∈ D.

- **(S1)**: f^(0)(i, j) = 0 ≥ 0 para toda aresta.
- **(S2)**: δ^(0)(j) = δ(j) ≥ 0 por hipótese (dados de entrada bem formados).
- **(S3)**: Σⱼ f^(0)(i, j) = 0 ≤ σᵢ para todo i ∈ S.
- **(S4)**: o único fluxo viável com volume F₀ = 0 é o fluxo nulo, cujo custo é 0 = cost(f^(0)).

&emsp;Portanto **P_SSP(0) é verdadeiro**. □

### 5.2 Passo Indutivo — P_SSP(k−1) ⟹ P_SSP(k)

&emsp;**Hipótese de indução**: suponha P_SSP(k−1) verdadeiro ao início da iteração k. Sejam f^(k−1) o fluxo corrente, F_{k−1} seu volume, e (i\*, j\*) a aresta de menor custo logístico com disp^(k−1)(i\*) > 0 e δ^(k−1)(j\*) > 0 (escolhida pelo SSP). Seja Δₖ = min(disp^(k−1)(i\*), δ^(k−1)(j\*)) e f^(k) o fluxo obtido com f^(k)(i\*, j\*) ← f^(k−1)(i\*, j\*) + Δₖ.

&emsp;O corpo do laço C executa:

1. **Seleção**: busca global sobre todas as arestas (i,j) com disp^(k−1)(i) > 0 e δ^(k−1)(j) > 0; retorna (i\*, j\*) = argmin cost(i,j).
2. **Augmentação em bloco**: Δₖ = min(disp^(k−1)(i\*), δ^(k−1)(j\*)); envia Δₖ unidades por (i\*, j\*).
3. **Atualização**: f^(k)(i\*, j\*) ← f^(k−1)(i\*, j\*) + Δₖ; δ^(k)(j\*) ← δ^(k−1)(j\*) − Δₖ. As demais variáveis permanecem inalteradas.

&emsp;Verificação de cada condição após a augmentação:

- **(S1)**: para toda aresta (i,j) ≠ (i\*, j\*): f^(k)(i,j) = f^(k−1)(i,j) ≥ 0 por S1 de P_SSP(k−1). Para (i\*, j\*): f^(k)(i\*, j\*) = f^(k−1)(i\*, j\*) + Δₖ ≥ 0, pois Δₖ ≥ 0 e f^(k−1)(i\*, j\*) ≥ 0 por hipótese de indução.
- **(S2)**: para todo j ≠ j\*: δ^(k)(j) = δ^(k−1)(j) ≥ 0 por S2 de P_SSP(k−1). Para j\*: δ^(k)(j\*) = δ^(k−1)(j\*) − Δₖ = δ^(k−1)(j\*) − min(disp^(k−1)(i\*), δ^(k−1)(j\*)) ≥ 0.
- **(S3)**: para todo i ≠ i\*: Σⱼ f^(k)(i,j) = Σⱼ f^(k−1)(i,j) ≤ σᵢ por S3 de P_SSP(k−1). Para i\*: Σⱼ f^(k)(i\*, j) = Σⱼ f^(k−1)(i\*, j) + Δₖ ≤ σ_{i\*}, pois Δₖ ≤ disp^(k−1)(i\*) = σ_{i\*} − Σⱼ f^(k−1)(i\*, j).

&emsp;**Condição S4 — Otimalidade parcial**:

&emsp;Apresentamos dois resultados de suporte e então provamos S4.

&emsp;**Lema 1** (custos escolhidos são não-decrescentes): a sequência cost(i₁\*, j₁\*), cost(i₂\*, j₂\*), …, cost(iₖ\*, jₖ\*) é não-decrescente.

&emsp;*Prova*: na iteração α, (iα\*, jα\*) é a aresta de menor custo entre todas as disponíveis. O conjunto de arestas disponíveis na iteração α+1 é subconjunto do de α: uma aresta é removida da consideração quando disp(i) cai a zero ou δ(j) cai a zero. Como o conjunto só encolhe, o mínimo não pode diminuir: cost(i_{α+1}\*, j_{α+1}\*) ≥ cost(iα\*, jα\*). □

&emsp;**Lema 2** (ausência de ciclos de custo negativo no residual): após qualquer iteração k, o grafo residual G_{f^(k)} não contém ciclo de custo negativo.

&emsp;*Prova*: G = (S ∪ D, E) é bipartido com arestas somente de S para D. No grafo residual G_{f^(k)}, coexistem arcos diretos (i,j) com custo cost(i,j) > 0 e arcos reversos (j,i) com custo −cost(i,j) < 0 para cada aresta com fluxo positivo. Todo ciclo simples em G_{f^(k)} deve alternar arcos diretos e reversos. O ciclo mais curto tem 4 arcos:

```
  Cᵢ  →(direto)→  Uⱼ  →(reverso)→  Cᵢ'  →(direto)→  Uⱼ'  →(reverso)→  Cᵢ
```

cujo custo é: cost(Cᵢ, Uⱼ) − cost(Cᵢ', Uⱼ) + cost(Cᵢ', Uⱼ') − cost(Cᵢ, Uⱼ').

O arco reverso (Uⱼ, Cᵢ') indica que (Cᵢ', Uⱼ) foi augmentado na iteração α. O arco reverso (Uⱼ', Cᵢ) indica que (Cᵢ, Uⱼ') foi augmentado na iteração β.

**Caso α ≤ β**: na iteração α, cost(Cᵢ', Uⱼ) era o mínimo global entre todas as arestas disponíveis. A UP Uⱼ tinha demanda positiva em α porque a própria augmentação α sobre (Cᵢ', Uⱼ) exige δ^(α−1)(j) > 0. O cluster Cᵢ tinha disponibilidade positiva em α: como disp^(k)(i) é não-crescente em k (cada augmentação nunca aumenta a disponibilidade de um cluster) e disp^(β−1)(i) > 0 (pois (Cᵢ, Uⱼ') foi augmentado na iteração β ≥ α), segue que disp^(α−1)(i) ≥ disp^(β−1)(i) > 0. Portanto a aresta (Cᵢ, Uⱼ) estava disponível em α e o greedy escolheu (Cᵢ', Uⱼ) em vez de (Cᵢ, Uⱼ), logo:

```
  cost(Cᵢ', Uⱼ) ≤ cost(Cᵢ, Uⱼ)    →    cost(Cᵢ, Uⱼ) − cost(Cᵢ', Uⱼ) ≥ 0   [I]
```

Na iteração β, cost(Cᵢ, Uⱼ') era o mínimo global entre as disponíveis. O arco direto (Cᵢ', Uⱼ') existe no ciclo residual, logo o cluster Cᵢ' ainda possui disponibilidade em β, ou seja, a aresta (Cᵢ', Uⱼ') estava disponível em β. O greedy escolheu (Cᵢ, Uⱼ') em vez de (Cᵢ', Uⱼ'), logo:

```
  cost(Cᵢ, Uⱼ') ≤ cost(Cᵢ', Uⱼ')  →    cost(Cᵢ', Uⱼ') − cost(Cᵢ, Uⱼ') ≥ 0  [II]
```

Somando [I] e [II]:

```
  custo do ciclo = [cost(Cᵢ,Uⱼ) − cost(Cᵢ',Uⱼ)] + [cost(Cᵢ',Uⱼ') − cost(Cᵢ,Uⱼ')] ≥ 0
```

**Caso β ≤ α**: simétrico, com os papéis de (α, Cᵢ', Uⱼ) e (β, Cᵢ, Uⱼ') trocados. Resultado idêntico: custo ≥ 0.

Para ciclos de comprimento 2r > 4 (r arcos diretos e r reversos), o argumento se estende por indução sobre o número de pares de arestas do ciclo, mantendo a propriedade de custo não-negativo a cada passo da indução em r: cada par (arco direto de custo positivo, arco reverso de custo negativo) contribui com diferença ≥ 0 pelo mesmo raciocínio de mínimo global. Portanto G_{f^(k)} não contém ciclo de custo negativo para nenhum k ≥ 0. □

&emsp;**Prova de S4**: seja f' qualquer fluxo viável com volume Fₖ. Queremos mostrar cost(f^(k)) ≤ cost(f').

Defina h = f' − f^(k) aresta a aresta. Como ambos têm volume total Fₖ, h é uma **circulação** de valor 0 (fluxo líquido nulo em todo nó). Essa circulação pode ser roteada no grafo residual G_{f^(k)}: fluxo positivo h(i,j) > 0 usa o arco direto (i,j) (com custo cost(i,j)), e fluxo negativo h(i,j) < 0 usa o arco reverso (j,i) (com custo −cost(i,j)).

Pelo **Teorema de Decomposição de Fluxo** (Ahuja et al., 1993, Cap. 3), toda circulação em um grafo decompõe-se em ciclos simples com fluxo positivo. Logo h se decompõe em ciclos simples em G_{f^(k)}.

Pelo **Lema 2**, todo ciclo simples em G_{f^(k)} tem custo ≥ 0. Portanto:

```
  cost(f') − cost(f^(k))  =  cost(h)  =  Σ_{ciclos} custo(ciclo) · fluxo(ciclo)  ≥  0
```

Portanto cost(f^(k)) ≤ cost(f') para todo f' viável com volume Fₖ: **S4 é preservada**.

&emsp;Como S1–S4 valem, **P_SSP(k) é verdadeiro**. □

### 5.3 Término e Otimalidade

&emsp;**Término**: em cada iteração, Δₖ ≥ 1 (por integridade de capacidades e demandas). Após a augmentação, ou (a) disp^(k)(i\*) cai a zero, o cluster i\* não tem mais disponibilidade, ou (b) δ^(k)(j\*) cai a zero, a UP j\* está atendida, ou ambos. Em qualquer caso, a aresta (i\*, j\*) não é mais elegível na próxima iteração. Como o conjunto de arestas elegíveis só encolhe e é finito, o laço termina em no máximo |E| iterações.

&emsp;**Pós-condição** (P_SSP(K) ∧ ¬B):

&emsp;O algoritmo termina quando ¬B: não existe j ∈ D com δ^(K)(j) > 0 e cluster i com disp^(K)(i) > 0 ao mesmo tempo. Com P_SSP(K) válido ao término:

- **Se toda a demanda foi satisfeita**: pelo Lema 2, G_{f^(K)} não contém ciclo de custo negativo. Pelo Teorema da Ausência de Ciclos Negativos (Ahuja et al., 1993, Cap. 9), um fluxo é ótimo para o seu valor se e somente se o grafo residual não possui ciclo de custo negativo. Logo f^(K) é ótimo.

- **Se a demanda não foi totalmente satisfeita** (oferta insuficiente ou UPs fora do raio de alcance): pelo invariante S4, o fluxo obtido é o de custo mínimo para o volume máximo viável. As UPs não atendidas são classificadas como [ALERTA] ou [PARCIAL] conforme a demanda residual.

&emsp;Portanto o SSP produz uma **solução ótima** (ou maximalmente viável ao mínimo custo). □

## 6. Conclusão

&emsp;Provamos formalmente, por indução sobre o número de iterações k, que os invariantes de laço de ambos os algoritmos são verdadeiros antes de cada iteração e que, ao término, as condições de otimalidade são satisfeitas:

1. **Network Simplex**: P_NS(k) : solução básica viável em árvore com potenciais duais consistentes, é inicializado por construção com arestas artificiais, preservado pelo pivoteamento (circulação no ciclo + troca de base), e ao término (¬B) implica que todas as condições de otimalidade por custo reduzido estão satisfeitas.

2. **SSP**: P_SSP(k) : viabilidade (S1–S3) e otimalidade parcial (S4), é inicializado pelo fluxo nulo, preservado pela augmentação na aresta de menor custo (S4 provada via dois lemas de suporte: Lema 1 garante custos não-decrescentes; Lema 2 garante ausência de ciclos negativos no residual, com prova separada para os casos α ≤ β e β ≤ α), e ao término (¬B) implica custo mínimo para o fluxo produzido.

## 7. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. **Network Flows: Theory, Algorithms, and Applications**. Prentice Hall, 1993.

CORMEN, T. H. et al. **Introduction to Algorithms**. 3. ed. MIT Press, 2009.

ESTER, M. et al. A density-based algorithm for discovering clusters in large spatial databases with noise. **Proceedings of KDD-96**, 1996.
