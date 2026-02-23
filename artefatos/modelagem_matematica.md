# Modelagem Matemática e Representação em Grafos

&emsp; Este documento detalha a modelagem matemática do problema abordado no projeto, bem como sua representação visual através da teoria dos grafos.

## 1. Modelagem Matemática

### 1.1 Contexto do Problema

&emsp; O problema apresentado pela empresa parceira Suzano foca nas áreas de produção e proteção de madeira da empresa, que sofre com incêndios recorrentes. Diante desse contexto, a empresa parceira enfrenta um desafio na tomada de decisão sobre como alocar recursos para responder a um foco de incêndio florestal. Cada ocorrência pode ser atendida por brigadistas, caminhões e aviões, e não há obrigatoriedade de que somente um rastreador seja responsável pelo combate. A resposta ideal depende das características específicas do foco, como intensidade, localização, acessibilidade e risco de propagação.

&emsp; Atualmente, a definição de quantos recursos deve atender a um foco de incêndio é realizada de maneira 100% empírica, dependendo exclusivamente da intuição e da experiência acumulada dos operadores para estimar a melhor rota e os recursos necessários. Por isso, o objetivo desta modelagem é substituir essa subjetividade por uma abordagem computacional algorítmica, visando maximizar a eficiência da resposta e o valor do patrimônio preservado. Ao computadorizar o processo, transformamos critérios qualitativos em uma função matemática precisa que processa instantaneamente variáveis complexas — como severidade, valor da madeira, idade do plantio e tempo de deslocamento — para determinar, sem viés humano, a alocação ótima de recursos que garante o melhor resultado operacional possível.

### 1.2 Dados Relevantes

&emsp; Para a construção deste modelo, foram identificados os seguintes dados fundamentais:

**1.2.1 Dados para Definição do Caminho Mais Rápido (Rastreador → UP)**

&emsp; Esses dados são utilizados para modelar o grafo e calcular o menor caminho entre um rastreador e uma UP onde ocorre o foco de incêndio. A distância entre rastreador e UP é calculada internamente pelo modelo a partir das coordenadas geográficas (latitude e longitude) de cada base e de cada UP, fornecidas como entrada, por meio da fórmula de Haversine. O tempo de deslocamento é estimado por tipo de recurso, pois cada modal opera com velocidade média distinta — brigadistas e caminhões estão sujeitos à malha viária, enquanto aeronaves percorrem a distância em linha reta com velocidade consideravelmente superior.

- **Coordenadas geográficas (latitude e longitude)** de cada rastreador e de cada UP, usadas para o cálculo automático de distância;
- **Tempo de deslocamento por recurso**, estimado a partir da distância e da velocidade média de cada modal;
- **Confiabilidade da rota**, índice adimensional entre 0 e 1 que reflete as condições de acesso, atualização das informações viárias e status da rota.

**1.2.2 Dados para o Combate ao Foco de Incêndio**

&emsp; Esses dados determinam se um rastreador possui capacidade operacional suficiente para combater o foco identificado.

- **Tipos de recursos disponíveis**: brigadistas ($B$), caminhões ($C$) e aeronaves ($A$) existentes em cada rastreador;
- **Quantidade de recursos disponíveis**: número de unidades de cada recurso no momento da ocorrência, impedindo a alocação de recursos já comprometidos com outros focos;
- **Demanda da UP**: tipo e quantidade de recurso exigidos pelo foco de incêndio, relacionados à severidade e às condições operacionais da área.

**1.2.3 Dados para Priorização do Combate aos Focos de Incêndio**

&emsp; Esses dados são utilizados para definir quais focos devem ser atendidos primeiro quando há múltiplas ocorrências simultâneas. O índice de prioridade de cada UP é composto por três componentes:

