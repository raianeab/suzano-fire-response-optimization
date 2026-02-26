# 1. Modelagem Matemática

## 1.1 Contexto do Problema

O problema apresentado pela empresa parceira Suzano foca nas áreas de produção e proteção de madeira da empresa, que sofre com incêndios recorrentes. Diante desse contexto, a empresa parceira enfrenta um desafio na tomada de decisão sobre como alocar recursos para responder a um foco de incêndio florestal. Cada ocorrência pode ser atendida por brigadistas, caminhões e aviões, e não há obrigatoriedade de que somente um rastreador seja responsável pelo combate. A resposta ideal depende das características específicas do foco, como intensidade, localização, acessibilidade e risco de propagação.

Atualmente, a definição de quantos recursos deve atender a um foco de incêndio é realizada de maneira 100% empírica, dependendo exclusivamente da intuição e da experiência acumulada dos operadores para estimar a melhor rota e os recursos necessários. Por isso, o objetivo desta modelagem é substituir essa subjetividade por uma abordagem computacional algorítmica, visando maximizar a eficiência da resposta e o valor do patrimônio preservado. Ao computadorizar o processo, transformamos critérios qualitativos em uma função matemática precisa que processa instantaneamente variáveis complexas — como severidade, valor da madeira, idade do plantio e tempo de deslocamento — para determinar, sem viés humano, a alocação ótima de recursos que garante o melhor resultado operacional possível.

## 1.2 Dados Relevantes

Para a construção deste modelo, foram identificados os seguintes dados fundamentais:

### 1.2.1 Dados para Definição do Caminho (Rastreador → UP)

Esses dados são utilizados para modelar o grafo e compor o custo logístico de cada rota entre um rastreador e uma UP.

- **Coordenadas geográficas (latitude e longitude)** de cada rastreador e de cada UP, usadas para o cálculo automático de distância via fórmula de Haversine;
- **Tempo de deslocamento por recurso**, estimado a partir da distância e da velocidade média de cada modal — brigadistas e caminhões estão sujeitos à malha viária, enquanto aeronaves percorrem a distância em linha reta;
- **Confiabilidade da rota**, índice adimensional entre 0 e 1 que reflete as condições de acesso e status da via.

### 1.2.2 Dados para o Combate ao Foco de Incêndio

Esses dados determinam se um rastreador possui capacidade operacional suficiente para combater o foco identificado.

- **Tipos de recursos disponíveis**: brigadistas ($B$), caminhões ($C$) e aeronaves ($A$), podendo cada categoria conter subtipos distintos — por exemplo, caminhão-pipa e caminhão de apoio logístico, ou avião de combate e helicóptero de monitoramento — cada um com características operacionais e capacidades de supressão específicas;
- **Quantidade de recursos disponíveis**: número de unidades de cada recurso e subtipo no momento da ocorrência, impedindo a alocação de recursos já comprometidos com outros focos;
- **Demanda da UP**: tipo, subtipo e quantidade de recurso exigidos pelo foco de incêndio, relacionados à severidade e às condições operacionais da área.

### 1.2.3 Dados para Priorização do Combate aos Focos de Incêndio

Esses dados são utilizados para definir quais focos devem ser atendidos primeiro quando há múltiplas ocorrências simultâneas. O índice de prioridade de cada UP é composto por três componentes:

- **Severidade do incêndio**: índice qualitativo convertido para escala numérica inteira (ex.: baixo = 1, médio = 2, alto = 3), refletindo a intensidade e o risco de propagação do foco;
- **Valor da madeira ($V_j$)**: valor estimado em reais da madeira presente na área em incêndio da UP, fornecido pelo parceiro como indicador econômico da perda potencial;
- **Idade da área ($A_j$)**: tempo de crescimento do plantio em anos. Áreas próximas ao tempo de colheita concentram o maior valor acumulado de investimento e representam a maior perda potencial — uma área prestes a ser colhida significa anos de investimento prestes a se converter em receita, que desaparecem integralmente se o incêndio não for contido. Quanto maior a idade em relação ao ciclo de colheita previsto, maior a prioridade da UP.

## 1.3 Objetivo da Modelagem

O objetivo desta modelagem é determinar, para cada UP com ocorrência ativa, de quais rastreadores os recursos devem sair e em que quantidade, de forma a maximizar a cobertura das ocorrências priorizando as UPs de maior criticidade, com o menor custo logístico possível.

