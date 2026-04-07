# Apagrafo: Otimização no Combate a Incêndios

**Autores:**
- Anne Esther Lins Figueirôa
- Antônio Augusto Tavares Ribeiro André
- Bruno Gabriel Giordano Guilherme Kadayan
- Eduardo Jesus Tavares Sant'Anna
- João Vitor Furtado de Freitas
- Luiz Gustavo Borges Oliveira
- Raiane Araujo Brandão
- Vinícius de Castro Cadena

---

## Resumo

Este artigo apresenta um sistema computacional para apoio à decisão na alocação de recursos de combate a incêndios florestais nas operações da Suzano, empresa com mais de 2,2 milhões de hectares de área florestal distribuídos em 11 estados brasileiros. O problema é modelado como Fluxo de Custo Mínimo em grafo bipartido direcionado, com clusters de rastreadores, sendo cada rastreador referente a um unico recurso, e um cluster um conjunto desses recursos. formados pelo DBSCAN como origens e Unidades Produtivas com ocorrência ativa como destinos. Dois algoritmos clássicos foram implementados e comparados: o Successive Shortest Paths (SSP), que processa ocorrências em ordem de severidade com fluxo em bloco por cluster, e o Network Simplex (NS), que resolve a alocação globalmente em uma única execução por tipo de recurso. O sistema cobre seis tipos de recurso — Avião, Helicóptero, Veículo 4x4, Veículo 4x2, Veículo Pipa e Veículo Multi Uso — e foi validado com 541 rastreadores mockados e dados reais de UPs do parceiro em três cenários de carga distintos. O SSP executa em 59–104 ms e o NS em 89–280 ms; o NS aloca entre 3,7% e 11,3% mais recursos e produz soluções de menor custo logístico total. Ambos os algoritmos classificam cada ocorrência em OK, PARCIAL ou ALERTA e são viáveis para uso em tempo real.

---

## Introdução

A Suzano é uma das maiores empresas globais do setor de celulose e papel, com operações amplamente distribuídas pelo território brasileiro e forte atuação no mercado internacional. Com mais de 2,2 milhões de hectares de área florestal gerenciados em 11 estados, sua cadeia produtiva envolve desde o manejo florestal até o transporte de madeira, processamento industrial e exportação por portos estratégicos, exigindo uma estrutura logística robusta e integrada. Essa operação envolve milhares de rotas de distribuição, grande volume de movimentação de madeira e uma rede de infraestrutura que inclui estradas internas, centros de distribuição e unidades industriais espalhadas pelo país.

<br> <div align="center"> <strong>Figura 1 - Distribuição logística da empresa no Brasil</strong><br> <img src="assets/suzanoint.jpg" width="70%"><br> <sub>Fonte: Mundo Logística (2024)</sub> </div> <br>

Nesse contexto, um dos desafios recorrentes está relacionado ao gerenciamento de ocorrências de incêndios florestais, que podem comprometer áreas produtivas, gerar perdas econômicas significativas e impactar o funcionamento das operações. A resposta a esses eventos exige decisões rápidas sobre a mobilização de recursos para o combate aos incêndios de forma otimizada, especialmente quando múltiplos focos surgem simultaneamente em diferentes localidades. No entanto, a definição de quais bases operacionais devem atender cada ocorrência e em quais quantidades de recursos mobilizar costuma depender, em grande parte, da experiência operacional e da análise manual das equipes responsáveis.

Diante desse cenário, o combate a incêndios florestais em operações de grande escala — envolvendo centenas de Unidades Produtivas distribuídas por milhares de quilômetros quadrados, com frotas que incluem aviões, helicópteros e múltiplos tipos de veículos terrestres — exige a tomada de decisões em curto intervalo de tempo considerando múltiplas variáveis simultaneamente. Na ausência de uma abordagem estruturada de apoio à decisão, torna-se mais difícil avaliar de forma integrada os impactos logísticos e operacionais envolvidos, o que pode resultar em utilização menos eficiente dos recursos disponíveis e maior risco de propagação do incêndio.