- **Severidade do incêndio**: índice qualitativo convertido para escala numérica inteira (ex.: baixo = 1, médio = 2, alto = 3), refletindo a intensidade e o risco de propagação do foco;
- **Valor da madeira ($V_j$)**: valor estimado em reais da madeira presente na área em incêndio da UP, fornecido pelo parceiro como indicador econômico da perda potencial;
- **Idade da área ($A_j$)**: tempo de crescimento do plantio em anos. Áreas próximas ao tempo de colheita concentram o maior valor acumulado de investimento e representam a maior perda potencial — uma área prestes a ser colhida significa anos de investimento prestes a se converter em receita, que desaparecem integralmente se o incêndio não for contido. Quanto maior a idade em relação ao ciclo de colheita previsto, maior a prioridade da UP.

### 1.3 Objetivo da Modelagem

&emsp; O objetivo desta modelagem é determinar, para cada UP com ocorrência ativa, de quais rastreadores os recursos devem sair e em que quantidade, de forma a maximizar a cobertura das ocorrências priorizando as UPs de maior criticidade, com o menor custo logístico possível entre as origens elegíveis. O modelo traduz o cenário real em um grafo onde as variáveis de prioridade (severidade, valor da madeira e idade da área) competem matematicamente com as variáveis de custo (tempo, distância e confiabilidade da rota), sujeitas às restrições de disponibilidade de recursos em cada rastreador e de elegibilidade espacial das rotas. A solução resultante indica de onde cada recurso deve sair, garantindo o maior retorno possível sobre o investimento no combate e priorizando as áreas onde a intervenção evita as maiores perdas financeiras.

### 1.4 Variáveis de Decisão

&emsp; A tomada de decisão no problema proposto está relacionada à escolha de quais rastreadores devem atender cada foco de incêndio e à quantidade de recursos a ser alocada por cada origem. Para representar matematicamente essas decisões, foram definidas variáveis de fluxo inteiro que permitem ao modelo selecionar automaticamente as melhores origens e distribuições, considerando as restrições operacionais e os critérios de otimização estabelecidos.

&emsp; Para cada recurso $R \in \{B, C, A\}$, representando brigadistas, caminhões e aeronaves, define-se:

$$f_{ij}^R \in \mathbb{Z}_{\geq 0}$$

&emsp; onde $f_{ij}^R$ representa a quantidade inteira do recurso $R$ enviada do rastreador $i$ para a UP $j$. As variáveis são inteiras e não negativas, pois os recursos operacionais são indivisíveis — não é possível enviar frações de brigadistas, caminhões ou aeronaves. Não há variáveis binárias no modelo: a decisão de ativar ou não uma rota é determinada implicitamente pelo próprio fluxo, uma aresta está ativa quando $f_{ij}^R > 0$.

&emsp; Define-se também variável de não atendimento para cada UP e recurso:

$$u_j^R \in \mathbb{Z}_{\geq 0}$$

&emsp; onde $u_j^R$ representa a parcela da demanda do recurso $R$ na UP $j$ que não foi atendida, utilizada para penalizar o não atendimento de UPs críticas na função objetivo.

### 1.5 Modelagem Matemática

&emsp; A modelagem matemática consolida as variáveis e parâmetros descritos anteriormente em um sistema de equações e inequações. O problema é formulado como um modelo de Programação Linear Inteira (ILP — Integer Linear Programming), focado na otimização de fluxo em redes com múltiplos critérios.

**1.5.1 Conjuntos e Índices**

- $I$: conjunto de rastreadores (origens), indexado por $i$;
- $J$: conjunto de UPs com ocorrência ativa (destinos), indexado por $j$;
- $R \in \{B, C, A\}$: conjunto de recursos (brigadistas, caminhões, aeronaves).

**1.5.2 Definição das Arestas Elegíveis**

&emsp; Nem todo par rastreador–UP constitui uma rota válida. O conjunto de arestas elegíveis é construído antes da otimização com base em limiares espaciais por recurso:

$$E^R = \{(i,j) \mid i \in I,\ j \in J,\ d_{ij} \leq d_{\max}^R,\ t_{ij}^R \leq t_{\max}^R\}$$

&emsp; A distância $d_{ij}$ é calculada automaticamente a partir das coordenadas geográficas pelo modelo, por meio da fórmula de Haversine:

$$d_{ij} = 2r \arcsin\!\left(\sqrt{\sin^2\!\left(\frac{\phi_j - \phi_i}{2}\right) + \cos(\phi_i)\cos(\phi_j)\sin^2\!\left(\frac{\lambda_j - \lambda_i}{2}\right)}\right)$$

