# Modelagem Matemática e Representação em Grafos

&emsp; Este documento detalha a modelagem matemática do problema abordado no projeto, bem como sua representação visual através da teoria dos grafos.


## 1. Modelagem Matemática

### a) Contexto do Problema

&emsp; O problema apresentado pela empresa parceira Suzano foca nas áreas de produção e proteção de madeira da empresa, que sofre com incêndios recorrentes. Diante desse contexto, a empresa parceira enfrenta um desafio na tomada de decisão sobre qual base operacional deve responder a um foco de incêndio florestal. Cada ocorrência pode ser atendida por caminhões, aviões ou ambos, e não há obrigatoriedade de que somente uma
base seja responsável pelo combate. A resposta ideal depende das características específicas do foco, como
intensidade, localização, acessibilidade e risco de propagação.

&emsp; Atualmente, a definição de qual base operacional deve atender a um foco de incêndio é realizada de maneira 100% empírica, dependendo exclusivamente da intuição e da experiência acumulada dos operadores para estimar a melhor rota e os recursos necessários. Por isso, o objetivo desta modelagem é substituir essa subjetividade por uma abordagem computacional algorítmica, visando maximizar a eficiência da resposta e o valor do patrimônio preservado. Ao computadorizar o processo, transformamos critérios qualitativos em uma função matemática precisa que processa instantaneamente variáveis complexas, como severidade, VPL florestal e tempo de deslocamento, para determinar, sem viés humano, a alocação ótima de recursos que garante o melhor resultado operacional possível.

### b) Dados Relevantes
&emsp; Para a construção deste modelo, foram identificados os seguintes dados fundamentais:

**b.1) Dados para Definição do Caminho Mais Rápido (Núcleo → UP)**

&emsp; Esses dados são utilizados para modelar o grafo e calcular o menor caminho entre um núcleo operacional e uma Unidade de Produção (UP) onde ocorre o foco de incêndio.

- **Distância Núcleo–UP**;
  - Distância geográfica entre o núcleo operacional e a UP;
  - Utilizada como um dos pesos das arestas no grafo.

- **Tempo de deslocamento**;
  - Tempo estimado necessário para que um recurso saia de um núcleo operacional e chegue à Unidade de Produção (UP) onde ocorre o foco de incêndio.

- **Localização Geográfica**;
  - Coordenadas geográficas (latitude e longitude) dos núcleos operacionais e das UPs;
  - Base para o cálculo de distâncias e rotas.

- **Tipo de Incêndio**;
  - Classificação do foco (ex.: superficial, subterrâneo, copa);
  - Influencia o tipo de recurso necessário e a urgência do atendimento.

- **Tipo de Recurso Necessário**;
  - Recurso mínimo exigido para o combate (ex.: caminhão-pipa, brigadistas, aeronave, resposta combinada);
  - Restringe quais núcleos podem atender a ocorrência.


**b.2) Dados para o Combate ao Foco de Incêndio**

&emsp; Esses dados determinam se um núcleo possui capacidade operacional suficiente para combater o foco identificado.

- **Tipo de Incêndio**;
  - Classificação do foco (ex.: superficial, subterrâneo, copa);
  - Influencia a complexidade e o tipo de recurso necessário e a urgência do atendimento.

- **Tipos de Recursos Disponíveis**;
  - Recursos existentes em cada núcleo: Brigadistas, Caminhões de combate, Caminhões-pipa, Aeronaves;
  - Cada recurso possui características e limitações operacionais.

- **Quantidade de Recursos Disponíveis**;
  - Número de recursos disponíveis em cada núcleo no momento da ocorrência;
  - Impede a alocação de recursos já comprometidos com outros focos.

- **Necessidade do Recurso**;
  - Tipo e nível de recurso exigido pelo foco de incêndio identificado;
  - Relacionado à severidade do incêndio, ao tipo de área e às condições ambientais.

- **Distância Núcleo–UP**;
  - Impacta diretamente no tempo de chegada e na eficiência do combate.

**b.3) Dados para Priorização do Combate aos Focos de Incêndio**