Assim, o objetivo deste artigo é desenvolver uma modelagem capaz de apoiar a tomada de decisão na alocação de recursos para o combate a incêndios florestais, aplicando os algoritmos de otimização em redes **Successive Shortest Paths** e **Network Simplex** para determinar, de forma computacionalmente eficiente, quais bases operacionais devem atender cada ocorrência e em quais quantidades de recursos devem ser mobilizadas, considerando simultaneamente aspectos logísticos, operacionais e de priorização das áreas afetadas.

---

## Materiais e Métodos

Nesta seção, são descritos os materiais e métodos empregados na construção da solução proposta. A organização foi estruturada em duas partes principais:

(i) infraestrutura e recursos técnicos utilizados no desenvolvimento, compreendendo as ferramentas computacionais, o ambiente de programação, o banco de dados e os instrumentos de apoio empregados na implementação do sistema;

(ii) procedimentos metodológicos adotados, incluindo a formulação matemática do problema de alocação de recursos como um modelo de fluxo em rede de custo mínimo, sua implementação algorítmica, a integração ao sistema computacional e a estratégia de validação por meio de cenários simulados e análise de desempenho.

### Materiais
Os materiais utilizados concentram-se em ferramentas computacionais e bases de dados necessárias para o desenvolvimento e teste do modelo matemático e do sistema implementado. Entre os principais recursos empregados, destacam-se:
- **Visual Studio Code:** IDE utilizada para o desenvolvimento e organização do sistema em linguagem Java, permitindo versionamento, testes e estruturação modular do código;
- **Java (OpenJDK 11.0.28 – Temurin 11.0.28+6, 64-Bit Server VM):** linguagem escolhida para implementação da solução computacional, utilizada na modelagem dos algoritmos, estruturas de dados e regras de negócio do sistema;
- **Neo4j:** banco de dados, não relacional, orientado a grafos utilizado para modelagem e armazenamento das relações entre bases, focos de incêndio e recursos operacionais, permitindo consultas estruturadas sobre conexões e caminhos na rede;
- **Dados e informações:** Disponibilizadas pela empresa parceira (Suzano), incluindo coordenadas geográficas das Bases Florestais e Unidades de Produção, malha viária de acesso, recursos disponíveis (caminhões-pipa, brigadistas e aeronaves), Incremento Médio Anual de madeira (IMA), variáveis ambientais e registros de incêndios.


Esses recursos possibilitam a modelagem, a implementação, execução de testes e a análise dos resultados obtidos.


### Métodos

A metodologia adotada neste trabalho foi concebida com o objetivo de estruturar a solução de um problema real de tomada de decisão operacional enfrentado pela empresa parceira. O método foi organizado em quatro etapas principais: (i) definição do problema e modelagem matemática, (ii) escolha e fundamentação dos algoritmos de otimização, (iii) desenvolvimento computacional e (iv) validação preliminar dos resultados.

A construção metodológica foi guiada por critérios clássicos da Pesquisa Operacional e da Teoria dos Grafos, priorizando soluções bem fundamentadas teoricamente, interpretáveis e comparáveis, antes da adoção de abordagens mais complexas ou heurísticas.


#### Definição do Problema e Abordagem Matemática

A empresa parceira enfrenta um desafio recorrente na tomada de decisão sobre qual base operacional deve responder a um foco de incêndio florestal. Cada ocorrência pode ser atendida por caminhões, aeronaves ou ambos, não havendo a obrigatoriedade de que uma única base seja responsável pelo combate. A decisão ideal depende de fatores como a intensidade do incêndio, a localização geográfica, a acessibilidade da área e o risco de propagação.