&emsp; onde $\phi$ e $\lambda$ são latitude e longitude em radianos e $r = 6371$ km. Os limiares $d_{\max}^R$ e $t_{\max}^R$ são parâmetros operacionais a serem validados com o parceiro, podendo variar por tipo de recurso. Pares que não satisfazem os limiares são descartados antes da otimização.

**1.5.3 Parâmetros do Modelo**

&emsp; Os parâmetros são dados de entrada fixos, calculados ou coletados externamente antes da execução do solver.

Parâmetros de localização:

| Parâmetro | Tipo | Descrição |
|---|---|---|
| $\phi_i,\ \phi_j$ | Real | Latitude em graus decimais do rastreador $i$ e da UP $j$ |
| $\lambda_i,\ \lambda_j$ | Real | Longitude em graus decimais do rastreador $i$ e da UP $j$ |

Parâmetros das arestas, por par elegível $(i,j) \in E^R$:

| Parâmetro | Tipo | Descrição |
|---|---|---|
| $d_{ij}$ | Real $\geq 0$ | Distância em km calculada via Haversine |
| $t_{ij}^R$ | Real $\geq 0$ | Tempo de deslocamento estimado por recurso $R$ (minutos) |
| $Conf_{ij}$ | Real $\in [0,1]$ | Índice de confiabilidade da rota |
| $Cap_{ij}^R$ | Inteiro $\geq 0$ | Capacidade máxima de fluxo do recurso $R$ na aresta |
| $C_{ij}$ | Real $\in [0,1]$ | Custo logístico normalizado agregado da aresta |

Parâmetros dos rastreadores, por nó $i \in I$:

| Parâmetro | Tipo | Descrição |
|---|---|---|
| $Disp_i^R$ | Inteiro $\geq 0$ | Quantidade disponível do recurso $R$ no rastreador $i$ |

Parâmetros das UPs, por nó $j \in J$:

| Parâmetro | Tipo | Descrição |
|---|---|---|
| $Demanda_j^R$ | Inteiro $\geq 0$ | Necessidade operacional do recurso $R$ na UP $j$ |
| $S_j$ | Inteiro $> 0$ | Severidade do incêndio em escala ordinal inteira |
| $V_j$ | Inteiro $\geq 0$ | Valor estimado da madeira na área em incêndio (R\$) |
| $A_j$ | Inteiro $> 0$ | Idade da área de plantio em anos |
| $P_j$ | Real $\in [0,1]$ | Índice de prioridade agregado normalizado |

Parâmetros de ponderação, definidos pelo operador:

| Parâmetro | Tipo | Descrição |
|---|---|---|
| $\alpha,\ \beta,\ \theta$ | Reais $\geq 0$, soma = 1 | Pesos do custo logístico para tempo, distância e confiabilidade |
| $w_S,\ w_V,\ w_A$ | Reais $\geq 0$, soma = 1 | Pesos da prioridade para severidade, valor da madeira e idade |
| $\lambda$ | Real $\in [0,1]$ | Peso relativo entre cobertura e eficiência logística na função objetivo |
| $d_{\max}^R$ | Real $> 0$ | Limiar máximo de distância por recurso $R$ para elegibilidade |
| $t_{\max}^R$ | Real $> 0$ | Limiar máximo de tempo por recurso $R$ para elegibilidade |

**1.5.4 Custo Logístico Normalizado**

&emsp; O custo logístico $C_{ij}$ agrega três componentes de naturezas distintas — tempo de deslocamento $T_{ij}$ (minutos), distância $D_{ij}$ (km) e confiabilidade da rota $Conf_{ij}$ — normalizados individualmente pelo método min-max antes da agregação:

$$\tilde{X}_{ij} = \frac{X_{ij} - X_{\min}}{X_{\max} - X_{\min}}, \quad X \in \{T, D, Conf\}$$

&emsp; Caso $X_{\max} = X_{\min}$ — ou seja, todos os valores do componente forem iguais entre as arestas elegíveis — define-se $\tilde{X}_{ij} = 0$, pois componentes uniformes não carregam informação diferencial entre origens e não devem influenciar a seleção.

