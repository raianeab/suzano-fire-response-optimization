
### Trabalho 1  

O artigo A Forward Network Simplex Algorithm for Solving Multiperiod Network Flow Problems, de Jay E. Aronson e B. David Chen, (1986) propõe o desenvolvimento de um algoritmo clássico de grafos para a resolução de problemas de fluxo em rede multiperíodo com custo mínimo. O trabalho parte do modelo de **Minimum Cost Multiperiod Network Flow Problem (MNP)**, amplamente aplicado em contextos de planejamento de produção, distribuição e alocação de recursos ao longo do tempo.

Os autores destacam que, embora o algoritmo **Network Simplex** já fosse amplamente utilizado para problemas de fluxo de custo mínimo, sua aplicação direta a problemas multiperíodo não explorava adequadamente a estrutura temporal do modelo, resultando em tempo computacional aproximadamente quadrático em relação ao número de períodos. Para contornar essa limitação, o artigo apresenta o **Forward Network Simplex Algorithm**, uma especialização do método primal network simplex que utiliza uma abordagem progressiva (*forward algorithm*), resolvendo sucessivamente subproblemas com horizonte crescente e explorando a decomposição natural da rede ao longo do tempo.

O projeto desenvolvido para a Suzano tem como objetivo otimizar a alocação de recursos (caminhões, brigadistas e aeronaves) para combate a focos de incêndio florestal, minimizando custo operacional e tempo de resposta, respeitando restrições de capacidade e disponibilidade.
Estruturalmente, observa-se forte convergência entre o artigo analisado e a proposta desenvolvida no projeto. Ambos modelam o problema como um fluxo em rede de custo mínimo, com nós representando entidades do sistema (bases operacionais, focos de incêndio e, potencialmente, períodos de decisão), arcos representando deslocamentos ou ligações entre essas entidades, capacidades limitadas nos arcos e restrições de conservação de fluxo em cada nó. Em ambos os casos, a variável de decisão representa quantidade de recurso alocado (fluxo), não havendo utilização de variáveis binárias ou formulações do tipo ILP/MILP como elemento central da solução.

A principal diferença reside na dimensão temporal e no foco do trabalho. O artigo trata explicitamente de problemas multiperíodo, nos quais decisões são tomadas ao longo de vários horizontes de tempo, explorando a decomposição natural da rede para ganho de eficiência computacional. Já o presente projeto pode ser inicialmente modelado como um problema estático por ocorrência de incêndio; contudo, é possivel futura extensão natural para um modelo multiperíodo, considerando múltiplos focos simultâneos, replanejamento dinâmico e redistribuição de recursos ao longo do tempo. Além disso, enquanto o artigo apresenta foco predominantemente algorítmico e computacional, com ênfase na eficiência do método Network Simplex adaptado, o projeto possui caráter fortemente aplicado, integrando variáveis operacionais reais e servindo como sistema de apoio à decisão para a operação florestal.


### Modelagem Matemática do trabalho 1 

O modelo é estruturado como um problema clássico de fluxo em rede:

- Conjunto de nós \(N(t)\) para cada período \(t\);  
- Conjunto de arcos \(A(t)\), incluindo:
  - arcos locais (mesmo período),
  - arcos de ligação entre períodos (pass-forward e pass-back);  
- Variáveis de decisão contínuas representando fluxo \(x_{ij}^t\);  
- Restrições de conservação de fluxo em cada nó;  
- Limites inferiores e superiores nos arcos;  
- Função objetivo de minimização do custo total de fluxo.

Formalmente, trata-se de um problema de **custo mínimo em rede**, modelado como um programa linear com estrutura explícita de grafo (matriz nó-arco com exatamente dois coeficientes não nulos por coluna: +1 e -1).

O artigo não utiliza variáveis binárias, nem formulações ILP/MILP como foco principal. A solução é obtida exclusivamente por meio de um **algoritmo clássico de grafos (Network Simplex)**, preservando as garantias de otimalidade e finitude do método primal simplex aplicado a redes.

Um dos principais resultados apresentados é a evidência computacional de que o algoritmo proposto apresenta tempo de execução **linear** em relação ao número de períodos, enquanto métodos tradicionais apresentam comportamento aproximadamente quadrático. Isso ocorre devido à exploração dos chamados “gaps” (horizontes de decisão), que naturalmente decompõem o problema ao longo do tempo.

