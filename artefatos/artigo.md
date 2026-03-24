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
- **Neo4j:** banco de dados, não relacional, orientado a grafos utilizado para modelagem e armazenamento das relações entre bases, focos de incêndio e recursos operacionais, permitindo consultas estruturadas sobre conexões e caminhos na rede;
- **Dados e informações:** Disponibilizados pela empresa parceira (Suzano), englobando coordenadas geográficas das Bases Florestais e Unidades de Produção (UPs) — empregadas no cálculo de distâncias e tempos de deslocamento —, a malha viária de acesso, que define as rotas possíveis entre bases e focos e determina os custos e capacidades das arestas do grafo, e os recursos disponíveis em cada base (caminhões-pipa, brigadistas e aeronaves), que representam a oferta operacional do modelo. Também foram utilizados o Incremento Médio Anual de madeira (IMA), como proxy do valor econômico das áreas afetadas na composição do índice de criticidade das UPs, variáveis ambientais como umidade, temperatura e velocidade do vento, que influenciam a severidade e o risco de propagação dos incêndios, e registros históricos de ocorrências, usados na calibração e validação dos cenários simulados.


Esses recursos possibilitam a modelagem, a implementação, execução de testes e a análise dos resultados obtidos.

### Métodos

A metodologia adotada neste trabalho foi concebida com o objetivo de estruturar a solução de um problema real de tomada de decisão operacional enfrentado pela empresa parceira. O método foi organizado em quatro etapas principais: (i) definição do problema e modelagem matemática, (ii) escolha e fundamentação dos algoritmos de otimização, (iii) desenvolvimento computacional e (iv) validação preliminar dos resultados.

A construção metodológica foi guiada por critérios clássicos da Pesquisa Operacional e da Teoria dos Grafos, priorizando soluções bem fundamentadas teoricamente, interpretáveis e comparáveis, antes da adoção de abordagens mais complexas ou heurísticas.


#### Definição do Problema e Abordagem Matemática

A empresa parceira enfrenta um desafio recorrente na tomada de decisão sobre qual base operacional deve responder a um foco de incêndio florestal. Cada ocorrência pode ser atendida por caminhões, aeronaves ou ambos, não havendo a obrigatoriedade de que uma única base seja responsável pelo combate. A decisão ideal depende de fatores como a intensidade do incêndio, a localização geográfica, a acessibilidade da área e o risco de propagação.

Esse cenário foi traduzido para uma formulação matemática por meio de um **modelo de Fluxo de Custo Mínimo em redes**, no qual a alocação de recursos é representada como um fluxo que parte de múltiplas origens (bases operacionais) em direção a múltiplos destinos (UPs com ocorrência ativa). A escolha por um modelo de fluxo em rede mostrou-se particularmente adequada por permitir a representação explícita de restrições de disponibilidade, demandas, capacidades das rotas e custos associados ao deslocamento.

A modelagem foi estruturada sobre um grafo bipartido direcionado, no qual cada aresta representa uma rota potencial entre uma base e uma UP, carregando um custo logístico agregado. Esse custo reflete aspectos operacionais reais, como tempo de deslocamento, distância geográfica e confiabilidade da rota, todos devidamente normalizados para permitir a comparação entre alternativas.

A priorização das UPs foi incorporada ao modelo por meio de um índice de criticidade que combina a severidade do incêndio, o valor estimado da madeira e a idade da área de plantio. Esse índice atua como um peso estratégico no modelo, penalizando matematicamente o não atendimento de UPs mais críticas quando os recursos disponíveis são insuficientes para cobrir todas as ocorrências simultaneamente.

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

A resolução do modelo foi fundamentada exclusivamente em **algoritmos clássicos de grafos**, amplamente consolidados na literatura de Pesquisa Operacional. A opção por algoritmos clássicos, como o **Successive Shortest Paths** e o **Network Simplex**, foi uma decisão metodológica consciente e estratégica.

Antes de explorar abordagens mais recentes, heurísticas ou híbridas, é essencial compreender profundamente os fundamentos algorítmicos do problema. O domínio desses métodos clássicos permite não apenas validar a correção e o comportamento do modelo, mas também estabelecer uma base sólida para, futuramente, incorporar novas abordagens, comparar resultados e avaliar ganhos reais de desempenho ou qualidade de solução.