&emsp; Esses dados são utilizados para definir quais focos devem ser atendidos primeiro quando há múltiplas ocorrências simultâneas.

- **Tipo de Área**;
  - Classificação da área afetada: Área produtiva, Área de preservação, Área urbana, Área de risco estratégico;
  - Áreas mais sensíveis recebem maior prioridade.

- **Valor da Madeira (IMA)**;
  - Indicador econômico associado à área afetada;
  - Representa o valor potencial de perda em caso de propagação do incêndio, o que também indica nível de prioridade pensando nas consequências da perda daquela madeira.

- **Valor Presente Líquido Florestal (VPL)**;
  - Valor econômico futuro da área florestal;
  - Utilizado como peso econômico na priorização.

- **Densidade do Plantio**;
  - Quantidade de árvores por hectare;
  - Influencia a velocidade de propagação do fogo e o potencial de dano.

- **Tipo de Incêndio**;
  - Incêndios mais severos ou de difícil controle possuem maior prioridade.

- **Tempo de Atividade do Foco**;
  - Tempo decorrido desde a detecção do incêndio;
  - Quanto maior o tempo ativo, maior o risco de propagação e maior a prioridade.

- **Tipo de Acesso**
  - Classificação da via de acesso até a UP ou foco de incêndio (ex.: estrada pavimentada, estrada de terra, trilha florestal, acesso aéreo);
  - Determina quais tipos de recursos conseguem chegar ao local.

- **Dificuldade do Terreno**;
  - Grau de dificuldade do terreno (ex.: plano, ondulado, acidentado, montanhoso);
  - Impacta diretamente no tempo de deslocamento, no desgaste dos recursos e na segurança das equipes.

- **Status da Rota**;
  - Condição atual da rota de acesso (ex.: liberada, parcialmente interditada, totalmente interditada);
  - Pode impedir ou atrasar o deslocamento de determinados recursos.

- **Data da Última Atualização da Rota**;
  - Data da última verificação das condições da rota;
  - Importante para avaliar a confiabilidade das informações de acesso.

### c) Objetivo da Modelagem

&emsp; O objetivo desta modelagem é maximizar a eficiência da resposta operacional e o valor do patrimônio preservado, equilibrando a urgência do atendimento com os custos logísticos. Em termos de representação, o modelo traduz o cenário real em um grafo onde as variáveis de benefício (como o alto VPL da floresta e a gravidade da severidade) competem matematicamente com as variáveis de custo (tempo e distância), sujeitas às restrições rígidas de disponibilidade de recursos (caminhões e brigadistas) e viabilidade de rotas. A solução resultante indica a alocação ótima de meios que garante o maior retorno possível sobre o investimento no combate, priorizando as áreas onde a intervenção evita as maiores perdas financeiras e ambientais. 

&emsp; O projeto ofertado para a empresa Suzano, no geral, foca na otimização da mobilidade e alocação de recursos para o combate a incêndios, onde a escolha correta entre o transporte aéreo ou terrestre e a definição estratégica de prioridades são fundamentais para reduzir o tempo de resposta e mitigar danos de patrimônio ambiental. Ou seja, cumprindo com o objetivo, vamos otimizar a tomada de decisão no combate a incêndios, estabelecendo o caminho mais rápido entre o núcleo e a unidade de proteção (UP) com base na análise de dados geográficos, financeiros e biológicos. Esse processo visa refinar a escolha do tipo e da quantidade de recursos necessários para cada ocorrência, considerando a disponibilidade de brigadistas e a eficiência dos meios de transporte. Dessa forma, conseguimos definir com precisão quais áreas devem ser tratadas como prioridade, garantindo uma resposta ágil e proporcional à gravidade de cada foco.

### d) Variáveis de Decisão

&emsp; A tomada de decisão no problema proposto está relacionada à escolha de quais núcleos operacionais devem atender cada foco de incêndio, bem como à definição da quantidade de recursos que devem ser alocados para cada Unidade Produtiva (UP). Para representar matematicamente essas decisões, foram definidas variáveis de decisão que permitem ao modelo selecionar automaticamente as melhores rotas e alocações, considerando as restrições operacionais e os critérios de otimização estabelecidos.

