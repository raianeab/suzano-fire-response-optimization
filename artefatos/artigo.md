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

## Resumo

Este artigo apresenta um sistema computacional para apoio à decisão na alocação de recursos para combate a incêndios florestais em operações da empresa Suzano. O problema é modelado como um fluxo de custo mínimo em grafo bipartido direcionado, no qual clusters de rastreadores formados pelo algoritmo DBSCAN representam as origens e as Unidades Produtivas com ocorrência ativa representam os destinos. O algoritmo Successive Shortest Paths (SSP) é utilizado para determinar a alocação ótima de recursos, processando as ocorrências em ordem de severidade e respeitando restrições de disponibilidade e distância máxima configurável por grupo de recurso. O sistema foi implementado em Java e validado com dados reais de UPs do parceiro e rastreadores sintéticos de teste, processando 10 ocorrências simultâneas com 541 rastreadores distribuídos em 12 clusters em 129 ms. Os resultados demonstram que o modelo produz alocações ótimas, classifica o atendimento por ocorrência em três categorias e fornece agregações hierárquicas por UP, fazenda, núcleo e estado para integração com o front-end. A implementação do algoritmo Network Simplex para comparação de desempenho está prevista como etapa subsequente.


## Introdução

A Suzano é uma das maiores empresas globais do setor de celulose e papel, com operações amplamente distribuídas pelo território brasileiro e forte atuação no mercado internacional. Sua cadeia produtiva envolve desde o manejo de extensas áreas florestais até o transporte de madeira, processamento industrial e exportação por portos estratégicos, exigindo uma estrutura logística robusta e integrada. Essa operação envolve milhares de rotas de distribuição, grande volume de movimentação de madeira e uma rede de infraestrutura que inclui estradas internas, centros de distribuição e unidades industriais espalhadas pelo país, evidenciando a complexidade operacional associada às atividades florestais e logísticas.

<br> <div align="center"> <strong>Figura 1 - Distribuição logística da empresa no Brasil</strong><br> <img src="assets/suzanoint.jpg" width="70%"><br> <sub>Fonte: Mundo Logística (2024)</sub> </div> <br>

Nesse contexto, um dos desafios relevantes está relacionado ao gerenciamento de ocorrências de incêndios florestais, que podem comprometer áreas produtivas, gerar perdas econômicas significativas e impactar o funcionamento das operações. A resposta a esses eventos exige decisões rápidas sobre a mobilização de recursos para o combate aos incêndios de forma otimizada, visando à minimização de custos logísticos e das perdas de capital associadas ao avanço do fogo, especialmente quando múltiplos focos surgem simultaneamente em diferentes localidades. No entanto, a definição de quais bases operacionais devem atender cada ocorrência e em quais quantidades de recursos mobilizar costuma depender, em grande parte, da experiência operacional e da análise manual das equipes responsáveis. Essa situação pode dificultar a avaliação simultânea de diversos fatores relevantes, como a distância entre as bases e as áreas afetadas, o tempo de deslocamento, a disponibilidade de recursos e as características das áreas impactadas, incluindo a severidade do incêndio, o valor econômico da madeira e a idade do plantio.

Diante desse cenário, o combate a incêndios florestais em operações logísticas de grande escala exige a tomada de decisões em curto intervalo de tempo e considerando múltiplas variáveis simultaneamente. A necessidade de coordenar diferentes tipos de recursos, como equipes terrestres, caminhões e aeronaves, bem como as condições de acesso às áreas afetadas e a possibilidade de atuação conjunta entre esses meios, aumenta a complexidade do processo decisório. Na ausência de uma abordagem estruturada de apoio à decisão, torna-se mais difícil avaliar de forma integrada os impactos logísticos e operacionais envolvidos, o que pode resultar em utilização menos eficiente dos recursos disponíveis e maior risco de propagação do incêndio. Assim, o objetivo deste artigo é desenvolver uma modelagem capaz de apoiar a tomada de decisão na alocação de recursos para o combate a incêndios florestais, aplicando algoritmos de otimização em redes — especificamente o Network Simplex e o Successive Shortest Path — para determinar quais bases operacionais devem atender cada ocorrência e em quais quantidades de recursos devem ser mobilizadas, considerando simultaneamente aspectos logísticos, operacionais e de priorização das áreas afetadas, de modo a tornar o processo de decisão mais eficiente, consistente e orientado por dados.

## Materiais e Métodos