Além disso, o uso de algoritmos clássicos atende diretamente aos critérios estabelecidos para o trabalho: os métodos selecionados resolvem explicitamente problemas de custo mínimo, operam sobre modelos de fluxo em rede, não utilizam variáveis binárias, não caracterizam formulações ILP/MILP e são amplamente reconhecidos e documentados na literatura.

**Successive Shortest Paths**

O algoritmo **Successive Shortest Paths (SSP)** resolve problemas de Fluxo de Custo Mínimo por meio da identificação iterativa de caminhos de menor custo no grafo residual. A cada iteração, o algoritmo envia fluxo pelo caminho mais barato disponível, atualizando o grafo até que as demandas sejam atendidas ou a oferta se esgote.

No contexto deste trabalho, o SSP se encaixa naturalmente na estrutura do problema, pois explora diretamente o grafo bipartido construído na modelagem. A penalização do não atendimento das UPs é incorporada por meio de custos adicionais, permitindo que o algoritmo decida, de forma ótima, quais demandas devem ser priorizadas quando os recursos são limitados.

A principal vantagem do SSP reside em sua simplicidade conceitual aliada a uma base teórica sólida. Além disso, sua complexidade polinomial o torna adequado para aplicações operacionais, inclusive em cenários com múltiplas ocorrências simultâneas.

**Network Simplex**

O **Network Simplex** é uma especialização do método Simplex para problemas de fluxo em redes. Diferentemente do SSP, ele opera sobre árvores geradoras que representam soluções básicas viáveis, explorando de forma eficiente a estrutura do grafo.

A escolha do Network Simplex como abordagem complementar se justifica por sua robustez e eficiência em problemas de grande escala, além de sua capacidade de garantir soluções globalmente ótimas para problemas de fluxo de custo mínimo. No contexto deste trabalho, o algoritmo é particularmente relevante por lidar de forma eficaz com múltiplas origens, múltiplos destinos, custos nas arestas e restrições de capacidade.

Assim como no SSP, a integralidade das soluções é garantida teoricamente, o que assegura a viabilidade operacional sem a necessidade de variáveis binárias.


#### Desenvolvimento Computacional

A etapa de desenvolvimento computacional será realizada posteriormente, com implementação prevista em Java. O sistema será estruturado segundo princípios de Programação Orientada a Objetos, com separação clara entre as camadas de modelagem do grafo, cálculo de custos e prioridades, execução dos algoritmos de fluxo, integração com o banco de dados e interface.

A implementação será projetada para permitir comparações diretas entre diferentes algoritmos clássicos, reforçando o caráter experimental e analítico do trabalho.


#### Validação e Análise dos Resultados

A validação inicial do modelo será conduzida por meio de cenários simulados, nos quais serão avaliados diferentes níveis de disponibilidade de recursos, padrões de demanda e configurações de prioridade. Em uma etapa posterior, pretende-se realizar testes exploratórios com a equipe da empresa parceira, visando avaliar a coerência das soluções propostas e sua aderência ao processo decisório real.

Os resultados serão analisados sob três perspectivas complementares: consistência matemática das soluções, eficiência computacional dos algoritmos e aplicabilidade prática no contexto operacional estudado.


## Trabalhos Relacionados

Os incêndios florestais configuram-se como um dos principais desafios operacionais e ambientais da atualidade. De acordo com Santos et al. (2022), os incêndios são amplamente reconhecidos pelos impactos significativos à conservação da biodiversidade e da geodiversidade. Nesse contexto, além da dimensão ecológica, destaca-se o desafio operacional associado à necessidade de decisões rápidas e eficientes quanto à alocação de equipes, veículos e aeronaves no combate aos focos ativos.

Diante da necessidade de selecionar bases operacionais e distribuir recursos de forma eficiente, diversos estudos têm modelado problemas semelhantes utilizando algoritmos clássicos da teoria dos grafos, especialmente em contextos de logística, transporte e resposta a emergências. Tais abordagens permitem representar bases, focos e rotas como nós e arestas em uma rede, viabilizando a aplicação de algoritmos como fluxo de custo mínimo, caminhos mínimos e circulação de custo mínimo para apoiar a tomada de decisão (TEZCAN, et al. 2025).

A seleção dos trabalhos analisados nesta seção foi realizada por meio de buscas nas bases Google Scholar, arXiv e repositórios institucionais de universidades, priorizando artigos científicos recentes e disponíveis integralmente. Todos os artigos podem ser encontrados pelo Google Scholar. Foram utilizadas as seguintes palavras-chave em português e inglês: **alocação de recursos em incêndios florestais, otimização de despacho em emergências, fluxo em rede, fluxo de custo mínimo, circulação de custo mínimo, logística de emergência, otimização em grafos, logística de incêndios florestais e algoritmos de fluxo em rede.**