O modelo traduz o cenário real em um grafo onde as variáveis de prioridade (severidade, valor da madeira e idade da área) competem matematicamente com as variáveis de custo (tempo, distância e confiabilidade da rota), sujeitas às restrições de disponibilidade de recursos em cada rastreador. A solução resultante indica de onde cada recurso deve sair, garantindo o maior retorno possível sobre o investimento no combate e priorizando as áreas onde a intervenção evita as maiores perdas financeiras.

## 1.4 Variáveis de Decisão

A tomada de decisão no problema proposto está relacionada à escolha de quais rastreadores devem atender cada foco de incêndio e à quantidade de recursos a ser alocada por cada origem. Para representar matematicamente essas decisões, foram definidas variáveis de fluxo inteiro que permitem ao modelo selecionar automaticamente as melhores origens e distribuições, considerando as restrições operacionais e os critérios de otimização estabelecidos.

O conjunto de recursos é definido como $R$, onde cada elemento representa um tipo ou subtipo operacional distinto de recurso. Por exemplo, $R$ pode conter brigadistas ($B$), caminhão-pipa ($C_1$), caminhão de apoio ($C_2$), avião de combate ($A_1$) e helicóptero de monitoramento ($A_2$), entre outros subtipos que a empresa parceira venha a definir. A granularidade do conjunto $R$ é configurável e determinada pelos dados operacionais fornecidos pela Suzano.

Para cada recurso $R$, define-se:

$$f_{ij}^R \in \mathbb{Z}_{\geq 0}$$

onde $f_{ij}^R$ representa a quantidade inteira do recurso $R$ enviada do rastreador $i$ para a UP $j$. As variáveis são inteiras e não negativas, pois os recursos operacionais são indivisíveis — não é possível enviar frações de brigadistas, caminhões ou aeronaves. A ativação de uma rota é implícita: uma aresta está ativa quando $f_{ij}^R > 0$.

Define-se também variável de não atendimento para cada UP e recurso:

$$u_j^R \in \mathbb{Z}_{\geq 0}$$

onde $u_j^R$ representa a parcela da demanda do recurso $R$ na UP $j$ que não foi atendida, utilizada para penalizar o não atendimento de UPs críticas na função objetivo.

## 1.5 Modelagem Matemática

A modelagem matemática consolida as variáveis e parâmetros descritos anteriormente em um sistema de equações e inequações. O problema é formulado como um modelo de fluxo em redes com múltiplos critérios, resolvido por algoritmos clássicos de otimização em grafos.

### 1.5.1 Conjuntos e Índices

- $I$: conjunto de rastreadores (origens), indexado por $i$;
- $J$: conjunto de UPs com ocorrência ativa (destinos), indexado por $j$;
- $R$: conjunto de recursos operacionais, onde cada elemento representa um tipo ou subtipo distinto — brigadistas, subtipos de caminhões, subtipos de aeronaves — conforme definido pelos dados operacionais da empresa parceira;
- $E = I \times J$: conjunto de todas as arestas do grafo bipartido, representando as rotas potenciais entre cada rastreador e cada UP.

### 1.5.2 Parâmetros do Modelo

Os parâmetros são dados de entrada fixos, calculados ou coletados externamente antes da execução do solver.

**Parâmetros das arestas**, por par $(i,j)$, $i \in I$, $j \in J$:

| Parâmetro | Tipo | Descrição |
|---|---|---|
| $d_{ij}$ | Real $\geq 0$ | Distância em km entre rastreador $i$ e UP $j$, calculada via Haversine a partir das coordenadas geográficas |
| $t_{ij}^R$ | Real $\geq 0$ | Tempo de deslocamento estimado por recurso $R$ (minutos), variando conforme o modal de cada subtipo |
| $Conf_{ij}$ | Real $\in [0,1]$ | Índice de confiabilidade da rota |
| $Cap_{ij}^R$ | Inteiro $\geq 0$ | Capacidade máxima de fluxo do recurso $R$ na aresta, específica por subtipo |
| $C_{ij}$ | Real $\in [0,1]$ | Custo logístico normalizado agregado da aresta |

**Parâmetros dos rastreadores**, por nó $i \in I$:

| Parâmetro | Tipo | Descrição |
|---|---|---|
| $Disp_i^R$ | Inteiro $\geq 0$ | Quantidade disponível do recurso $R$ no rastreador $i$, por subtipo |