**d.1) Variável de decisão principal**

&emsp; A principal variável de decisão do modelo é definida como:

- **x_{ij}**: variável binária que assume valor:

  -  **x_{ij} = 1** se o núcleo operacional i for selecionado para atender a UP j;
  - **x_{ij} = 0** caso contrário.


&emsp;Essa variável representa a escolha do caminho no grafo entre um núcleo operacional (nó de origem) e uma unidade produtiva (nó de destino). Dessa forma, o modelo matemático decide quais conexões (arestas) devem ser utilizadas para minimizar o custo ou tempo total de resposta.

**d.2) Variáveis de fluxo de recursos**

&emsp;Além da decisão sobre qual caminho utilizar, o modelo também precisa determinar a quantidade de recursos enviados. Para isso, são utilizadas variáveis adicionais associadas ao fluxo:

- **b_{ij}**: quantidade de brigadistas enviados do núcleo i para a UP j.
- **c_{ij}**: quantidade de caminhões enviados do núcleo i para a UP j.
- **a_{ij}**: quantidade de aeronaves enviadas do núcleo i para a UP j.

&emsp;Essas variáveis representam a alocação prática dos recursos operacionais e permitem avaliar a capacidade de resposta de cada núcleo.

**d.3) Influência das variáveis na solução otimizada**

&emsp;As variáveis de decisão influenciam diretamente a construção da solução final do problema, pois:

- Determinam quais rotas do grafo serão ativadas (seleção das arestas);
- Controlam a distribuição dos recursos disponíveis entre diferentes focos de incêndio;
- Garantem que a alocação respeite as limitações reais, como disponibilidade de equipes, condições de acesso e tipo de incêndio;
- Permitem que o modelo equilibre critérios como tempo de deslocamento, prioridade da área e eficiência operacional.

&emsp; Assim, a solução otimizada corresponde ao conjunto de valores das variáveis **\(x_{ij}\), \(b_{ij}\), \(c_{ij}\) e \(a_{ij}\)** que minimiza o tempo ou custo total de resposta, enquanto satisfaz todas as restrições do sistema. Em termos de teoria dos grafos, essas variáveis definem quais caminhos são percorridos e qual fluxo de recursos atravessa cada aresta da rede. Estas variáveis permitem que o algoritmo "escolha" os melhores caminhos, ligando os pontos de maior necessidade com o menor custo/tempo associado.

### e) Modelagem Matemática

&emsp; A modelagem matemática consolida as variáveis e parâmetros descritos anteriormente em um sistema de equações e inequações. O problema é formulado como um modelo de **Programação Linear Inteira Mista (MIP)**, focado na otimização de fluxo em redes com múltiplos critérios (tempo, distância, valor preservado e confiabilidade da rota).

**e.1) Definição de Conjuntos e Índices**

&emsp; Para estruturar as equações, definimos os conjuntos que representam os elementos do grafo:

- **\(I\)**: Conjunto de **Núcleos Operacionais** (origens), indexado por \(i\).
- **\(J\)**: Conjunto de **Unidades Produtivas (UPs)** ou focos de incêndio (destinos), indexado por \(j\).

**e.2) Parâmetros do Modelo**

&emsp; Os parâmetros representam os dados de entrada que alimentam o algoritmo. Estes valores são constantes durante a execução do modelo para uma dada instância:

- **\(T_{ij}\)**: Tempo estimado de deslocamento entre o núcleo \(i\) e a UP \(j\).
- **\(D_{ij}\)**: Distância estimada de deslocamento entre o núcleo \(i\) e a UP \(j\).
- **\(Sev_j\)**: Grau de severidade do incêndio na UP \(j\) (quanto maior, mais crítico).
- **\(TAtiv_j\)**: Tempo de atividade do incêndio na UP \(j\) (quanto maior tempo, mais crítico).
- **\(VPL_j\)**: Valor Presente Líquido da floresta em risco na UP \(j\).
- **\(IMA_j\)**: IMA da madeira em risco na UP \(j\).
- **\(Dens_j\)**: Densidade do plantio em risco na UP \(j\).
- **\(R_{ij}\)**: Status da rota (1 se viável/aberta, 0 se interditada).
- **\(DataR_{ij}\)**: Fator de defasagem da última atualização da rota (quanto mais antiga a data, menor a confiabilidade).
- **\(CapB_{ij}, CapC_{ij}, CapA_{ij}\)**: Capacidade máxima de transporte de Brigadistas, Caminhões e Aeronaves do núcleo \(i\) até a UP \(j\).