### Pontos Fortes do Artigo (Positivos)
O artigo apresenta como principal ponto forte o uso explícito de um algoritmo clássico de grafos — o Network Simplex — aplicado a um problema formal de fluxo em rede de custo mínimo, com estrutura matemática bem definida e fundamentação teórica sólida. A modelagem respeita integralmente os princípios de conservação de fluxo, limites de capacidade e minimização de custo, sem recorrer a variáveis binárias, o que o mantém estritamente dentro do escopo de algoritmos clássicos de otimização em redes. Além disso, o trabalho demonstra aplicabilidade em diversos contextos reais, como produção, logística e planejamento, e apresenta resultados computacionais robustos que evidenciam ganho de eficiência em problemas de grande escala.

### Limitações em Relação ao Projeto (Negativos)
Por outro lado, em comparação com o projeto da Suzano, o artigo apresenta algumas limitações. A modelagem não aborda explicitamente a alocação simultânea de múltiplos tipos de recursos heterogêneos, como combinação de resposta terrestre e aérea, característica essencial no combate a incêndios florestais. Também não incorpora critérios operacionais específicos, como severidade do foco, risco de propagação ou acessibilidade geográfica, elementos centrais na tomada de decisão real da empresa. Por fim, o artigo concentra-se na eficiência algorítmica e não discute aspectos de implementação prática em sistemas de apoio à decisão em tempo real, dimensão que é fundamental no contexto operacional do projeto desenvolvido.

### Palavras-chave utilizadas na busca:
Fluxo em rede multiperíodo. Network Simplex. Custo mínimo. Planejamento dinâmico. Algoritmos clássicos de grafos.

 

### Trabalho 2  

O artigo Efficient Negative Cycle–Canceling Algorithm for Finding the Optimal Traffic Routing for Network Evacuation with Nonuniform Threats, de Neema Nassir, Hong Zheng e Mark Hickman (2014), propõe um método baseado em algoritmo clássico de fluxo em rede para determinar rotas ótimas de evacuação em redes sujeitas a diferentes níveis de risco.

O problema estudado consiste em planejar rotas de evacuação que minimizem a exposição total ao risco enfrentado pelos indivíduos ao atravessar regiões com diferentes níveis de ameaça. Diferentemente de modelos tradicionais de evacuação que minimizam apenas tempo de viagem ou tempo de limpeza da rede, o trabalho incorpora explicitamente o conceito de exposição ao risco como função do tempo gasto e da severidade da ameaça em cada região da rede. 

A formulação é estruturada como um problema de fluxo dinâmico de custo mínimo em rede (*Minimum Cost Dynamic Flow*), no qual a dinâmica do tráfego é modelada por meio de redes expandidas no tempo e modelos de formação de filas (Point Queue e Spatial Queue). O artigo propõe um algoritmo especializado de **Negative Cycle–Canceling**, baseado em caminhos mínimos multi-origem, capaz de identificar e eliminar ciclos de custo negativo de forma eficiente até atingir a solução ótima. O principal avanço do trabalho está em explorar uma transformação de custos que concentra os custos relevantes apenas nas fronteiras entre zonas de risco, permitindo que o algoritmo clássico de cancelamento de ciclos negativos seja aplicado de forma computacionalmente eficiente ao problema de evacuação dinâmica.

O presente projeto busca otimizar a alocação de recursos de combate a incêndios florestais por meio de um modelo de fluxo em rede de custo mínimo, considerando deslocamento de equipes e meios operacionais entre bases e focos de incêndio.

Estruturalmente, há forte convergência entre o artigo e o projeto. Ambos formulam o problema como um fluxo em rede com minimização de custo, no qual nós representam localizações do sistema e arcos representam deslocamentos sujeitos a custos e capacidades. Em ambos os casos, a variável de decisão representa fluxo contínuo de recursos ou veículos, e a solução é obtida por meio de algoritmos clássicos de otimização em redes, sem utilização de variáveis binárias.

Outra convergência relevante é a presença de uma dimensão espacial com heterogeneidade de condições operacionais. No artigo, essa heterogeneidade é representada por zonas de risco com diferentes níveis de ameaça; no projeto da Suzano, ela aparece na forma de diferentes condições de combate ao incêndio, distâncias operacionais e níveis de prioridade entre áreas afetadas.

A principal diferença entre os trabalhos reside na dinâmica temporal e na natureza do fluxo modelado. O artigo trata explicitamente de um fluxo dinâmico ao longo do tempo, incorporando formação de filas, propagação de congestionamento e evolução temporal da evacuação. Já o projeto da Suzano pode ser modelado inicialmente como um problema estático de alocação ótima de recursos para um conjunto de focos de incêndio, embora exista extensão natural para planejamento dinâmico ao longo do tempo.