O problema foi traduzido para um **modelo de Fluxo de Custo Mínimo em redes**, no qual a alocação é representada como fluxo de múltiplas origens (clusters de rastreadores) para múltiplos destinos (UPs com ocorrência ativa). Cada rastreador representa uma unidade indivisível de um tipo específico de recurso. Os rastreadores geograficamente próximos são agrupados em clusters pelo DBSCAN antes da construção do grafo — o cluster atua como nó de origem com capacidade igual à soma dos rastreadores disponíveis do tipo. A priorização é incorporada pela ordenação por severidade (Alta, Média, Baixa) e por um fator multiplicativo no custo das arestas: Alta=0,5×, Média=1,0×, Baixa=2,0×. Um filtro de distância máxima configurável pelo operador, separado por grupo de recurso (aéreo: 600 km; terrestre: 400 km), impede alocações operacionalmente inviáveis. Já a resposta dada pelos algoritmos classifica cada ocorrência em OK, PARCIAL ou ALERTA, sendo essa classificação referente à quantidade de recursos recebidos por aquela ocorrência. A classificação é OK quando 100% da demanda foi atendida, PARCIAL quando ela recebeu recursos em parte, e ALERTA quando nenhum recurso foi alocado.


A modelagem foi estruturada sobre um grafo bipartido direcionado, no qual cada aresta representa uma rota potencial entre um cluster e uma UP, carregando um custo logístico agregado. Esse custo reflete aspectos operacionais reais, como tempo de deslocamento e distância geográfica, todos devidamente normalizados para permitir a comparação entre alternativas.

A priorização das UPs foi incorporada ao modelo por meio de um índice de criticidade atribuido pelo operador.Priorizando matematicamente o atendimento de UPs mais críticas quando os recursos disponíveis são insuficientes para cobrir todas as ocorrências simultaneamente.

A função objetivo do modelo equilibra, portanto, dois aspectos centrais da tomada de decisão: a minimização do custo logístico total das alocações realizadas e a minimização do déficit de atendimento ponderado pela prioridade das UPs. Esse equilíbrio é controlado por um parâmetro de ponderação, permitindo ajustar o comportamento do modelo conforme a estratégia operacional desejada.

Do ponto de vista conceitual, a formulação atende a critérios importantes definidos para o trabalho: trata-se de um **problema de custo mínimo**, modelado como **fluxo em rede**, sem o uso de variáveis binárias. Todas as decisões são representadas por variáveis de fluxo inteiras, cuja integralidade é garantida teoricamente pelo Teorema da Integralidade de Fluxo, dado que capacidades e demandas são discretas.

Os detalhes formais da modelagem matemática — incluindo a definição completa de conjuntos, variáveis, parâmetros, função objetivo e restrições — estão apresentados em `modelagem_matematica.md`.


**Representação em Grafo do Problema**

A representação em grafo desempenha um papel central na metodologia adotada. O problema é modelado como um grafo bipartido direcionado, no qual os nós de um lado representam as bases operacionais e os nós do outro representam as UPs com foco de incêndio ativo. As arestas conectam todas as combinações possíveis entre bases e UPs, refletindo a possibilidade de envio de recursos por diferentes rotas.

Essa estrutura gráfica não apenas facilita a visualização do problema, como também viabiliza a aplicação direta de algoritmos clássicos de otimização em redes, garantindo coerência entre a modelagem matemática e a estratégia de resolução.


<br>
<div align="center">
<sub>Figura 2 - Representação da Instância</sub>
<img src="assets/img2ModelagemMat.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

#### Fundamentação e Escolha de Algoritmos Clássicos

Algoritmos Clássicos

A resolução do modelo foi fundamentada exclusivamente em **algoritmos clássicos de grafos**, amplamente consolidados na literatura de Pesquisa Operacional. A opção por algoritmos clássicos, como o **Successive Shortest Paths** e o **Network Simplex**, foi uma decisão metodológica consciente e estratégica.

Antes de explorar abordagens mais recentes, heurísticas ou híbridas, é essencial compreender profundamente os fundamentos algorítmicos do problema. O domínio desses métodos clássicos permite não apenas validar a correção e o comportamento do modelo, mas também estabelecer uma base sólida para, futuramente, incorporar novas abordagens, comparar resultados e avaliar ganhos reais de desempenho ou qualidade de solução.

Além disso, o uso de algoritmos clássicos atende diretamente aos critérios estabelecidos para o trabalho: os métodos selecionados resolvem explicitamente problemas de custo mínimo, operam sobre modelos de fluxo em rede, não utilizam variáveis binárias, não caracterizam formulações ILP/MILP e são amplamente reconhecidos e documentados na literatura.

**Successive Shortest Paths (SSP):**