**Parâmetros das UPs**, por nó $j \in J$:

| Parâmetro | Tipo | Descrição |
|---|---|---|
| $Demanda_j^R$ | Inteiro $\geq 0$ | Necessidade operacional do recurso $R$ na UP $j$, especificada por subtipo |
| $S_j$ | Inteiro $> 0$ | Severidade do incêndio em escala ordinal inteira |
| $V_j$ | Inteiro $\geq 0$ | Valor estimado da madeira na área em incêndio (R$) |
| $A_j$ | Inteiro $> 0$ | Idade da área de plantio em anos |
| $P_j$ | Real $\in [0,1]$ | Índice de prioridade agregado normalizado |

**Parâmetros de ponderação**, definidos pelo operador:

| Parâmetro | Tipo | Descrição |
|---|---|---|
| $\alpha,\ \beta,\ \theta$ | Reais $\geq 0$, soma = 1 | Pesos do custo logístico para tempo, distância e confiabilidade |
| $w_S,\ w_V,\ w_A$ | Reais $\geq 0$, soma = 1 | Pesos da prioridade para severidade, valor da madeira e idade |
| $\lambda$ | Real $\in [0,1]$ | Peso relativo entre cobertura e eficiência logística na função objetivo |

### 1.5.3 Custo Logístico Normalizado

O custo logístico $C_{ij}$ agrega três componentes de naturezas distintas — tempo de deslocamento $T_{ij}$ (minutos), distância $D_{ij}$ (km) e confiabilidade da rota $Conf_{ij}$ — normalizados individualmente pelo método min-max antes da agregação:

$$\tilde{X}_{ij} = \frac{X_{ij} - X_{\min}}{X_{\max} - X_{\min}}, \quad X \in \{T, D, Conf\}$$

Caso $X_{\max} = X_{\min}$ — ou seja, todos os valores do componente forem iguais entre as arestas — define-se $\tilde{X}_{ij} = 0$, pois componentes uniformes não carregam informação diferencial entre origens e não devem influenciar a seleção.

$$C_{ij} = \alpha \tilde{T}_{ij} + \beta \tilde{D}_{ij} + \theta \widetilde{Conf}_{ij}$$

com $\alpha + \beta + \theta = 1$, garantindo $C_{ij} \in [0,1]$. $C_{ij}$ orienta a preferência do modelo entre origens candidatas para uma mesma UP.

### 1.5.4 Prioridade das UPs

Cada UP possui um índice de prioridade $P_j \in [0,1]$ composto por três componentes normalizados individualmente:

$$\tilde{S}_j = \frac{S_j - S_{\min}}{S_{\max} - S_{\min}}, \qquad \tilde{V}_j = \frac{V_j - V_{\min}}{V_{\max} - V_{\min}}, \qquad \tilde{A}_j = \frac{A_j - A_{\min}}{A_{\max} - A_{\min}}$$

Caso $Q_{k,\max} = Q_{k,\min}$ para algum componente $k$ — ou seja, todas as UPs ativas apresentarem o mesmo valor naquele critério — define-se $\tilde{Q}_{kj} = 0$, pois o componente não diferencia UPs e não deve influenciar a priorização.

$$P_j = w_S \tilde{S}_j + w_V \tilde{V}_j + w_A \tilde{A}_j$$

com $w_S + w_V + w_A = 1$. A inclusão da idade da área $A_j$ captura o custo de oportunidade do tempo investido no plantio: quanto mais próxima do ciclo de colheita, maior a perda potencial e maior a prioridade da UP.

### 1.5.5 Função Objetivo

A função objetivo equilibra dois critérios conflitantes: (1) minimizar o déficit de atendimento das UPs, ponderado por sua prioridade estratégica, e (2) minimizar o custo logístico das rotas utilizadas.

$$\min\ \lambda \sum_{j \in J} \sum_{R} P_j\, u_j^R \; +\; (1 - \lambda) \sum_{R} \sum_{(i,j) \in E} C_{ij}\, f_{ij}^R$$

onde:

- O primeiro termo penaliza o não atendimento das UPs, ponderado pelo índice de prioridade $P_j$. Quanto maior a prioridade da UP, maior o custo estratégico associado ao déficit de recursos.
- O segundo termo representa o custo logístico total das alocações realizadas, agregando tempo, distância e confiabilidade da rota.