Nesta seção, são descritos os materiais e métodos empregados na construção da solução proposta. A organização foi estruturada em duas partes principais:

(i) infraestrutura e recursos técnicos utilizados no desenvolvimento, compreendendo as ferramentas computacionais, o ambiente de programação, o banco de dados e os instrumentos de apoio empregados na implementação do sistema;

(ii) procedimentos metodológicos adotados, incluindo a formulação matemática do problema de alocação de recursos como um modelo de fluxo em rede de custo mínimo, sua implementação algorítmica, a integração ao sistema computacional e a estratégia de validação por meio de cenários simulados e análise de desempenho.

### Materiais

Os materiais utilizados concentram-se em ferramentas computacionais e bases de dados necessárias para o desenvolvimento e teste do modelo matemático e do sistema implementado. Entre os principais recursos empregados, destacam-se:

- **Visual Studio Code:** IDE utilizada para o desenvolvimento e organização do sistema em linguagem Java, permitindo versionamento, testes e estruturação modular do código;
- **Java (OpenJDK 11.0.28 – Temurin 11.0.28+6, 64-Bit Server VM):** linguagem escolhida para implementação da solução computacional, utilizada na modelagem dos algoritmos, estruturas de dados e regras de negócio do sistema;
- **Neo4j:** banco de dados não relacional orientado a grafos utilizado para modelagem e armazenamento das relações entre bases, focos de incêndio e recursos operacionais, permitindo consultas estruturadas sobre conexões e caminhos na rede;
- **Dados e informações:** disponibilizados pela empresa parceira (Suzano), incluindo coordenadas geográficas das Bases Florestais e Unidades de Produção, malha viária de acesso, recursos disponíveis (caminhões-pipa, brigadistas e aeronaves), Incremento Médio Anual de madeira (IMA), variáveis ambientais e registros de incêndios. Os dados de localização individual de cada rastreador não estavam disponíveis no momento da validação e foram gerados sinteticamente pelo grupo.

### Métodos

A metodologia adotada neste trabalho foi concebida com o objetivo de estruturar a solução de um problema real de tomada de decisão operacional enfrentado pela empresa parceira. O método foi organizado em quatro etapas principais: (i) definição do problema e modelagem matemática, (ii) escolha e fundamentação dos algoritmos de otimização, (iii) desenvolvimento computacional e (iv) validação dos resultados.

#### Definição do Problema e Abordagem Matemática

A empresa parceira enfrenta um desafio recorrente na tomada de decisão sobre qual base operacional deve responder a um foco de incêndio florestal. Cada ocorrência pode ser atendida por caminhões, aeronaves ou ambos, não havendo a obrigatoriedade de que uma única base seja responsável pelo combate.

Esse cenário foi traduzido para uma formulação matemática por meio de um **modelo de Fluxo de Custo Mínimo em redes**, no qual a alocação de recursos é representada como um fluxo que parte de múltiplas origens (clusters de rastreadores) em direção a múltiplos destinos (UPs com ocorrência ativa). No modelo implementado, cada rastreador representa uma unidade indivisível de um tipo específico de recurso instalado em um veículo, e os rastreadores geograficamente próximos são agrupados em clusters pelo algoritmo DBSCAN antes da construção do grafo.

A priorização das ocorrências foi incorporada ao modelo por meio da ordenação por severidade — Alta, Média e Baixa — antes da execução do SSP. Um filtro de distância máxima configurável pelo operador via front-end, separado por grupo de recurso (aéreo e terrestre), impede que clusters operacionalmente inviáveis sejam considerados na alocação.

Do ponto de vista conceitual, a formulação atende a critérios importantes: trata-se de um **problema de custo mínimo**, modelado como **fluxo em rede**, sem o uso de variáveis binárias. Todas as decisões são representadas por variáveis de fluxo inteiras, cuja integralidade é garantida teoricamente pelo Teorema da Integralidade de Fluxo.

**Representação em Grafo do Problema**

O problema é modelado como um grafo bipartido direcionado, no qual os nós de um lado representam os clusters de rastreadores e os nós do outro representam as UPs com foco de incêndio ativo. As arestas conectam pares cluster–UP dentro do raio máximo configurado, carregando o custo logístico calculado pela distância Haversine entre o centroide do cluster e a UP.

<br>
<div align="center">
<sub>Figura 2 - Representação da Instância</sub>
<img src="assets/img2ModelagemMat.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

#### Fundamentação e Escolha de Algoritmos Clássicos