**e.3) Função Objetivo**

&emsp; A função objetivo visa maximizar a eficiência logística e o valor patrimonial preservado. Matematicamente, utilizamos uma função de **Minimização de Custo Generalizado**. O algoritmo buscará o menor valor de \(Z\), onde variáveis de custo (tempo, distância, incerteza de rota) aumentam o valor de \(Z\), enquanto variáveis de prioridade (Severidade, VPL, IMA, Densidade) reduzem o valor de \(Z\) (funcionando como "bônus" ou incentivos).

$$
\text{Minimizar } Z = \sum_{i \in I} \sum_{j \in J} x_{ij} \cdot \left[ (\alpha T_{ij} + \beta D_{ij} + \theta DataR_{ij}) - (\gamma Sev_j + \delta TAtiv_j + \epsilon VPL_j + \zeta IMA_j + \eta Dens_j) \right]
$$

&emsp; Onde os pesos gregos (\(\alpha, \beta, \dots\)) equilibram as diferentes escalas das grandezas:
- **Penalidades (Custos):** Tempo (\(T_{ij}\)), Distância (\(D_{ij}\)) e Rotas desatualizadas (\(DataR_{ij}\)) aumentam o custo da função.
- **Incentivos (Prioridades):** Severidade (\(Sev_j\)), Tempo de Atividade (\(TAtiv_j\)), VPL (\(VPL_j\)), IMA (\(IMA_j\)) e Densidade (\(Dens_j\)) diminuem o custo, tornando a rota mais atrativa para o algoritmo.

**e.4) Restrições do Sistema**

&emsp; As restrições garantem a viabilidade operacional da solução encontrada:

1.  **Restrição de Viabilidade de Rota:**
    O fluxo só é permitido se o status da rota for "viável" (1).
    $$x_{ij} \leq R_{ij} \quad \forall i, j$$

2.  **Restrição de Capacidade de Transporte (Limite da Aresta):**
    A quantidade de recursos enviados não pode exceder a capacidade logística definida para o trecho entre o núcleo \(i\) e a UP \(j\).
    $$b_{ij\_fluxo} \leq CapB_{ij} \cdot x_{ij}$$
    $$c_{ij\_fluxo} \leq CapC_{ij} \cdot x_{ij}$$
    $$a_{ij\_fluxo} \leq CapA_{ij} \cdot x_{ij}$$

3.  **Restrição de Atendimento Mínimo (Cobertura):**
    Se um foco de incêndio possui severidade crítica, ele deve obrigatoriamente ser atendido por pelo menos uma rota ativa.
    $$\sum_{i \in I} x_{ij} \geq 1 \quad \forall j \text{ onde } Sev_j > 0$$

4.  **Domínio das Variáveis:**
    $$x_{ij} \in \{0, 1\}$$
    $$b_{ij\_fluxo}, c_{ij\_fluxo}, a_{ij\_fluxo} \geq 0 \text{ e Inteiros}$$

## 2. Representação em Grafos

&emsp; A teoria dos grafos fornece a estrutura visual para a aplicação deste modelo. A rede é representada por um **Grafo Direcionado Multicritério** \(G = (V, E)\):

### a) Vértices (V)
- **Nós de Origem (Núcleos):** Pontos de partida dos recursos.
- **Nós de Destino (UPs):** Locais dos sinistros, agora enriquecidos com atributos complexos de priorização (VPL, IMA, Densidade, Tempo de Atividade).

### b) Arestas (E)
- **Arcos \((i, j)\):** Representam as rotas. Cada aresta carrega um vetor de pesos que inclui não apenas a distância e o tempo, mas também a confiabilidade da informação (\(DataR_{ij}\)) e a capacidade máxima de fluxo daquela via específica (\(CapB_{ij}, CapC_{ij}, CapA_{ij}\)).