O parâmetro $\lambda \in [0,1]$ controla o trade-off entre cobertura operacional e eficiência logística. Seu valor é uma decisão estratégica dentro do intervalo dos valores que definem o trade-off e serve como critério de decisão sobre o que priorizar. Valores de lambda no contexto do problema será usado para definir até qual certo ponto o custo logístico prevalece sobre a prioridade de atendimento da UP e vice-versa.

O vínculo entre fluxo alocado e não atendimento é dado por:

$$\sum_{i \in I} f_{ij}^R + u_j^R = Demanda_j^R, \quad \forall j \in J,\ \forall R$$

#### 1.5.5.1 Interpretação da Penalização por Recurso

A penalização $P_j \cdot u_j^R$ incide exclusivamente sobre a parcela da demanda não atendida para cada recurso $R$ na UP $j$. O modelo não avalia suficiência operacional do combate ao incêndio, pois a definição da demanda necessária é fornecida externamente pela empresa parceira. Assim, assume-se que a demanda já representa a necessidade operacional estimada para contenção adequada do foco.

Dessa forma, o termo de penalização não representa a continuidade do incêndio, mas sim o custo estratégico de não atender completamente uma UP prioritária sob restrição de recursos disponíveis. Quando a oferta total é insuficiente para atender todas as UPs simultaneamente, o modelo decide matematicamente quais déficits são menos críticos, priorizando aquelas com maior índice $P_j$.

### 1.5.6 Restrições do Sistema

**Limite de oferta por rastreador:**

$$\sum_{j \in J} f_{ij}^R \leq Disp_i^R, \quad \forall i \in I,\ \forall R$$

**Capacidade das arestas:**

$$f_{ij}^R \leq Cap_{ij}^R, \quad \forall (i,j) \in E,\ \forall R$$

**Integralidade e não negatividade:**

$$f_{ij}^R \in \mathbb{Z}_{\geq 0}, \quad u_j^R \in \mathbb{Z}_{\geq 0}$$

## 1.6 Fundamentação Teórica

O modelo proposto pertence à classe dos problemas de Fluxo de Custo Mínimo (Minimum Cost Flow), uma categoria clássica da Pesquisa Operacional voltada à alocação ótima de recursos em redes com capacidades e custos associados às arestas. A formulação adotada baseia-se na estrutura apresentada em Ahuja, Magnanti e Orlin (1993), que demonstra que problemas de alocação com oferta, demanda, capacidade e custo podem ser representados como redes direcionadas e resolvidos por algoritmos especializados como o Successive Shortest Paths (SSP) e o Network Simplex.

Além disso, pelo Teorema da Integralidade de Fluxo, quando capacidades e demandas são inteiras — como no presente modelo — a solução ótima do problema relaxado linearmente é naturalmente inteira, garantindo viabilidade operacional sem necessidade de variáveis binárias adicionais.


# 2. Representação em Grafos

A teoria dos grafos fornece a estrutura visual para a aplicação deste modelo. A rede é representada por um grafo bipartido direcionado $G = (V, E)$, onde os nós à esquerda são rastreadores (oferta) e os nós à direita são UPs (demanda). As arestas correspondem a todas as rotas potenciais entre rastreadores e UPs, carregando custo logístico $C_{ij}$ e capacidade $Cap_{ij}^R$. Uma aresta está ativa quando $f_{ij}^R > 0$.

## 2.1 Vértices (V)

- **Nós de origem (rastreadores):** cada nó carrega a disponibilidade $Disp_i^R$ por tipo e subtipo de recurso;
- **Nós de destino (UPs):** cada nó carrega a demanda $Demanda_j^R$ e o índice de prioridade $P_j$, composto por severidade, valor da madeira e idade da área.

## 2.2 Arestas ($E$)

Cada aresta $(i,j) \in E$ representa uma rota potencial entre o rastreador $i$ e a UP $j$. A aresta carrega o custo logístico normalizado $C_{ij}$, que orienta a preferência entre origens candidatas, e a capacidade $Cap_{ij}^R$, que limita o fluxo máximo dedicável por aquela rota para o recurso $R$. A aresta está ativa quando $f_{ij}^R > 0$.

<br>
<div align="center">
<sub>Figura 1 - Grafo estrutura problema</sub>
<img src="assets/img1ModelagemMat.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>


# 3. Solução Factível no Grafo