A resolução do modelo foi fundamentada exclusivamente em **algoritmos clássicos de grafos**, amplamente consolidados na literatura de Pesquisa Operacional. A opção por algoritmos clássicos, como o **Successive Shortest Paths** e o **Network Simplex**, foi uma decisão metodológica consciente e estratégica, que permite validar a correção do modelo antes de explorar abordagens mais complexas.

**Successive Shortest Paths**

O algoritmo **Successive Shortest Paths (SSP)** resolve problemas de Fluxo de Custo Mínimo por meio da identificação iterativa de caminhos de menor custo no grafo residual. No contexto deste trabalho, como cada rastreador é uma unidade indivisível, o fluxo por aresta é sempre 0 ou 1 por iteração — o algoritmo aloca um rastreador por vez, em ordem de proximidade, respeitando a prioridade por severidade das ocorrências. Sua complexidade polinomial O(D × C × U) o torna adequado para aplicações operacionais em tempo real.

**Network Simplex**

O **Network Simplex** é uma especialização do método Simplex para problemas de fluxo em redes, operando sobre árvores geradoras que representam soluções básicas viáveis. Escolhido como abordagem complementar por sua robustez em problemas de grande escala, sua implementação está em andamento para comparação de desempenho com o SSP.

#### Desenvolvimento Computacional

O sistema foi implementado em Java, estruturado em dois módulos Maven: `dominio`, com as classes de negócio, e `grafo_alg1`, com a implementação do SSP e toda a infraestrutura do grafo.

O pré-processamento dos rastreadores é realizado pelo algoritmo **DBSCAN** (Ester et al., 1996), com raio de 5 km e mínimo de 2 pontos. Rastreadores isolados são encapsulados em clusters individuais. O DBSCAN é executado uma única vez ao iniciar o sistema.

O grafo bipartido é construído pelo `ConstrutorGrafo`, que aceita um mapa de distância máxima por grupo de recurso configurado pelo operador. Arestas entre clusters e UPs só são criadas quando a distância está dentro do limite — se nenhum cluster está dentro do raio, a ocorrência é classificada como não atendida. As ocorrências são ordenadas por severidade antes da construção do grafo.

O `ResultadoAlocacao` expõe métodos de classificação do atendimento (totalmente atendido, parcialmente atendido e não atendido) e de agregação hierárquica por UP, fazenda, núcleo e estado, para consumo pelo front-end.

#### Validação e Análise dos Resultados

A validação foi conduzida com ocorrências fixas e demandas geradas por semente determinística (42), garantindo reprodutibilidade. Os dados de Unidades Produtivas são reais (fornecidos pelo parceiro Suzano); os dados de rastreadores são sintéticos, gerados pelo grupo com coordenadas baseadas nas bases operacionais reais com variação aleatória de 1 a 8 km, pois os dados reais de localização individual de cada veículo não estavam disponíveis no momento da validação.


## Trabalhos Relacionados

Os incêndios florestais configuram-se como um dos principais desafios operacionais e ambientais da atualidade. De acordo com Santos et al. (2022), os incêndios são amplamente reconhecidos pelos impactos significativos à conservação da biodiversidade e da geodiversidade. Diante da necessidade de selecionar bases operacionais e distribuir recursos de forma eficiente, diversos estudos têm modelado problemas semelhantes utilizando algoritmos clássicos da teoria dos grafos (TEZCAN; EREN, 2025).

Os três trabalhos selecionados abordam, respectivamente, o algoritmo Network Simplex (Sahs, 2024), o algoritmo Successive Shortest Path (Wei et al., 2023) e a formulação de Minimum-Cost Circulation (Wang, Wang e Yu, 2019), todos inseridos na classe de algoritmos clássicos de otimização em redes.

### Trabalho 1: The Double-Pivot Network Simplex Method (Sahs, 2024)

O trabalho de Sahs (2024) investiga o desempenho computacional do algoritmo clássico Network Simplex aplicado ao problema de fluxo de custo mínimo em redes. O estudo parte do modelo tradicional de fluxo em rede, amplamente utilizado em contextos de transporte, logística e alocação de recursos, e concentra-se na estrutura algorítmica responsável pela atualização da base viável durante o processo de otimização.

Segundo Sahs (2024), a estratégia denominada *double-pivot*, modifica o processo de pivoteamento na árvore geradora básica do método. Enquanto o Network Simplex tradicional realiza atualizações locais na estrutura da solução, a abordagem proposta permite alterações mais amplas na base, com o objetivo de reduzir o número total de iterações necessárias até a convergência. O trabalho possui natureza predominantemente algorítmica e investiga propriedades estruturais do método, bem como seu comportamento computacional em instâncias de grande porte.