$$C_{ij} = \alpha \tilde{T}_{ij} + \beta \tilde{D}_{ij} + \theta \widetilde{Conf}_{ij}$$

&emsp; com $\alpha + \beta + \theta = 1$, garantindo $C_{ij} \in [0,1]$. $C_{ij}$ não define elegibilidade — apenas orienta a preferência entre origens igualmente viáveis para uma mesma UP.

**1.5.5 Prioridade das UPs**

&emsp; Cada UP possui um índice de prioridade $P_j \in [0,1]$ composto por três componentes normalizados individualmente:

$$\tilde{S}_j = \frac{S_j - S_{\min}}{S_{\max} - S_{\min}}, \qquad \tilde{V}_j = \frac{V_j - V_{\min}}{V_{\max} - V_{\min}}, \qquad \tilde{A}_j = \frac{A_j - A_{\min}}{A_{\max} - A_{\min}}$$

&emsp; Caso $Q_{k,\max} = Q_{k,\min}$ para algum componente $k$ — ou seja, todas as UPs ativas apresentarem o mesmo valor naquele critério — define-se $\tilde{Q}_{kj} = 0$, pois o componente não diferencia UPs e não deve influenciar a priorização.

$$P_j = w_S \tilde{S}_j + w_V \tilde{V}_j + w_A \tilde{A}_j$$

&emsp; com $w_S + w_V + w_A = 1$. A inclusão da idade da área $A_j$ captura o custo de oportunidade do tempo investido no plantio: quanto mais próxima do ciclo de colheita, maior a perda potencial e maior a prioridade da UP.

**1.5.6 Função Objetivo**

&emsp; A função objetivo minimiza o não atendimento ponderado pela prioridade das UPs, com o custo logístico atuando como critério de eficiência entre origens igualmente viáveis:

$$\min\ \lambda \sum_{j \in J} \sum_{R} P_j\, u_j^R + (1 - \lambda) \sum_{R} \sum_{(i,j) \in E^R} C_{ij}\, f_{ij}^R$$

&emsp; onde $\lambda \in [0,1]$ controla o peso relativo entre cobertura e eficiência logística. O vínculo entre fluxo alocado e não atendimento é:

$$\sum_{i \in I} f_{ij}^R + u_j^R = Demanda_j^R, \quad \forall j \in J,\ \forall R$$

**1.5.6.1 Nota sobre Penalização por Recurso**

&emsp; A penalização $P_j \cdot u_j^R$ incide por recurso não atendido, não por UP não atendida como um todo. Isso significa que uma UP que recebe caminhões mas não recebe aeronaves gera penalização apenas pelo déficit de aeronaves, ponderado por $P_j$. Operacionalmente, dependendo do tipo de incêndio, uma UP parcialmente atendida pode continuar queimando de forma semelhante a uma UP sem nenhum recurso. Essa limitação é inerente à formulação por recurso e pode ser refinada futuramente com uma variável binária de cobertura por UP, ao custo de converter o modelo de ILP para MILP.

**1.5.7 Restrições do Sistema**

&emsp; Limite de oferta por rastreador:

$$\sum_{j \in J} f_{ij}^R \leq Disp_i^R, \quad \forall i \in I,\ \forall R$$

&emsp; Capacidade das arestas:

$$f_{ij}^R \leq Cap_{ij}^R, \quad \forall (i,j) \in E^R,\ \forall R$$

&emsp; Integralidade e não negatividade:

$$f_{ij}^R \in \mathbb{Z}_{\geq 0}, \quad u_j^R \in \mathbb{Z}_{\geq 0}$$

## 2. Representação em Grafos

&emsp; A teoria dos grafos fornece a estrutura visual para a aplicação deste modelo. A rede é representada por um grafo bipartido direcionado $G = (V, E^R)$, onde os nós à esquerda são rastreadores (oferta) e os nós à direita são UPs (demanda). As arestas correspondem exclusivamente às rotas elegíveis — pares origem-destino que satisfazem os limiares espaciais $d_{\max}^R$ e $t_{\max}^R$ — carregando custo logístico $C_{ij}$ e capacidade $Cap_{ij}^R$.