Considerando os pesos de distância, tempo estimado e parâmetros de priorização, uma solução viável pode ser representada pelo fluxo de envio de recursos dos rastreadores para as UPs. Neste cenário, assume-se que os rastreadores possuem disponibilidade limitada e que cada UP necessita de atendimento conforme seu nível de prioridade $P_j$.

## 3.1 Fluxo Proposto

- Rastreador 1 envia 2 caminhões para UP 1;
- Rastreador 1 envia 1 caminhão para UP 3;
- Rastreador 2 envia 3 caminhões para UP 2;
- Rastreador 2 envia 2 caminhões para UP 4.

<br>
<div align="center">
<sub>Figura 2 - Representação Instância</sub>
<img src="assets/img1ModelagemMat.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>


## 3.2 Representação Matemática

Seja $f_{ij}^C$ a quantidade de caminhões enviados do rastreador $i$ para a UP $j$. A solução factível é representada por:

$$f_{11}^C = 2, \quad f_{13}^C = 1, \quad f_{22}^C = 3, \quad f_{24}^C = 2$$

onde $f_{11}^C = 2$ indica que o rastreador 1 envia dois caminhões para a UP 1, $f_{13}^C = 1$ indica envio de um caminhão do rastreador 1 para a UP 3, $f_{22}^C = 3$ indica três caminhões do rastreador 2 para a UP 2 e $f_{24}^C = 2$ indica dois caminhões do rastreador 2 para a UP 4.

Essa alocação representa um fluxo viável no grafo, respeitando os limites de oferta de cada rastreador, as capacidades das arestas e a demanda de cada UP. A solução cumpre o objetivo central da modelagem: determinar de onde os recursos saem, priorizando as áreas de maior criticidade com o menor custo logístico.


# 4. Algoritmos Propostos

## 4.1 Algoritmo 1 — Min-Cost Flow (SSP)

O Min-Cost Flow é um problema clássico de otimização em redes que distribui fluxo entre origens e destinos ao menor custo total, respeitando capacidades e demandas. O SSP (Successive Shortest Paths) resolve o problema enviando fluxo iterativamente pelo caminho de menor custo no grafo residual. Para que o SSP resolva exatamente o mesmo problema da função objetivo da Seção 1.5, o não atendimento $u_j^R$ é modelado por arestas de penalização com custo proporcional a $P_j$, permitindo que o algoritmo minimize simultaneamente custo logístico e déficit ponderado.

Uma alternativa operacional é ordenar as UPs por prioridade e executar o SSP sequencialmente para cada UP. Essa versão é uma heurística: privilegia UPs críticas, mas pode gerar soluções subótimas quando comparada à função objetivo global.

**Estratégia de execução (SSP com penalização explícita):**

1. Construir o grafo bipartido completo $G = (V, E)$ com todos os pares rastreador–UP, calculando $C_{ij}$ e $Cap_{ij}^R$ para cada aresta;
2. Representar o não atendimento por arestas de penalização com custo proporcional a $P_j$, compatíveis com $u_j^R$;
3. Executar o SSP no grafo residual até satisfazer toda a demanda possível ou esgotar a oferta disponível;
4. Obter o fluxo ótimo e os déficits $u_j^R$ resultantes.

<br>
<div align="center">
<sub>Figura 3 - Algoritmo 1</sub>
<img src="assets/img3Algoritmo1.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

**Vantagens:**

- Complexidade polinomial — o SSP opera em $O(V \cdot E \cdot \log V)$ no caso médio, viabilizando uso em tempo real mesmo para instâncias grandes;
- Estrutura diretamente compatível com o grafo bipartido do modelo;
- Pelo teorema da integralidade de fluxo, quando capacidades e demandas são inteiras — como no presente modelo — o SSP produz naturalmente soluções inteiras;
- Permite incorporar o déficit ponderado por $P_j$ como custo explícito, refletindo a mesma função objetivo do modelo.

**Desvantagens:**

- A variante com ordenação por prioridade é heurística e não garante ótimo global;
- Requer modelagem explícita das arestas de penalização para representar $u_j^R$.

## 4.2 Algoritmo 2 — Network Simplex

O Network Simplex é uma especialização do Método Simplex da Programação Linear, originalmente proposta por Dantzig, adaptada especificamente para problemas de Fluxo de Custo Mínimo em redes. Diferentemente do Simplex tradicional — que opera sobre tableaux algébricos gerais — o Network Simplex explora explicitamente a estrutura do grafo, operando sobre árvores geradoras que representam soluções básicas viáveis do problema de fluxo.