Os três trabalhos selecionados foram: Sahs (2024), desenvolvido no âmbito do programa de pós-graduação em Matemática da University of Nebraska Omaha e disponibilizado em seu repositório institucional; Wei et al. (2023), publicado na revista científica World Electric Vehicle Journal (MDPI)indexado em bases acadêmicas como Semantic Scholar, periódico internacional com processo de revisão por pares; e Wang, Wang e Yu (2019) disponibilizado na plataforma arXiv, publicado na IEEE Transactions on Pattern Analysis and Machine Intelligence, uma das principais revistas científicas da área de computação, igualmente revisada por pares.
Os trabalhos abordam, respectivamente, o algoritmo Network Simplex, o algoritmo Successive Shortest Path e a formulação de Minimum-Cost Circulation, todos inseridos na classe de algoritmos clássicos de otimização em redes.

As citações ao longo do texto são apresentadas de forma indireta, conforme recomendação da ABNT, preservando a autoria intelectual das ideias. Os respectivos DOIs (Digital Object Identifier) são informados nas referências bibliográficas, conforme padrão normativo, garantindo rastreabilidade e autenticidade das fontes.


### Trabalho 1: The Double-Pivot Network Simplex Method - Network Simplex (Sahs, 2024)

O trabalho de Sahs (2024) investiga o desempenho computacional do algoritmo clássico Network Simplex aplicado ao problema de fluxo de custo mínimo em redes. O estudo parte do modelo tradicional de fluxo em rede, amplamente utilizado em contextos de transporte, logística e alocação de recursos, e concentra-se na estrutura algorítmica responsável pela atualização da base viável durante o processo de otimização.

Segundo Sahs (2024), a estratégia denominada *double-pivot*, modifica o processo de pivoteamento na árvore geradora básica do método. Enquanto o Network Simplex tradicional realiza atualizações locais na estrutura da solução, a abordagem proposta permite alterações mais amplas na base, com o objetivo de reduzir o número total de iterações necessárias até a convergência. O trabalho possui natureza predominantemente algorítmica e investiga propriedades estruturais do método, bem como seu comportamento computacional em instâncias de grande porte.

O presente projeto também se fundamenta na modelagem de um sistema real como um problema de fluxo em rede de custo mínimo. Em ambos os casos, o sistema é representado por um grafo direcionado no qual nós representam entidades operacionais e arcos representam possibilidades de deslocamento ou transferência sujeitas a custos e limites de capacidade. A variável de decisão corresponde à quantidade de recurso alocada em cada arco, modelada como fluxo. A estrutura matemática preserva integralmente as leis de conservação de fluxo, não emprega variáveis binárias e mantém uma formulação linear explícita com estrutura de rede.

A semelhança conceitual entre o artigo e o presente projeto é significativa. Ambos assumem que a decisão ótima emerge da redistribuição eficiente de fluxo em uma rede capacitada com custos associados ao transporte. A diferença fundamental reside no foco de cada estudo: o trabalho de Sahs (2024) O trabalho possui orientação teórica e computacional, focada em problemas sintéticos de fluxo de custo mínimo em redes, variando tamanho da rede, número de nós e arcos. Enquanto o presente projeto possui caráter aplicado, direcionado ao suporte à decisão em um sistema real.

A principal contribuição deste arquivo está na demonstração de que modificações estruturais no mecanismo de pivoteamento podem produzir ganhos mensuráveis de eficiência sem alterar a natureza clássica do algoritmo. Como limitação em relação ao presente projeto, observa-se que o modelo analisado não incorpora características operacionais específicas de sistemas reais complexos, como múltiplas categorias de recursos com comportamentos distintos ou critérios operacionais adicionais na tomada de decisão.

#### Modelagem Matemática do Trabalho 1

O problema é formulado como um fluxo de custo mínimo em uma rede direcionada $G = (N, A)$. Cada arco $(i,j) \in A$ possui capacidade superior $u_{ij}$, custo unitário $c_{ij}$ e variável de decisão $x_{ij}$.

A função objetivo é dada por:

$$
\min \sum_{(i,j)\in A} c_{ij} x_{ij}
$$