<!-- IMAGEM: Grafo bipartido direcionado com nós de rastreadores à esquerda (I) e nós de UPs à direita (J). Mostrar apenas as arestas elegíveis. Indicar com tracejado ou ausência os pares descartados pelo filtro espacial. Anotar d_ij e t_ij^R em pelo menos uma aresta como exemplo do filtro. -->

### 2.1 Vértices (V)

- **Nós de origem (rastreadores):** cada nó carrega a disponibilidade $Disp_i^R$ por tipo de recurso;
- **Nós de destino (UPs):** cada nó carrega a demanda $Demanda_j^R$ e o índice de prioridade $P_j$, composto por severidade, valor da madeira e idade da área.

### 2.2 Arestas ($E^R$)

&emsp; Cada aresta $(i,j) \in E^R$ representa uma rota elegível entre o rastreador $i$ e a UP $j$ para o recurso $R$. A aresta carrega o custo logístico normalizado $C_{ij}$ — que orienta a preferência entre origens candidatas — e a capacidade $Cap_{ij}^R$ — que limita o fluxo máximo dedicável por aquela rota. A ativação da aresta é implícita: ela está ativa quando $f_{ij}^R > 0$.

<!-- IMAGEM: Grafo bipartido completo com 3 rastreadores à esquerda e 4 UPs à direita. Anotar C_ij e Cap_ij^R em cada aresta. Indicar Disp_i^R nos nós de oferta e Demanda_j^R e P_j nos nós de demanda. Mostrar apenas arestas elegíveis, com algumas ausentes para ilustrar o efeito do filtro espacial. -->

## 3. Solução Factível no Grafo

&emsp; Considerando os pesos de distância, tempo estimado e parâmetros de priorização, uma solução viável pode ser representada pelo fluxo de envio de recursos dos rastreadores para as UPs. Neste cenário, assume-se que os rastreadores possuem disponibilidade limitada e que cada UP necessita de atendimento conforme seu nível de prioridade $P_j$.

### 3.1 Fluxo Proposto

- Rastreador 1 envia 2 caminhões para UP 1;
- Rastreador 1 envia 1 caminhão para UP 3;
- Rastreador 2 envia 3 caminhões para UP 2;
- Rastreador 2 envia 2 caminhões para UP 4.

<!-- IMAGEM: Instância simplificada com 2 rastreadores (I1, I2) à esquerda e 4 UPs (J1, J2, J3, J4) à direita. Indicar com seta espessa ou cor diferente o fluxo ativo (f_ij^R > 0) conforme a solução proposta. Anotar o valor de f_ij^R em cada aresta ativa e o valor de P_j em cada nó de UP, destacando visualmente a UP de maior prioridade. -->

### 3.2 Representação Matemática

&emsp; Seja $f_{ij}^C$ a quantidade de caminhões enviados do rastreador $i$ para a UP $j$. A solução factível é representada por:

$$f_{11}^C = 2, \quad f_{13}^C = 1, \quad f_{22}^C = 3, \quad f_{24}^C = 2$$

&emsp; onde $f_{11}^C = 2$ indica que o rastreador 1 envia dois caminhões para a UP 1, $f_{13}^C = 1$ indica envio de um caminhão do rastreador 1 para a UP 3, $f_{22}^C = 3$ indica três caminhões do rastreador 2 para a UP 2 e $f_{24}^C = 2$ indica dois caminhões do rastreador 2 para a UP 4.

&emsp; Essa alocação representa um fluxo viável no grafo, respeitando os limites de oferta de cada rastreador, as capacidades das arestas e a demanda de cada UP. A solução cumpre o objetivo central da modelagem: determinar de onde os recursos saem, priorizando as áreas de maior criticidade com o menor custo logístico entre as origens elegíveis.

## 4. Algoritmos Propostos

### 4.1 Algoritmo 1 — Programação Linear Inteira (ILP)