O algoritmo **Successive Shortest Paths (SSP)** resolve problemas de Fluxo de Custo Mínimo por meio da identificação iterativa de caminhos de menor custo no grafo residual. A cada iteração, o algoritmo envia fluxo pelo caminho mais barato disponível, atualizando o grafo até que as demandas sejam atendidas ou a oferta se esgote.
O cluster é a unidade de alocação — o fluxo é enviado em bloco (`min(capacidade, demanda)`) para minimizar iterações. Complexidade O(T × C² × U) onde T é o número de tipos, C o de clusters e U o de ocorrências.


No contexto deste trabalho, o SSP se encaixa naturalmente na estrutura do problema, pois explora diretamente o grafo bipartido construído na modelagem. A penalização do não atendimento das UPs é incorporada por meio de custos adicionais, permitindo que o algoritmo decida, de forma ótima, quais demandas devem ser priorizadas quando os recursos são limitados.

A principal vantagem do SSP reside em sua simplicidade conceitual aliada a uma base teórica sólida. Além disso, sua complexidade polinomial o torna adequado para aplicações operacionais, inclusive em cenários com múltiplas ocorrências simultâneas.


**Network Simplex:**

O **Network Simplex** é uma especialização do Simplex para redes, operando sobre árvores geradoras básicas. Resolve o problema globalmente em uma única execução por tipo de recurso, garantindo ótimo global pelo Teorema da Integralidade de Fluxo. Complexidade O(T × C² × U²) no pior caso.

A escolha do Network Simplex como abordagem complementar se justifica por sua robustez e eficiência em problemas de grande escala, além de sua capacidade de garantir soluções globalmente ótimas para problemas de fluxo de custo mínimo. No contexto deste trabalho, o algoritmo é particularmente relevante por lidar de forma eficaz com múltiplas origens, múltiplos destinos, custos nas arestas e restrições de capacidade.

Assim como no SSP, a integralidade das soluções é garantida teoricamente, o que assegura a viabilidade operacional sem a necessidade de variáveis binárias.

#### Desenvolvimento Computacional

O sistema foi implementado em Java com dois módulos Maven: `dominio` (classes de negócio) e `grafo_alg1` (SSP), com `grafo_alg2` contendo o Network Simplex. O DBSCAN (Ester et al., 1996) opera com raio de 5 km e mínimo de 2 pontos, executado uma vez ao iniciar. O `ResultadoAlocacao` classifica cada ocorrência em OK, PARCIAL ou ALERTA e fornece agregações hierárquicas por UP, fazenda, núcleo e estado.

#### Validação

Três cenários de carga foram executados com UPs fixas e demandas geradas com semente determinística (42). Os dados de UPs são reais; os rastreadores são sintéticos com coordenadas baseadas nas bases operacionais reais com variação de 1 a 8 km.

---

## Trabalhos Relacionados

Os incêndios florestais configuram-se como um dos principais desafios operacionais e ambientais da atualidade. De acordo com Santos et al. (2022), os incêndios são amplamente reconhecidos pelos impactos à conservação da biodiversidade. Tezcan e Eren (2025) destacam a necessidade de abordagens estruturadas para gestão e supressão de incêndios florestais.

Os três trabalhos selecionados abordam o algoritmo Network Simplex (Sahs, 2024), o Successive Shortest Path (Wei et al., 2023) e a formulação de Minimum-Cost Circulation (Wang, Wang e Yu, 2019).

### Trabalho 1: The Double-Pivot Network Simplex Method (Sahs, 2024)

Sahs (2024) investiga o Network Simplex com estratégia *double-pivot*, modificando o pivoteamento na árvore geradora para reduzir iterações. A estrutura matemática — conservação de fluxo, variáveis contínuas, sem binariedade — é diretamente compatível com a modelagem do presente projeto. Do ponto de vista de aplicabilidade, o trabalho confirma que o Network Simplex é adequado para problemas de alocação com múltiplos nós de oferta e demanda, e que modificações na estratégia de pivoteamento podem produzir ganhos de desempenho sem alterar a natureza do algoritmo — informação relevante para avaliar o comportamento do NS em instâncias com 12 clusters e até 59 UPs simultâneas.