Além disso, o artigo possui foco predominantemente metodológico e algorítmico, enquanto o projeto apresenta caráter aplicado, voltado ao suporte à decisão operacional em contexto real de manejo florestal e resposta a emergências ambientais.


### Modelagem Matemática do trabalho 2

O problema é modelado como um fluxo dinâmico de custo mínimo em rede temporal, estruturado pelos seguintes elementos:

- Rede direcionada \(G(N, A)\), com nós e arcos representando a infraestrutura de transporte;  
- Divisão da rede em zonas de ameaça com diferentes níveis de risco \(h_k\);  
- Variáveis de decisão contínuas:
  - fluxo em arco ao longo do tempo \(x_{ij}^{\tau}\),
  - fluxo de entrada \(u_{ij}^{\tau}\),
  - fluxo de saída \(v_{ij}^{\tau}\);  
- Horizonte temporal discreto \(T\);  
- Restrições de conservação de fluxo em nós e arcos;  
- Restrições de capacidade e propagação dinâmica do fluxo;  
- Função objetivo de minimização da exposição total ao risco.

Formalmente, o problema minimiza a exposição acumulada ao risco ao longo da rede e do tempo, modelada como a soma do fluxo em cada arco ponderado pelo nível de ameaça da região atravessada.

O modelo preserva estrutura explícita de grafo e é convertido para um problema clássico de **fluxo de custo mínimo** em uma rede expandida no tempo. A solução é obtida exclusivamente por meio de um algoritmo clássico de otimização em redes, baseado no princípio de que uma solução é ótima quando não existem ciclos de custo negativo na rede residual. 

O método proposto utiliza:

- transformação de rede para representar filas e dinâmica de tráfego;  
- transformação de custos para concentrar custos nas fronteiras entre zonas de risco;  
- algoritmo de cancelamento de ciclos negativos guiado por caminhos mínimos multi-origem;  
- processo iterativo de melhoria da solução até eliminação de todos os ciclos negativos.

O artigo demonstra matematicamente a equivalência entre o problema original e o problema transformado e prova a otimalidade da solução obtida pelo algoritmo proposto.   

Não são utilizadas variáveis binárias nem formulações ILP/MILP, mantendo o problema no escopo de algoritmos clássicos de fluxo em rede.


### Pontos Fortes do Artigo (Positivos)

O principal ponto forte do artigo é a formulação rigorosa de um problema real de evacuação como um fluxo dinâmico de custo mínimo em rede, resolvido por meio de um algoritmo clássico de grafos baseado em cancelamento de ciclos negativos. A modelagem preserva estrutura de rede explícita, respeita conservação de fluxo e limites de capacidade, e incorpora dinâmica temporal sem recorrer a programação inteira.

Outro aspecto relevante é a inovação algorítmica na detecção eficiente de ciclos negativos por meio de caminhos mínimos multi-origem, o que reduz o número de iterações necessárias e melhora a eficiência computacional do método. O trabalho também apresenta prova formal de otimalidade e validação computacional por meio de experimentos em redes de evacuação de porte médio.

Por fim, o artigo demonstra aplicabilidade direta em problemas reais de planejamento de evacuação e gerenciamento de risco em redes de transporte.


### Limitações em Relação ao Projeto (Negativos)

Em comparação com o projeto da Suzano, o artigo apresenta limitações relacionadas ao escopo operacional do modelo. A formulação considera fluxo homogêneo de veículos e não contempla explicitamente múltiplos tipos de recursos com características operacionais distintas, como equipes terrestres, aeronaves e equipamentos especializados.

Além disso, o modelo assume que o custo está associado à exposição ao risco durante deslocamentos, enquanto no contexto do combate a incêndios florestais a tomada de decisão depende de múltiplos fatores adicionais, como severidade do foco, urgência de resposta e disponibilidade logística dos recursos.

Por fim, embora o artigo trate de um problema aplicado, sua ênfase está no desenvolvimento do algoritmo e na prova de otimalidade, não abordando aspectos de integração com sistemas reais de apoio à decisão em tempo real, que constituem elemento central do projeto desenvolvido para a Suzano.


### Palavras-chave utilizadas na busca:
Fluxo dinâmico em rede. Custo mínimo. Cancelamento de ciclos negativos. Evacuação em redes. Algoritmos clássicos de grafos.