As restrições de conservação de fluxo em cada nó $i \in N$ são:

$$
\sum_{j:(i,j)\in A} x_{ij} - \sum_{j:(j,i)\in A} x_{ji} = b_i
$$

Os fluxos respeitam as capacidades dos arcos:

$$
0 \le x_{ij} \le u_{ij}
$$

A solução ótima é obtida por meio do algoritmo Network Simplex, que mantém uma árvore básica viável e realiza pivoteamentos sucessivos até atingir a otimalidade, quando não existem arcos não básicos com custo reduzido negativo.


### Trabalho 2: Online Multiple Object Tracking Using Min-Cost Flow on Temporal Window for Autonomous Driving - Successive Shortest Path (Wei et al., 2023)

O trabalho de Wei et al. (2023) formula o problema de associação temporal de entidades observadas como um problema de fluxo de custo mínimo em rede. O estudo é motivado pela necessidade de manter a consistência de rastreamento ao longo do tempo em sistemas dinâmicos, sendo o problema representado por uma rede expandida temporalmente, em que cada arco representa uma possível associação entre estados consecutivos.

Conforme Wei et al. (2023), a solução de otimização é obtida por meio do algoritmo clássico Successive Shortest Path. O método constrói iterativamente uma solução ótima, enviando fluxo ao longo de caminhos de custo mínimo na rede residual até que não existam melhorias adicionais possíveis. O algoritmo opera diretamente sobre a estrutura do grafo, atualizando custos reduzidos e capacidades residuais a cada iteração, mantendo-se estritamente dentro da classe de algoritmos clássicos de otimização em redes.

A estrutura matemática do artigo apresenta elevada convergência com a modelagem adotada no presente projeto. Em ambos os casos, o sistema é representado como uma rede capacitada com custos associados aos arcos, e a decisão ótima corresponde à configuração de fluxo que minimiza o custo total global sob restrições de conservação de fluxo. A formulação, não utiliza variáveis binárias como elemento central da solução e preserva explicitamente a estrutura de grafo.

Apesar da diferença de domínio de aplicação, a equivalência estrutural entre os modelos é clara. Ambos tratam da alocação ótima de entidades ao longo de uma rede com restrições físicas e custos operacionais. A diferença principal reside no tipo de entidade modelada e na interpretação do fluxo, enquanto a estrutura matemática e o mecanismo de solução permanecem essencialmente idênticos.

O artigo apresenta como principal contribuição a demonstração de que um algoritmo clássico de fluxo de custo mínimo pode ser aplicado com sucesso em um sistema real dinâmico, preservando a eficiência computacional e a consistência global da solução. O método fornece uma solução ótima em termos de custo global, evitando decisões locais inconsistentes.

Em relação ao presente projeto, a principal limitação do trabalho reside na ausência de características operacionais específicas de sistemas de alocação de recursos físicos. O modelo considera entidades homogêneas e não incorpora explicitamente múltiplas categorias de recursos com restrições operacionais distintas. Além disso, o foco do estudo está na consistência de associação temporal, e não no planejamento operacional de deslocamentos.

#### Modelagem Matemática do Trabalho 2

O sistema é representado por uma rede temporal direcionada $G = (N, A)$, na qual cada arco representa uma transição possível entre estados consecutivos. A variável de decisão $x_{ij}$ representa o fluxo associado à transição entre os nós $i$ e $j$.

A função objetivo é:

$$
\min \sum_{(i,j)\in A} c_{ij} x_{ij}
$$

As restrições de conservação de fluxo são:

$$
\sum_{j} x_{ij} - \sum_{j} x_{ji} = b_i
$$

Os limites de capacidade são:

$$
0 \le x_{ij} \le u_{ij}
$$

A solução é obtida iterativamente pelo algoritmo Successive Shortest Path, que envia fluxo ao longo de caminhos de custo mínimo na rede residual até que não existam caminhos com custo reduzido negativo.



### Trabalho 3: Efficient Global Multi-object Tracking Under Minimum-cost Circulation Framework - Minimum-Cost Circulation (Wang, Wang e Yu, 2019)

O trabalho de Wang, Wang e Yu (2019) formula o problema de rastreamento global de múltiplos objetos como um problema de **circulação de custo mínimo** em rede. O estudo parte da modelagem clássica de fluxo em redes, porém utiliza a estrutura de *minimum-cost circulation* para garantir consistência global ao longo do tempo, eliminando a necessidade de fontes e sumidouros explícitos tradicionais.