$$\min \sum_{(i,j)\in A} c_{ij} x_{ij} \quad \text{s.a.} \quad \sum_{j:(i,j)\in A} x_{ij} - \sum_{j:(j,i)\in A} x_{ji} = b_i, \quad 0 \le x_{ij} \le u_{ij}$$

### Trabalho 2: Online Multiple Object Tracking Using Min-Cost Flow (Wei et al., 2023)

Wei et al. (2023) formulam rastreamento temporal como fluxo de custo mínimo resolvido pelo SSP. A equivalência estrutural com o presente projeto é direta — ambos minimizam custo total global sob conservação de fluxo sem variáveis binárias. Do ponto de vista de aplicabilidade, o trabalho demonstra que o SSP é viável em cenários dinâmicos com múltiplas entidades competindo por recursos em tempo real, sustentando seu uso no contexto de alocação operacional onde ocorrências surgem de forma não programada.

$$\min \sum_{(i,j)\in A} c_{ij} x_{ij} \quad \text{s.a.} \quad \sum_{j} x_{ij} - \sum_{j} x_{ji} = b_i, \quad 0 \le x_{ij} \le u_{ij}$$

### Trabalho 3: Efficient Global Multi-object Tracking Under Minimum-cost Circulation (Wang, Wang e Yu, 2019)

Wang, Wang e Yu (2019) utilizam circulação de custo mínimo para rastreamento global. Do ponto de vista de aplicabilidade, a formulação de circulação pressupõe equilíbrio global fechado de fluxo — todos os nós têm balanço zero. No problema de combate a incêndios, as bases operacionais possuem oferta positiva e as UPs possuem demanda positiva, o que não se encaixa naturalmente na estrutura de circulação. Isso justifica a não adoção dessa formulação e reforça a escolha do modelo clássico de fluxo de custo mínimo com nós de fonte e sumidouro explícitos.

$$\min \sum_{(i,j)\in A} c_{ij} x_{ij} \quad \text{s.a.} \quad \sum_{j:(i,j)\in A} x_{ij} - \sum_{j:(j,i)\in A} x_{ji} = 0, \quad 0 \le x_{ij} \le u_{ij}$$

### Comparação Geral

| Trabalho | Algoritmo | Aderência ao modelo do projeto | Aplicabilidade para o projeto |
| :--- | :--- | :--- | :--- |
| Sahs (2024) | Network Simplex (double-pivot) | Alta — mesma formulação de fluxo de custo mínimo | Confirma viabilidade do NS; estratégias de pivoteamento podem melhorar desempenho com muitas UPs |
| Wei et al. (2023) | Successive Shortest Path | Alta — mesma estrutura de minimização de custo global | Confirma viabilidade do SSP em cenários dinâmicos de alocação em tempo real |
| Wang et al. (2019) | Minimum-Cost Circulation | Baixa — balanço zero em todos os nós incompatível com oferta/demanda explícitas | Não aplicável diretamente; reforça a escolha do modelo com fontes e sumidouros |

---

## Resultados

### Clusterização via DBSCAN

O DBSCAN aplicado aos 541 rastreadores sintéticos (raio=5 km, minPts=2) produziu **12 clusters**, cada um correspondendo a uma base operacional do parceiro. Nenhum rastreador foi descartado. A clusterização reduziu os nós de origem de 541 para 12 — redução de 97,8%.

**Estoque por tipo de recurso:**

| Tipo | Estoque |
|---|---|
| Avião | 66 |
| Helicóptero | 50 |
| Veículo 4x4 | 88 |
| Veículo 4x2 | 101 |
| Veículo Pipa | 137 |
| Veículo Multi Uso | 99 |
| **Total** | **541** |

### Resultados por Cenário — SSP e Network Simplex

Três cenários de carga foram executados com filtro aereo=600 km e terrestre=400 km e demandas geradas com semente 42, com input idêntico para os dois algoritmos. O custo total é calculado como soma(distância real × quantidade alocada) em km.

**Tabela 1 — Cenário 1: 10 ocorrências, demanda alta**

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

**Tabela 2 — Cenário 2: 30 ocorrências, demanda média**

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