&emsp; O problema de fluxo inteiro em rede é formulado como um ILP puro — todas as variáveis de decisão $f_{ij}^R$ e $u_j^R$ são inteiras não negativas, sem variáveis contínuas ou binárias. A elegibilidade das rotas já foi resolvida na construção de $E^R$, de modo que o solver recebe apenas as arestas viáveis e decide exclusivamente os valores de fluxo. A ativação de uma rota é implícita: a aresta $(i,j)$ está ativa quando $f_{ij}^R > 0$.

**Estratégia de execução:**

1. Construir o grafo $G = (V, E^R)$ a partir do filtro espacial de elegibilidade, eliminando todos os pares $(i,j)$ que não satisfazem $d_{ij} \leq d_{\max}^R$ e $t_{ij}^R \leq t_{\max}^R$;
2. Calcular os parâmetros de prioridade $P_j$ e custo logístico $C_{ij}$ para todos os nós e arestas elegíveis;
3. Formular o problema ILP com a função objetivo, as restrições de oferta, capacidade e o vínculo de não atendimento;
4. Submeter ao solver, que explora o espaço de soluções inteiras por meio de branch-and-bound — particionando o problema em subproblemas e descartando regiões não promissoras por meio de relaxações lineares;
5. O solver retorna os valores de $f_{ij}^R$ para cada par elegível e recurso, bem como $u_j^R$ para cada UP com demanda não atendida;
6. A solução é globalmente ótima: nenhuma outra alocação inteira produz valor menor da função objetivo.

**Vantagens:**

- Garante solução globalmente ótima dentre todas as alocações inteiras viáveis;
- Incorpora penalização explícita e ponderada por prioridade — o solver equilibra automaticamente cobertura e eficiência logística conforme $\lambda$;
- Quando os recursos são insuficientes para atender todas as UPs, o modelo aloca o que há disponível priorizando as UPs de maior $P_j$, registrando o déficit em $u_j^R$;
- Flexível: novas restrições operacionais (ex.: UPs de alta prioridade com atendimento obrigatório) podem ser adicionadas sem alterar a estrutura do grafo;
- Não requer variáveis binárias adicionais — a formulação é mais enxuta que o modelo original.

**Desvantagens:**

- A integralidade das variáveis torna o problema NP-difícil no caso geral — o branch-and-bound pode explorar um número exponencial de subproblemas em instâncias grandes;
- O tempo de resolução cresce com o número de rastreadores, UPs e recursos, podendo inviabilizar uso em tempo real para instâncias com muitas ocorrências simultâneas;
- A qualidade da solução depende do solver utilizado e do tempo de execução permitido — solvers como CBC (open source), Gurobi ou CPLEX produzem resultados diferentes em termos de velocidade.

### 4.2 Algoritmo 2 — Fluxo de Custo Mínimo com Prioridade (Min-Cost Flow)

&emsp; O algoritmo de fluxo de custo mínimo — na variante SSP (Successive Shortest Paths) — encontra a distribuição de fluxo que minimiza o custo total respeitando capacidades e balanços de oferta e demanda. O SSP opera enviando fluxo iterativamente pelo caminho de menor custo no grafo residual até esgotar a demanda ou a oferta disponível. Neste modelo, ele é adaptado para incorporar a prioridade das UPs por meio de ordenação estratégica do processamento: as UPs são atendidas em ordem decrescente de $P_j$, garantindo que os recursos disponíveis sejam direcionados prioritariamente às ocorrências mais críticas antes das demais.

**Estratégia de execução:**

1. Construir o grafo $G = (V, E^R)$ com custos $C_{ij}$ e capacidades $Cap_{ij}^R$;
2. Calcular $P_j$ para todas as UPs e ordená-las em ordem decrescente de prioridade;
3. Para cada UP $j$ nessa ordem, identificar as origens elegíveis $(i,j) \in E^R$ com disponibilidade residual $Disp_i^R > 0$;
4. Executar o SSP para a UP $j$: enviar fluxo pelo caminho de menor custo no grafo residual até satisfazer $Demanda_j^R$ ou esgotar as origens disponíveis;
5. Atualizar a disponibilidade residual de cada rastreador utilizado;
6. Se a oferta disponível dentro de $E^R$ for insuficiente para cobrir $Demanda_j^R$, o algoritmo aloca o máximo possível e registra o déficit — a UP é parcialmente atendida e o algoritmo segue para a próxima na fila. UPs sem nenhuma origem elegível com disponibilidade residual ficam completamente sem atendimento;
7. Encerrar quando todas as UPs forem processadas ou os recursos de todos os rastreadores forem esgotados.