Segundo Wang, Wang e Yu (2019), o sistema é representado por um grafo direcionado expandido temporalmente, no qual cada detecção corresponde a nós conectados por arcos que representam possíveis associações entre estados consecutivos. Custos são atribuídos com base em similaridade, probabilidade ou consistência temporal. A solução ótima é obtida por meio de algoritmos clássicos de fluxo de custo mínimo aplicados à formulação de circulação, explorando propriedades estruturais da rede para garantir eficiência computacional.

A convergência conceitual com o presente projeto é elevada. Em ambos os casos, o sistema é modelado como uma rede capacitada com custos associados aos arcos, e a decisão ótima emerge da redistribuição de fluxo que minimiza o custo total global sob restrições de conservação. A formulação é linear e preserva integralmente a estrutura de grafo.

A principal diferença reside na natureza do problema. O artigo possui foco em consistência global de rastreamento visual, enquanto o presente projeto trata da alocação operacional de recursos físicos (caminhões, brigadistas e aeronaves) para combate a incêndios florestais. No artigo, o fluxo representa associações entre detecções; no projeto, o fluxo representa deslocamento efetivo de recursos.

A principal contribuição do trabalho está na demonstração de que a formulação de circulação de custo mínimo garante solução global consistente e computacionalmente eficiente. Contudo, para o problema da Suzano, essa abordagem não foi selecionada entre as duas modelagens principais porque a estrutura de circulação pressupõe equilíbrio global fechado de fluxo, enquanto o problema operacional possui fontes reais (bases) e demandas explícitas (focos de incêndio). A formulação clássica de fluxo de custo mínimo com oferta e demanda explícitas mostrou-se mais natural e interpretável para o contexto logístico do projeto.


#### Modelagem Matemática do Trabalho 3

A rede é representada por $G = (N, A)$. Cada arco $(i,j) \in A$ possui custo unitário $c_{ij}$ e capacidade $u_{ij}$. A variável de decisão contínua é $x_{ij}$.

A função objetivo é:

$$
\min \sum_{(i,j)\in A} c_{ij} x_{ij}
$$

Como se trata de um problema de circulação, as restrições de conservação de fluxo são:

$$
\sum_{j:(i,j)\in A} x_{ij} - \sum_{j:(j,i)\in A} x_{ji} = 0, \quad \forall i \in N
$$

Os limites de capacidade são:

$$
0 \le x_{ij} \le u_{ij}
$$

A solução é obtida por algoritmos clássicos de fluxo de custo mínimo aplicados à estrutura de circulação, explorando propriedades de rede para garantir eficiência computacional.


### Comparação Geral entre os Trabalhos e o Projeto

| Trabalho | Nome do Artigo | Algoritmo Utilizado | Tipo de Problema | Estrutura de Rede | Pontos Positivos | Pontos Negativos |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Trabalho 1** | Sahs (2024) – Network Simplex with Double Pivot | Network Simplex (variante double-pivot) | Fluxo de custo mínimo em redes | Grafo direcionado com capacidades e custos | Alta eficiência computacional; Estrutura clássica consolidada; Formulação linear contínua; Forte fundamentação teórica | Foco predominantemente algorítmico; Não incorpora múltiplas categorias de recursos operacionais; Pouca ênfase em aplicação logística real |
| **Trabalho 2** | Wei et al. (2023) – Successive Shortest Path for Temporal Association | Successive Shortest Path | Associação temporal global como fluxo de custo mínimo | Rede expandida no tempo | Garantia de ótimo global; Aplicação bem-sucedida em sistema dinâmico; Estrutura clássica preservada; Implementação eficiente | Modela entidades homogêneas; Foco em rastreamento e não em alocação logística; Não trata restrições operacionais físicas complexas |
| **Trabalho 3** | Wang, Wang e Yu – Efficient Global Multi-object Tracking Under Minimum-cost Circulation Framework | Algoritmo clássico de Minimum-Cost Circulation | Rastreamento global de múltiplos objetos via circulação de custo mínimo | Rede com circulação fechada (sem fonte/sumidouro explícito) | Consistência global garantida; Estrutura matemática elegante; Eficiência computacional; Forte coerência estrutural | Estrutura menos interpretável para problemas com oferta e demanda explícitas; Não modela consumo real de recursos; Menor aderência a problemas logísticos com origens e destinos definidos |
| **Projeto Suzano** | Modelo de Alocação Ótima de Recursos para Combate a Incêndios | Network Simplex ou Successive Shortest Path | Alocação ótima de caminhões, brigadistas e aeronaves minimizando custo e tempo de resposta | Grafo direcionado com oferta (bases) e demanda (focos) explícitas | Alta aderência operacional; Representação clara de oferta e demanda; Permite múltiplos tipos de recursos; Aplicação direta em sistema real | Modelagem depende de qualidade dos dados; Pode exigir extensões para múltiplos períodos e replanejamento dinâmico |
| **Suzano Hoje** | Processo Operacional Atual de Alocação | Decisão heurística baseada em experiência | Deslocamento de recursos para focos de incêndio | Não formalizada matematicamente | Flexibilidade operacional; Rapidez decisória; Baseado em experiência prática | Não garante ótimo global; Possível alocação ineficiente; Ausência de formalização matemática; Difícil mensuração de custo ótimo |



