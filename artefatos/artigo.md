# Apagrafos

**Autores:**
- Anne Esther Lins Figueirôa
- Antônio Augusto Tavares Ribeiro André
- Bruno Gabriel Giordano Guilherme Kadayan
- Eduardo Jesus Tavares Sant'Anna
- João Vitor Furtado de Freitas
- Luiz Gustavo Borges Oliveira
- Raiane Araujo Brandão
- Vinícius de Castro Cadena

## Materiais e métodos 
Nesta seção, são descritos os materiais e métodos empregados na construção da solução proposta. A organização foi estruturada em duas partes principais: 

(i) infraestrutura e recursos técnicos utilizados no desenvolvimento, compreendendo as ferramentas computacionais, ambiente de programação, banco de dados e instrumentos de apoio empregados na implementação do sistema;

(ii) procedimentos metodológicos adotados, incluindo a formulação matemática do problema de alocação de recursos como um modelo de fluxo em rede de custo mínimo, sua implementação algorítmica, integração ao sistema computacional e estratégia de validação por meio de cenários simulados e análise de desempenho.

### Materiais
Os materiais utilizados concentram-se em ferramentas computacionais e bases de dados necessárias para o desenvolvimento e teste do modelo matemático e do sistema implementado. Entre os principais recursos empregados, destacam-se:
- **Visual Studio Code** – IDE utilizada para o desenvolvimento e organização do sistema em linguagem Java, permitindo versionamento, testes e estruturação modular do código;
- **Java (OpenJDK 11.0.28 – Temurin 11.0.28+6, 64-Bit Server VM)** – linguagem escolhida para implementação da solução computacional, utilizada na modelagem dos algoritmos, estruturas de dados e regras de negócio do sistema;
- **Neo4j** – banco de dados, não relacional, orientado a grafos utilizado para modelagem e armazenamento das relações entre bases, focos de incêndio e recursos operacionais, permitindo consultas estruturadas sobre conexões e caminhos na rede;
- **Planilhas auxiliares** – utilizadas para orientação e modelagem do projeto.

Esses recursos possibilitam a modelagem, implementação, execução de testes e análise dos resultados obtidos.

### Métodos

A metodologia adotada neste trabalho foi concebida com o objetivo de estruturar a solução de um problema real de tomada de decisão operacional enfrentado pela empresa parceira. O método foi organizado em quatro etapas principais: (i) definição do problema e modelagem matemática, (ii) escolha e fundamentação dos algoritmos de otimização, (iii) desenvolvimento computacional e (iv) validação preliminar dos resultados.

A construção metodológica foi guiada por critérios clássicos da Pesquisa Operacional e da Teoria dos Grafos, priorizando soluções bem fundamentadas teoricamente, interpretáveis e comparáveis, antes da adoção de abordagens mais complexas ou heurísticas.


#### Definição do Problema e Abordagem Matemática

A empresa parceira enfrenta um desafio recorrente na tomada de decisão sobre qual base operacional deve responder a um foco de incêndio florestal. Cada ocorrência pode ser atendida por caminhões, aeronaves ou ambos, não havendo a obrigatoriedade de que uma única base seja responsável pelo combate. A decisão ideal depende de fatores como intensidade do incêndio, localização geográfica, acessibilidade da área e risco de propagação.

Esse cenário foi traduzido para uma formulação matemática por meio de um **modelo de Fluxo de Custo Mínimo em redes**, no qual a alocação de recursos é representada como um fluxo que parte de múltiplas origens (bases operacionais) em direção a múltiplos destinos (UPs com ocorrência ativa). A escolha por um modelo de fluxo em rede se mostrou particularmente adequada por permitir a representação explícita de restrições de disponibilidade, demandas, capacidades das rotas e custos associados ao deslocamento.

A modelagem foi estruturada sobre um grafo bipartido direcionado, no qual cada aresta representa uma rota potencial entre uma base e uma UP, carregando um custo logístico agregado. Esse custo reflete aspectos operacionais reais, como tempo de deslocamento, distância geográfica e confiabilidade da rota, todos devidamente normalizados para permitir comparação entre alternativas.

A priorização das UPs foi incorporada ao modelo por meio de um índice de criticidade que combina severidade do incêndio, valor estimado da madeira e idade da área de plantio. Esse índice atua como um peso estratégico no modelo, penalizando matematicamente o não atendimento de UPs mais críticas quando os recursos disponíveis são insuficientes para cobrir todas as ocorrências simultaneamente.