<!-- IMAGEM: Grafo bipartido mostrando a execução sequencial do algoritmo por ordem de prioridade decrescente das UPs (P_j1 > P_j2 > P_j3 > P_j4). Usar cores ou numeração para indicar a ordem de processamento. Mostrar com tracejado as arestas com capacidade residual esgotada após cada etapa, evidenciando o redirecionamento do fluxo para origens alternativas nas etapas seguintes. -->

**Vantagens:**

- Complexidade polinomial — o SSP opera em $O(V \cdot E \cdot \log V)$ no caso médio, viabilizando uso em tempo real mesmo para instâncias grandes;
- Alta escalabilidade: o tempo de execução cresce de forma previsível com o número de rastreadores e UPs;
- Estrutura diretamente compatível com o grafo bipartido do modelo — não requer reformulação;
- O tratamento de recursos insuficientes é natural: o algoritmo simplesmente esgota o que há disponível e avança para a próxima UP na fila de prioridade, sem necessidade de variável auxiliar de não atendimento.

**Desvantagens:**

- Não garante ótimo global — a ordenação por prioridade é uma heurística sequencial que pode alocar recursos de forma sub-ótima para UPs de baixa prioridade, mesmo quando uma redistribuição global produziria melhor cobertura total;
- Implementações genéricas do SSP operam sobre fluxos contínuos e podem gerar valores fracionários. No entanto, pelo teorema da integralidade de fluxo, quando todas as capacidades $Cap_{ij}^R$ e disponibilidades $Disp_i^R$ são inteiras — como no presente modelo — o SSP produz naturalmente soluções inteiras, sem necessidade de arredondamento. Isso elimina o risco de enviar frações de recursos indivisíveis;
- Não possui mecanismo de penalização explícita por não atendimento — a hierarquia é imposta pela ordem de processamento, não por uma função objetivo que equilibre cobertura e custo simultaneamente.

### 4.3 Comparação das Abordagens

| Critério | ILP | Min-Cost Flow com Prioridade |
|---|---|---|
| Natureza das variáveis | Inteiras | Contínuas (com arredondamento) |
| Variáveis binárias | Não | Não |
| Estratégia de resolução | Branch-and-bound global | SSP iterativo por prioridade |
| Tratamento de recursos insuficientes | Penalização explícita via $u_j^R$ e $P_j$ | Alocação parcial e avanço na fila |
| Penalização de não atendimento | Explícita na função objetivo | Implícita pela ordenação |
| Garantia de ótimo global | Sim | Não |
| Complexidade | NP-difícil (pior caso) | Polinomial $O(V \cdot E \cdot \log V)$ |
| Escalabilidade | Média | Alta |
| Adequação operacional em tempo real | Baixa para instâncias grandes | Alta |
| Incorporação de prioridade | Por ponderação ($\lambda$) | Por ordenação de processamento |

### 4.4 Síntese Metodológica

&emsp; As duas abordagens são complementares e operam sobre a mesma estrutura matemática de rede. O ILP é adequado quando se deseja a solução globalmente ótima com controle preciso sobre o trade-off entre cobertura e custo logístico — especialmente útil para planejamento estratégico, validação de políticas operacionais ou quando o número de ocorrências simultâneas é controlado. O Min-Cost Flow com prioridade é adequado para resposta em tempo real, quando a velocidade de decisão supera a necessidade de otimalidade global e a hierarquia de atendimento por prioridade é suficiente como critério de alocação. Ambos utilizam o mesmo grafo $G = (V, E^R)$, os mesmos parâmetros de entrada e as mesmas definições de custo e prioridade — a escolha entre eles não altera a modelagem do problema, apenas a estratégia de resolução.