No contexto deste modelo, a formulação matemática apresentada na Seção 1.5 já constitui um problema de Programação Linear com variáveis inteiras. O Network Simplex resolve diretamente essa formulação, utilizando a estrutura do grafo bipartido completo $G = (V, E)$ e garantindo a minimização global da função objetivo que inclui o custo logístico e a penalização por não atendimento.

A cada iteração, o algoritmo identifica uma aresta fora da árvore geradora atual que viola as condições de otimalidade (isto é, possui custo reduzido negativo). Essa aresta torna-se candidata a entrar na base. A inserção dessa aresta forma um ciclo na árvore, ao longo do qual o fluxo é redistribuído até que uma das arestas do ciclo atinja sua capacidade limite, tornando-se a aresta de saída. O processo continua até que nenhuma aresta fora da árvore viole as condições de otimalidade, caracterizando a solução ótima global.

**Estratégia de execução:**

1. Construir o grafo bipartido completo $G = (V, E)$ com todos os pares rastreador–UP, calculando $C_{ij}$ e $Cap_{ij}^R$ para cada aresta;
2. Adicionar nó artificial de supersource conectado a todos os rastreadores com custo zero e capacidade $Disp_i^R$, e nó artificial de supersink conectado a todas as UPs com custo zero e capacidade $Demanda_j^R$, transformando o problema em um fluxo com fonte e sorvedouro únicos;
3. Inicializar uma árvore geradora viável que satisfaça as restrições de oferta e demanda;
4. Calcular os potenciais dos nós e os custos reduzidos das arestas fora da árvore;
5. Selecionar uma aresta com custo reduzido negativo (aresta de entrada);
6. Determinar o ciclo fundamental formado na árvore e identificar a aresta de saída (limitante);
7. Atualizar os fluxos ao longo do ciclo e substituir a aresta de saída pela aresta de entrada;
8. Repetir o processo até que todos os custos reduzidos sejam não negativos.

<br>
<div align="center">
<sub>Figura 4 - Algoritmo 2</sub>
<img src="assets/img4Algoritmo2.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

**Vantagens:**

- Especialização eficiente do método Simplex para problemas de rede;
- Garantia de solução globalmente ótima;
- Explora a estrutura do grafo, reduzindo significativamente o custo computacional em comparação ao Simplex geral;
- Pelo teorema da integralidade de fluxo, quando capacidades e demandas são inteiras — como no presente modelo — produz soluções naturalmente inteiras;
- Implementado em bibliotecas consolidadas como LEMON e OR-Tools.

**Desvantagens:**

- Maior complexidade conceitual na implementação manual;
- Sensível à escolha da regra de seleção da aresta de entrada (pode ocorrer degeneração);
- Exige estrutura explícita de grafo, não sendo aplicável diretamente a problemas lineares sem estrutura de rede.

## 4.3 Comparação das Abordagens

| Critério | Min-Cost Flow (SSP) | Network Simplex |
|---|---|---|
| Natureza das variáveis | Inteiras (pelo teorema da integralidade de fluxo) | Inteiras (pelo teorema da integralidade de fluxo) |
| Estratégia de resolução | SSP no grafo residual com penalização $P_j$ | Pivô sobre árvore geradora |
| Tratamento de recursos insuficientes | Déficit $u_j^R$ com custo explícito | Déficit $u_j^R$ com custo explícito |
| Penalização de não atendimento | Via custo na função objetivo ($\lambda$ e $P_j$) | Via custo na função objetivo ($\lambda$ e $P_j$) |
| Garantia de ótimo global | Sim, quando modelado com penalização explícita | Sim |
| Complexidade | Polinomial $O(V \cdot E \cdot \log V)$ | Polinomial $O(V \cdot E \cdot \log V \cdot \log(VC))$ |
| Escalabilidade | Alta | Alta |
| Adequação operacional em tempo real | Alta | Alta |

## 4.4 Síntese Metodológica

As duas abordagens operam sobre a mesma estrutura matemática — o grafo bipartido completo $G = (V, E)$ com os mesmos parâmetros de entrada e as mesmas definições de custo e penalização. O Min-Cost Flow com SSP resolve o problema de forma iterativa no grafo residual, enquanto o Network Simplex resolve a formulação completa por pivoteamento em árvore geradora. A escolha entre eles não altera a modelagem do problema, apenas a estratégia de resolução e a eficiência computacional.


# Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.