O presente projeto também se fundamenta na modelagem de um sistema real como um problema de fluxo em rede de custo mínimo. Em ambos os casos, o sistema é representado por um grafo direcionado no qual nós representam entidades operacionais e arcos representam possibilidades de deslocamento ou transferência sujeitas a custos e limites de capacidade. A variável de decisão corresponde à quantidade de recurso alocada em cada arco, modelada como fluxo. A estrutura matemática preserva integralmente as leis de conservação de fluxo, não emprega variáveis binárias e mantém uma formulação linear explícita com estrutura de rede.

A semelhança conceitual entre o artigo e o presente projeto é significativa. Ambos assumem que a decisão ótima emerge da redistribuição eficiente de fluxo em uma rede capacitada com custos associados ao transporte. A diferença fundamental reside no foco de cada estudo: o trabalho de Sahs (2024) O trabalho possui orientação teórica e computacional, focada em problemas sintéticos de fluxo de custo mínimo em redes, variando tamanho da rede, número de nós e arcos. Enquanto o presente projeto possui caráter aplicado, direcionado ao suporte à decisão em um sistema real.

A principal contribuição dessa dissertação de mestreado está na demonstração de que modificações estruturais no mecanismo de pivoteamento podem produzir ganhos mensuráveis de eficiência sem alterar a natureza clássica do algoritmo. Como limitação em relação ao presente projeto, observa-se que o modelo analisado não incorpora características operacionais específicas de sistemas reais complexos, como múltiplas categorias de recursos com comportamentos distintos ou critérios operacionais adicionais na tomada de decisão.

#### Modelagem Matemática do Trabalho 1

$$\min \sum_{(i,j)\in A} c_{ij} x_{ij}$$

$$\sum_{j:(i,j)\in A} x_{ij} - \sum_{j:(j,i)\in A} x_{ji} = b_i$$

$$0 \le x_{ij} \le u_{ij}$$

### Trabalho 2: Online Multiple Object Tracking Using Min-Cost Flow (Wei et al., 2023)

O trabalho de Wei et al. (2023) formula o problema de associação temporal de entidades como fluxo de custo mínimo, resolvido pelo Successive Shortest Path. A equivalência estrutural com o presente projeto é clara — ambos minimizam custo total global sob restrições de conservação de fluxo sem variáveis binárias. A diferença principal está no domínio: rastreamento visual versus alocação logística de recursos físicos.

#### Modelagem Matemática do Trabalho 2

$$\min \sum_{(i,j)\in A} c_{ij} x_{ij} \quad \text{s.a.} \quad \sum_{j} x_{ij} - \sum_{j} x_{ji} = b_i, \quad 0 \le x_{ij} \le u_{ij}$$

### Trabalho 3: Efficient Global Multi-object Tracking Under Minimum-cost Circulation Framework (Wang, Wang e Yu, 2019)

O trabalho de Wang, Wang e Yu (2019) utiliza circulação de custo mínimo para rastreamento global. Embora estruturalmente elegante, não foi priorizado no presente projeto porque a estrutura de circulação pressupõe equilíbrio global fechado de fluxo, enquanto o problema operacional possui fontes reais (clusters) e demandas explícitas (focos de incêndio).

#### Modelagem Matemática do Trabalho 3

$$\min \sum_{(i,j)\in A} c_{ij} x_{ij} \quad \text{s.a.} \quad \sum_{j:(i,j)\in A} x_{ij} - \sum_{j:(j,i)\in A} x_{ji} = 0, \quad 0 \le x_{ij} \le u_{ij}$$

### Comparação Geral

| Trabalho | Algoritmo | Pontos Positivos | Pontos Negativos |
| :--- | :--- | :--- | :--- |
| Sahs (2024) | Network Simplex (double-pivot) | Alta eficiência; Estrutura clássica; Fundamentação teórica sólida | Foco algorítmico; Sem múltiplas categorias de recursos |
| Wei et al. (2023) | Successive Shortest Path | Ótimo global garantido; Aplicação em sistema dinâmico real | Entidades homogêneas; Sem restrições operacionais físicas |
| Wang et al. (2019) | Minimum-Cost Circulation | Consistência global; Estrutura elegante | Menos interpretável para oferta/demanda explícitas |
| **Projeto Suzano** | **SSP (implementado); Network Simplex (previsto)** | Alta aderência operacional; Múltiplos tipos de recursos; Prioridade por severidade; Filtro de distância por grupo | Dados de rastreadores ainda sintéticos |
| Suzano Hoje | Decisão heurística | Flexibilidade; Rapidez decisória | Sem garantia de ótimo; Ausência de formalização |