**Tabela 3 — Cenário 3: 59 ocorrências, demanda baixa (stress)**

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

### Exemplo de Alocação — Avião, Cenário 1, SSP

```
Rastreador 001  ->  T2AC  | Qtd: 1
Rastreador 002  ->  T6A1  | Qtd: 5
Rastreador 003  ->  T6CV  | Qtd: 4
Rastreador 005  ->  T6CN  | Qtd: 4
Rastreador 007  ->  T3BH  | Qtd: 5
Rastreador 008  ->  T8BC  | Qtd: 4
Rastreador 009  ->  C1CH  | Qtd: 6
Rastreador 010  ->  T1CE  | Qtd: 10
Rastreador 010  ->  T3BH  | Qtd: 2
Rastreador 011  ->  T3BB  | Qtd: 7
Rastreador 012  ->  T8BI  | Qtd: 4
```

Cada linha representa um cluster identificado pelo rastreador representativo do tipo. T3BH foi atendida por dois clusters distintos (007 com 5 e 010 com 2), demonstrando a complementação automática quando nenhum cluster tem capacidade suficiente sozinho.

---

## Análise e Discussão

### Eficácia da Clusterização

Os 12 clusters formados pelo DBSCAN correspondem às 12 bases operacionais reais do parceiro, validando que o raio de 5 km capturou adequadamente a concentração geográfica dos recursos. A redução de 541 para 12 nós de origem representa ganho expressivo de eficiência — rastreadores dentro do mesmo cluster estão a menos de 5 km entre si, diferença operacionalmente irrelevante comparada aos deslocamentos de centenas de quilômetros envolvidos na alocação.

### Comportamento do Filtro de Distância

O filtro excluiu clusters além de 400 km para recursos terrestres, gerando ALERTAs para T6CV, T6CN e T8BI no Cenário 1. Para recursos aéreos (raio 600 km), os mesmos clusters são alcançados — explicando a ausência de ALERTAs para Avião e Helicóptero nesse cenário. No Cenário 3 com 59 UPs, muitas ficam fora do alcance de qualquer cluster, gerando ALERTAs em todos os tipos. Esse comportamento demonstra que o filtro cumpre seu papel operacional: impede alocações geograficamente inviáveis e sinaliza explicitamente as UPs sem cobertura.

### Comparação entre SSP e Network Simplex

Os resultados demonstram que ambos os algoritmos são viáveis em tempo real — SSP em 59–104 ms e NS em 89–280 ms — mas com características complementares.

O NS aloca consistentemente mais recursos (+7,8% no C1, +3,7% no C2, +11,3% no C3) e converte mais PARCIAIs em OKs (C1: 35 PARC SSP vs 15 PARC NS; C2: 39 vs 7). Isso ocorre porque o NS distribui toda a oferta disponível de forma globalmente ótima, enquanto o SSP é guloso e pode consumir um cluster inteiro em uma UP prioritária, deixando outras sem recurso. O custo logístico total do NS é menor nos cenários 1 e 2 para a maioria dos tipos, confirmando que o NS encontra soluções de menor custo — esperado, dado que garante o ótimo global.

O SSP, por outro lado, garante prioridade por severidade de forma explícita e absoluta — processa Alta antes de Média e Baixa, garantindo que ocorrências críticas sejam atendidas primeiro pelo cluster mais próximo. O NS implementa essa prioridade via fator multiplicativo no custo das arestas, o que constitui uma forte tendência mas não uma garantia absoluta quando distâncias muito diferentes estão envolvidas. Esse resultado é consistente com Wei et al. (2023), que demonstra que o SSP garante ótimo global dado o conjunto de prioridades definidas.

O SSP é também mais previsível e mais rápido — 1,5× a 3× menor tempo de execução — tornando-o mais adequado para resposta imediata em situações de emergência. O NS é mais adequado para planejamento global onde o custo logístico total deve ser minimizado.

### Limitações e Trabalhos Futuros

Os dados de rastreadores são sintéticos. Com localização real de cada veículo, a clusterização pode produzir configurações diferentes, possivelmente com mais clusters ou raios diferentes para capturar a distribuição real.