### f) Limitações e Restrições

&emsp;&emsp; Uma restrição em um grafo é uma condição ou limite imposto aos nós ou às arestas (como capacidade de carga, tempo máximo de percurso ou obrigatoriedade de passagem) que determina quais caminhos ou conexões são válidos dentro da solução do problema. Sobre a Teoria dos Grafos, o objetivo central não é apenas encontrar o caminho mais curto, mas sim a solução que melhor equilibra a urgência do foco de incêndio com a disponibilidade limitada de ativos operacionais.

- Nós do grafo: Representam os pontos fixos do sistema, sendo os Núcleos Operacionais (bases de origem dos recursos) e as Unidades de Produção (UPs) (áreas de destino que precisam de proteção);

- Arestas do grafo: Representam as rotas físicas ou lógicas que conectam os núcleos às UPs. A cada aresta é atribuído um peso, calculado com base na distância rea, no tempo de deslocamento estimado, na quantidade de recursos que seriam utilizados, entre outros parâmetros que exploramos na seção D, "Dados Relevantes".

&emsp; Ao tratar o problema da forma mencionada acima, chegamos na conclusão de que existem as seguintes restrições: 

- Escassez de Recursos: O modelo é limitado pela quantidade finita de brigadistas e equipamentos em cada núcleo;

- Compatibilidade Técnica: Nem todo recurso é eficaz para todo foco; o modelo filtra os recursos (ex: aéreo vs. terrestre) com base nas características do incêndio;

- Capacidade de Vazão: O núcleo possui um limite de despachos simultâneos que pode suportar sem comprometer sua própria segurança operacional;

&emsp; Em termos de modelagem matemática, as restrições são as citadas na seção 

&emsp;Em suma, as restrições aqui estabelecidas funcionam como os "limites do mundo real" para o algoritmo. Sem elas, o modelo poderia sugerir soluções idealizadas, mas impossíveis de executar. Dessa forma, a modelagem deixa de ser um simples cálculo de rota para se tornar uma ferramenta de apoio à decisão tática, garantindo que o recurso certo chegue ao lugar certo no menor tempo possível.

## 2. Representação em Grafos

### a) Representação Visual
Abaixo está a representação lógica do problema.

```mermaid
graph LR
    %% Exemplo de grafo - Altere os nomes dos nós conforme seu projeto
    A((Depósito)) -- "Custo: 10" --> B((Cliente 1))
    A -- "Custo: 15" --> C((Cliente 2))
    B -- "Custo: 5" --> D((Cliente 3))
    C -- "Custo: 12" --> D
    D -- "Custo: 8" --> A
    
    style A fill:#f9f,stroke:#333,stroke-width:4px
```

- Nós (Vértices): Representam [Ex: os pontos de entrega e o centro de distribuição].

- Arestas (Arcos): Representam [Ex: as vias de acesso entre os pontos].

- Pesos: Representam [Ex: a distância em quilômetros ou o tempo de deslocamento].

### b) Indicação de Solução Factível
Uma solução viável/factível identificada neste grafo, que atende às restrições do problema, é o fluxo: 

[Ponto A] → [Ponto B] → [Ponto D] → [Ponto A]

Justificativa: Este caminho é viável pois [Ex: percorre todos os pontos críticos dentro da autonomia do veículo e retorna à base, totalizando um peso de 23 unidades].

### Dicas para ganhar a nota máxima (9,1 - 10):

1.  **Variáveis de Decisão:** Não economize na explicação do item **1.d**. É onde os avaliadores buscam entender se você realmente sabe o que o algoritmo está calculando.
2.  **Grafo:** Use o código **Mermaid** (que eu coloquei acima) se o seu repositório for no GitHub/GitLab, pois ele renderiza o desenho automaticamente. Se preferir algo mais visual, substitua por uma imagem salva na pasta `/artefatos`.
3.  **Matemática:** Se precisar incluir mais fórmulas, use o formato LaTeX que eu utilizei no item das variáveis (entre cifrões `$`).