### Considerações sobre a Escolha dos Algoritmos

Entre os três trabalhos analisados, apenas **Network Simplex** e **Successive Shortest Path** foram considerados adequados. A formulação de Minimum-Cost Circulation não foi priorizada porque o problema operacional possui fontes e demandas explícitas, ajustando-se mais naturalmente ao modelo clássico de fluxo de custo mínimo.


## Resultados

### Clusterização dos Rastreadores via DBSCAN

A execução do DBSCAN sobre os 541 rastreadores sintéticos de teste, com raio de 5 km e mínimo de 2 pontos por cluster, produziu **12 clusters**, cada um correspondendo a uma base operacional do parceiro. Nenhum rastreador foi descartado. A clusterização reduziu o número de nós de origem no grafo de 541 para 12 — redução de 97%.

### Priorização por Severidade e Filtro de Distância

As 10 ocorrências do cenário de validação receberam severidades geradas pela semente 42, resultando em 3 de Alta, 2 de Média e 5 de Baixa. O filtro de distância aplicado foi de 600 km para recursos aéreos e 400 km para terrestres, excluindo clusters operacionalmente inviáveis.

### Alocação pelo SSP

**Tabela 1 — Resumo do atendimento por tipo de recurso**

| Recurso | Estoque total | Alocado (dentro do raio) | Demanda total | OK | PARCIAL | ALERTA | Tempo |
|---|---|---|---|---|---|---|---|
| Avião | 19 | 17 | 25 | 5 | 5 | 0 | 72 ms |
| Veículo 4x4 | 44 | 35 | 64 | 1 | 9 | 0 | 25 ms |
| Veículo 4x2 | 46 | 37 | 67 | 2 | 8 | 0 | 18 ms |
| **Total** | **109** | **89** | **156** | **8** | **22** | **0** | **129 ms** |

O filtro excluiu 2 rastreadores de Avião além de 600 km e 9 rastreadores de cada tipo terrestre além de 400 km. Nenhuma ocorrência ficou completamente sem recursos (ALERTA = 0) porque todos os clusters tinham ao menos um rastreador de cada tipo dentro do raio configurado para as 10 UPs do cenário.

### Efeito do Filtro de Distância

Sem o filtro, T6CN e T6CV receberiam 2 aviões cada; com o filtro de 600 km, receberam apenas 1 — os rastreadores 190 (693 km de T6CN) e 191 (685 km de T6CV) foram excluídos. Para recursos terrestres, a restrição de 400 km impediu alocações de clusters distantes que antes compensavam a escassez local, reduzindo o total alocado de 44 para 35 no Veículo 4x4 e de 46 para 37 no Veículo 4x2.

### Agregações Hierárquicas

**Tabela 2 — Alocações por núcleo e estado (Avião)**

| Núcleo | Unidades | Estado | Unidades |
|---|---|---|---|
| CS1 | 2 | MS | 6 |
| MS1 | 2 | SP | 11 |
| MS2 | 2 | — | — |
| MS3 | 4 | — | — |
| MS6 | 4 | — | — |
| MS8 | 3 | — | — |


## Análise e Discussão

### Eficácia da Clusterização por DBSCAN

A aplicação do DBSCAN produziu resultados coerentes com a distribuição geográfica real das bases operacionais do parceiro. Os 12 clusters formados correspondem às 12 bases identificadas no xlsx original, indicando que o raio de 5 km capturou adequadamente a concentração natural dos recursos no território. A redução de 541 para 12 nós de origem representa ganho expressivo de eficiência sem comprometer a qualidade da solução — rastreadores dentro do mesmo cluster estão a menos de 5 km entre si, diferença operacionalmente irrelevante comparada aos deslocamentos de centenas de quilômetros.

### Comportamento do Filtro de Distância

O filtro de distância máxima introduz uma restrição operacional realista: recursos aéreos e terrestres têm alcances práticos diferentes, e alocar um veículo terrestre a 800 km de distância pode não ser viável operacionalmente. O filtro permite ao operador controlar esse trade-off via front-end — raios maiores aumentam o atendimento mas podem gerar alocações inviáveis; raios menores garantem viabilidade operacional mas aumentam o risco de ocorrências não atendidas.