A validação com a equipe operacional da Suzano permitirá avaliar a coerência das alocações com o processo decisório real e identificar restrições não contempladas — como janelas de tempo de resposta e disponibilidade sazonal de recursos.

---

## Conclusão

O presente trabalho demonstrou que é possível estruturar computacionalmente um problema de alta complexidade operacional — a alocação de recursos de combate a incêndios florestais em larga escala — por meio de modelos matemáticos consolidados. A aplicação dos algoritmos Successive Shortest Paths e Network Simplex mostrou que decisões que antes dependiam exclusivamente de experiência e análise manual podem ser apoiadas por sistemas capazes de processar múltiplas variáveis simultaneamente e produzir respostas em tempo real, dentro de um contexto em que a velocidade de mobilização é diretamente relacionada à contenção do dano.

Os dois algoritmos validados apresentaram comportamentos distintos e complementares, o que os torna adequados para propósitos diferentes dentro da operação. O SSP se mostrou mais rápido e previsível na priorização de ocorrências críticas, enquanto o NS produziu alocações de menor custo logístico total e maior aproveitamento dos recursos disponíveis. Essa diferença não indica superioridade de um sobre o outro, mas sim que a escolha do algoritmo pode ser orientada pelo contexto da operação — resposta imediata a emergências ou planejamento global de distribuição de recursos.

Por fim, o sistema desenvolvido representa uma contribuição prática para o problema da Suzano, oferecendo uma base computacional que pode ser integrada ao fluxo operacional real à medida que dados de localização mais precisos se tornem disponíveis. A validação com as equipes do parceiro é o próximo passo natural para refinar os parâmetros do modelo e avaliar sua aderência às práticas operacionais vigentes, consolidando o sistema como ferramenta efetiva de apoio à tomada de decisão no combate a incêndios.

---

## Referências Bibliográficas

ESTER, M. et al. A density-based algorithm for discovering clusters in large spatial databases with noise. In: PROCEEDINGS OF THE 2ND INTERNATIONAL CONFERENCE ON KNOWLEDGE DISCOVERY AND DATA MINING (KDD-96), 1996, Portland. Anais... AAAI Press, 1996. p. 226-231.

MUNDO LOGÍSTICA. Gigantes da logística: operação Suzano. Mundo Logística, 2024. Disponível em: https://mundologistica.com.br/noticias/gigantes-da-logistica-operacao-suzano. Acesso em: 2 mar. 2026.

SAHS, J. M. The Double-Pivot Network Simplex Method. 2024. Dissertação (Mestrado) – University of Nebraska at Omaha. Disponível em: https://doi.org/10.13140/RG.2.2.18687.62882. Acesso em: 26 fev. 2026.

SANTOS, S. M. B. et al. Avaliação da regeneração da vegetação pós-incêndio no Parque Nacional da Chapada Diamantina do Brasil através de sensoriamento remoto. Physis Terrae - Revista Ibero-Afro-Americana de Geografia Física e Ambiente, v. 4, n. 1-2, p. 1-19, dez. 2022. Disponível em: https://doi.org/10.21814/physisterrae.4482. Acesso em: 26 fev. 2026.

TEZCAN, B.; EREN, T. Forest fire management and fire suppression strategies: a systematic literature review. Natural Hazards, v. 121, n. 9, p. 10485-10515, 2025. Disponível em: https://doi.org/10.1007/s11069-025-07227-x. Acesso em: 26 fev. 2026.

WANG, C.; WANG, Y.; YU, G. Efficient Global MOT Under Minimum-Cost Circulation Framework. IEEE Transactions on Pattern Analysis and Machine Intelligence, v. 44, n. 4, p. 1888-1904, abr. 2019. Disponível em: https://doi.org/10.1109/TPAMI.2020.3026257. Acesso em: 26 fev. 2026.

WEI, H. et al. Online Multiple Object Tracking Using Min-Cost Flow on Temporal Window for Autonomous Driving. World Electric Vehicle Journal, v. 14, n. 9, p. 245, set. 2023. Disponível em: https://doi.org/10.3390/wevj14090243. Acesso em: 26 fev. 2026.