### Considerações sobre a Escolha dos Algoritmos

Entre os três trabalhos analisados, apenas dois foram considerados mais adequados para fundamentar a modelagem matemática do problema da empresa parceira:

- **Network Simplex**
- **Successive Shortest Path**

A formulação de **Minimum-Cost Circulation** (Trabalho 3, Efficient Global Multi-object Tracking Under Minimum-cost Circulation Framework), embora estruturalmente elegante e matematicamente consistente, não foi priorizada na modelagem adotada. Isso ocorre porque o problema operacional em questão apresenta fontes e demandas explícitas, correspondentes às bases operacionais e aos focos de incêndio, respectivamente, o que se ajusta de maneira mais natural ao modelo clássico de fluxo de custo mínimo com oferta e demanda definidas. Além disso, a interpretação operacional torna-se mais direta quando há uma separação clara entre nós de origem (bases) e nós de destino (focos), permitindo associar o fluxo à movimentação efetiva de recursos físicos.

Por outro lado, a formulação de circulação pressupõe um equilíbrio global fechado de fluxo, característica mais apropriada a problemas de consistência interna, como o rastreamento de objetos, do que a contextos logísticos que envolvem consumo real e deslocamento físico de recursos. Dessa forma, os algoritmos Network Simplex e Successive Shortest Path apresentaram maior aderência estrutural, clareza interpretativa e compatibilidade com a dinâmica operacional do projeto, justificando sua priorização na modelagem matemática proposta.

## Referências Bibliográficas

MUNDO LOGÍSTICA. Gigantes da logística: operação Suzano. Mundo Logística, 2024. Disponível em: https://mundologistica.com.br/noticias/gigantes-da-logistica-operacao-suzano
. Acesso em: 2 mar. 2026.

SAHS, J. M. The Double-Pivot Network Simplex Method. 2024. 110 f. Dissertação (Mestrado em Matemática ) – Graduate College, University of Nebraska at Omaha, Omaha, 2024. Disponível em: https://doi.org/10.13140/RG.2.2.18687.62882. Acesso em: 26 fev. 2026.

SANTOS, S. M. B. et al. Avaliação da regeneração da vegetação pós-incêndio no Parque Nacional da Chapada Diamantina do Brasil através de sensoriamento remoto. Physis Terrae - Revista Ibero-Afro-Americana de Geografia Física e Ambiente, v. 4, n. 1-2, p. 1-19, dez. 2022. Disponível em: https://doi.org/10.21814/physisterrae.4482. Acesso em: 26 fev. 2026.

TEZCAN, B.; EREN, T. Forest fire management and fire suppression strategies: a systematic literature review. Natural Hazards, v. 121, n. 9, p. 10485-10515, 2025. Disponível em: https://doi.org/10.1007/s11069-025-07227-x. Acesso em: 26 fev. 2026.

WANG, C.; WANG, Y.; YU, G. Efficient Global MOT Under Minimum-Cost Circulation Framework. IEEE Transactions on Pattern Analysis and Machine Intelligence, v. 44, n. 4, p. 1888-1904, abr. 2019. Disponível em: https://doi.org/10.1109/TPAMI.2020.3026257. Acesso em: 26 fev. 2026.

WEI, H. et al. Online Multiple Object Tracking Using Min-Cost Flow on Temporal Window for Autonomous Driving. World Electric Vehicle Journal, v. 14, n. 9, p. 245, set. 2023. Disponível em: https://doi.org/10.3390/wevj14090243. Acesso em: 26 fev. 2026.