No cenário de validação, o filtro de 400 km para terrestres reduziu em 9 unidades o total alocado de Veículo 4x4 e 4x2 em relação ao cenário sem filtro. Esse resultado demonstra que o sistema consegue equilibrar cobertura e viabilidade operacional de forma configurável.

### Comportamento do SSP com Prioridade por Severidade

A ordenação por severidade garantiu que T1CE, T2AC e T3BH (Alta) foram processadas primeiro. No cenário de validação, T3BB (Baixa, demanda 6 de Veículo 4x4) foi a única totalmente atendida — isso ocorreu porque sua demanda era menor que a oferta do cluster mais próximo, independente da ordem de prioridade. As ocorrências de Alta prioridade com demandas maiores (T1CE demanda 8, T6CN demanda 8) consumiram clusters próximos antes das de Baixa, que precisaram complementar com clusters mais distantes — exatamente o comportamento operacionalmente desejado.

Esse resultado é consistente com o descrito por Wei et al. (2023): o SSP garante ótimo global dado o conjunto de prioridades definidas.

### Limitações e Trabalhos Futuros

Os dados de rastreadores utilizados na validação são sintéticos. Quando os dados reais de localização de cada veículo estiverem disponíveis, espera-se que a clusterização produza resultados mais precisos, possivelmente com mais clusters ou configurações diferentes.

A comparação de desempenho entre SSP e Network Simplex está em andamento no módulo `grafo_alg2`. Essa comparação permitirá avaliar se as diferenças estruturais entre os algoritmos produzem diferenças mensuráveis de tempo ou qualidade de solução neste contexto específico.

A validação com a equipe operacional da Suzano, prevista como etapa subsequente, permitirá avaliar a coerência das alocações propostas com o processo decisório real e identificar restrições operacionais não contempladas na modelagem atual — como janelas de tempo de resposta, condições de acesso e disponibilidade sazonal de recursos.


## Referências Bibliográficas

ESTER, M. et al. A density-based algorithm for discovering clusters in large spatial databases with noise. In: PROCEEDINGS OF THE 2ND INTERNATIONAL CONFERENCE ON KNOWLEDGE DISCOVERY AND DATA MINING (KDD-96), 1996, Portland. Anais... AAAI Press, 1996. p. 226-231.

MUNDO LOGÍSTICA. Gigantes da logística: operação Suzano. Mundo Logística, 2024. Disponível em: https://mundologistica.com.br/noticias/gigantes-da-logistica-operacao-suzano. Acesso em: 2 mar. 2026.

SAHS, J. M. The Double-Pivot Network Simplex Method. 2024. 110 f. Dissertação (Mestrado em Matemática) – Graduate College, University of Nebraska at Omaha, Omaha, 2024. Disponível em: https://doi.org/10.13140/RG.2.2.18687.62882. Acesso em: 26 fev. 2026.

SANTOS, S. M. B. et al. Avaliação da regeneração da vegetação pós-incêndio no Parque Nacional da Chapada Diamantina do Brasil através de sensoriamento remoto. Physis Terrae - Revista Ibero-Afro-Americana de Geografia Física e Ambiente, v. 4, n. 1-2, p. 1-19, dez. 2022. Disponível em: https://doi.org/10.21814/physisterrae.4482. Acesso em: 26 fev. 2026.

TEZCAN, B.; EREN, T. Forest fire management and fire suppression strategies: a systematic literature review. Natural Hazards, v. 121, n. 9, p. 10485-10515, 2025. Disponível em: https://doi.org/10.1007/s11069-025-07227-x. Acesso em: 26 fev. 2026.

WANG, C.; WANG, Y.; YU, G. Efficient Global MOT Under Minimum-Cost Circulation Framework. IEEE Transactions on Pattern Analysis and Machine Intelligence, v. 44, n. 4, p. 1888-1904, abr. 2019. Disponível em: https://doi.org/10.1109/TPAMI.2020.3026257. Acesso em: 26 fev. 2026.

WEI, H. et al. Online Multiple Object Tracking Using Min-Cost Flow on Temporal Window for Autonomous Driving. World Electric Vehicle Journal, v. 14, n. 9, p. 245, set. 2023. Disponível em: https://doi.org/10.3390/wevj14090243. Acesso em: 26 fev. 2026.