A função objetivo do modelo equilibra, portanto, dois aspectos centrais da tomada de decisão: a minimização do custo logístico total das alocações realizadas e a minimização do déficit de atendimento ponderado pela prioridade das UPs. Esse equilíbrio é controlado por um parâmetro de ponderação, permitindo ajustar o comportamento do modelo conforme a estratégia operacional desejada.

Do ponto de vista conceitual, a formulação atende a critérios importantes definidos para o trabalho: trata-se de um **problema de custo mínimo**, modelado como **fluxo em rede**, sem o uso de variáveis binárias. Todas as decisões são representadas por variáveis de fluxo inteiras, cuja integralidade é garantida teoricamente pelo Teorema da Integralidade de Fluxo, dado que capacidades e demandas são discretas.

Os detalhes formais da modelagem matemática — incluindo definição completa de conjuntos, variáveis, parâmetros, função objetivo e restrições — estão apresentados em `modelagem_matematica.md`.


**Representação em Grafo do Problema**

A representação em grafo desempenha papel central na metodologia adotada. O problema é modelado como um grafo bipartido direcionado, no qual os nós de um lado representam as bases operacionais e os nós do outro representam as UPs com foco de incêndio ativo. As arestas conectam todas as combinações possíveis entre bases e UPs, refletindo a possibilidade de envio de recursos por diferentes rotas.

Essa estrutura gráfica não apenas facilita a visualização do problema, como também viabiliza a aplicação direta de algoritmos clássicos de otimização em redes, garantindo coerência entre a modelagem matemática e a estratégia de resolução.

<br>
<div align="center">
<sub>Figura 2 - Representação Instância</sub>
<img src="assets/img2ModelagemMat.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br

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

Assim como no SSP, a integralidade das soluções é garantida teoricamente, o que assegura viabilidade operacional sem a necessidade de variáveis binárias.


#### Desenvolvimento Computacional

A etapa de desenvolvimento computacional será realizada posteriormente, com implementação prevista em Java. O sistema será estruturado segundo princípios de Programação Orientada a Objetos, com separação clara entre camadas de modelagem do grafo, cálculo de custos e prioridades, execução dos algoritmos de fluxo, integração com banco de dados e interface.

A implementação será projetada para permitir comparações diretas entre diferentes algoritmos clássicos, reforçando o caráter experimental e analítico do trabalho.


#### Validação e Análise dos Resultados

A validação inicial do modelo será conduzida por meio de cenários simulados, nos quais serão avaliados diferentes níveis de disponibilidade de recursos, padrões de demanda e configurações de prioridade. Em uma etapa posterior, pretende-se realizar testes exploratórios com a equipe da empresa parceira, visando avaliar a coerência das soluções propostas e sua aderência ao processo decisório real.

Os resultados serão analisados sob três perspectivas complementares: consistência matemática das soluções, eficiência computacional dos algoritmos e aplicabilidade prática no contexto operacional estudado.


## Trabalhos Relacionados

### Trabalho 1 - Network Simplex

O trabalho de Sahs (2024) investiga o desempenho computacional do
algoritmo clássico Network Simplex aplicado ao problema de fluxo de
custo mínimo em redes. O estudo parte do modelo tradicional de fluxo em
rede, amplamente utilizado em contextos de transporte, logística e
alocação de recursos, e concentra-se na estrutura algorítmica
responsável pela atualização da base viável durante o processo de
otimização.

O autor propõe uma estratégia denominada *double-pivot*, que modifica o
processo de pivoteamento na árvore geradora básica do método. Enquanto o
Network Simplex tradicional realiza atualizações locais na estrutura da
solução, a abordagem proposta permite alterações mais amplas na base,
com o objetivo de reduzir o número total de iterações necessárias até a
convergência. O trabalho possui natureza predominantemente algorítmica e
investiga propriedades estruturais do método, bem como seu comportamento
computacional em instâncias de grande porte.

O presente projeto também se fundamenta na modelagem de um sistema real
como um problema de fluxo em rede de custo mínimo. Em ambos os casos, o
sistema é representado por um grafo direcionado no qual nós representam
entidades operacionais e arcos representam possibilidades de
deslocamento ou transferência sujeitas a custos e limites de capacidade.
A variável de decisão corresponde à quantidade de recurso alocada em
cada arco, modelada como fluxo contínuo. A estrutura matemática preserva
integralmente as leis de conservação de fluxo, não emprega variáveis
binárias e mantém formulação linear explícita com estrutura de rede.

A convergência conceitual entre o artigo e o presente projeto é
significativa. Ambos assumem que a decisão ótima emerge da
redistribuição eficiente de fluxo em uma rede capacitada com custos
associados ao transporte. A diferença fundamental reside no foco de cada
estudo. O trabalho possui orientação teórica e computacional, enquanto o
presente projeto possui caráter aplicado, direcionado ao suporte à
decisão em sistema real.

A principal contribuição do artigo está na demonstração de que
modificações estruturais no mecanismo de pivoteamento podem produzir
ganhos mensuráveis de eficiência sem alterar a natureza clássica do
algoritmo. Como limitação em relação ao presente projeto, observa-se que
o modelo analisado não incorpora características operacionais
específicas de sistemas reais complexos, como múltiplas categorias de
recursos com comportamentos distintos ou critérios operacionais
adicionais na tomada de decisão.

#### Modelagem Matemática do Trabalho 1

O problema é formulado como um fluxo de custo mínimo em rede direcionada
$G = (N, A)$. Cada arco $(i,j) \in A$ possui capacidade superior
$u_{ij}$, custo unitário $c_{ij}$ e variável de decisão contínua
$x_{ij}$.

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

A solução ótima é obtida por meio do algoritmo Network Simplex, que
mantém uma árvore básica viável e realiza pivoteamentos sucessivos até atingir a otimalidade quando não existem arcos não básicos com custo reduzido negativo


### Trabalho 2 - Successive Shortest Path

O trabalho de Wei et al. (2023) formula o problema de associação temporal de entidades observadas como um problema de fluxo de custo mínimo em rede. O estudo é motivado pela necessidade de manter a consistência de rastreamento ao longo do tempo em sistemas dinâmicos, sendo o problema representado por uma rede expandida temporalmente em que cada arco representa uma possível associação entre estados consecutivos.

A solução de otimização é obtida por meio do algoritmo clássico Successive Shortest Path. O método constrói iterativamente uma solução ótima enviando fluxo ao longo de caminhos de custo mínimo na rede residual até que não existam melhorias adicionais possíveis. O algoritmo opera diretamente sobre a estrutura do grafo, atualizando custos reduzidos e capacidades residuais a cada iteração, mantendo-se estritamente dentro da classe de algoritmos clássicos de otimização em redes.

A estrutura matemática do artigo apresenta elevada convergência com a modelagem adotada no presente projeto. Em ambos os casos, o sistema é representado como uma rede capacitada com custos associados aos arcos, e a decisão ótima corresponde à configuração de fluxo que minimiza o custo total global sob restrições de conservação de fluxo. A formulação é contínua, não utiliza variáveis binárias como elemento central da solução e preserva explicitamente a estrutura de grafo.

Apesar da diferença de domínio de aplicação, a equivalência estrutural entre os modelos é clara. Ambos tratam da alocação ótima de entidades ao longo de uma rede com restrições físicas e custos operacionais. A diferença principal reside no tipo de entidade modelada e na interpretação do fluxo, enquanto a estrutura matemática e o mecanismo de solução permanecem essencialmente idênticos.

O artigo apresenta como principal contribuição a demonstração de que um algoritmo clássico de fluxo de custo mínimo pode ser aplicado com sucesso em um sistema real dinâmico, preservando eficiência computacional e consistência global da solução. O método fornece solução ótima em termos de custo global, evitando decisões locais inconsistentes.

Em relação ao presente projeto, a principal limitação do trabalho reside na ausência de características operacionais específicas de sistemas de alocação de recursos físicos. O modelo considera entidades homogêneas e não incorpora explicitamente múltiplas categorias de recursos com restrições operacionais distintas. Além disso, o foco do estudo está na consistência de associação temporal, e não no planejamento operacional de deslocamentos.

#### Modelagem Matemática do Trabalho 2

O sistema é representado por uma rede temporal direcionada $G = (N, A)$,
na qual cada arco representa uma transição possível entre estados
consecutivos. A variável de decisão $x_{ij}$ representa o fluxo
associado à transição entre os nós $i$ e $j$.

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

A solução é obtida iterativamente pelo algoritmo Successive Shortest
Path, que envia fluxo ao longo de caminhos de custo mínimo na rede
residual até que não existam caminhos com custo reduzido negativo.

## Referências Bibliográficas

SAHS, J. M. The Double-Pivot Network Simplex Method. 2024. Dissertação (Mestrado em Ciência da Computação) — University of Nebraska at Omaha.

WEI, H. et al. Online Multiple Object Tracking Using Min-Cost Flow on Temporal Window for Autonomous Driving. World Electric Vehicle Journal, v. 14, n. 9, 2023.
