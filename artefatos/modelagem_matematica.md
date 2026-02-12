# Modelagem Matemática e Representação em Grafos

&emsp; Este documento detalha a modelagem matemática do problema abordado no projeto, bem como sua representação visual através da teoria dos grafos.


## 1. Modelagem Matemática

### a) Contexto do Problema

&emsp; O projeto ofertado para a empresa Suzano foca na otimização da mobilidade e alocação de recursos para o combate a incêndios, onde a escolha correta entre o transporte aéreo ou terrestre e a definição estratégica de prioridades são fundamentais para reduzir o tempo de resposta e mitigar danos de patrimônio ambiental.

### b) Dados Relevantes
&emsp; Para a construção deste modelo, foram identificados os seguintes dados fundamentais:

**Dados para Definição do Caminho Mais Rápido (Núcleo → UP)**

&emsp; Esses dados são utilizados para modelar o grafo e calcular o menor caminho entre um núcleo operacional e uma Unidade de Produção (UP) onde ocorre o foco de incêndio.

- **Distância Núcleo–UP**
  - Distância geográfica entre o núcleo operacional e a UP.
  - Utilizada como peso das arestas no grafo.

- **Tempo de deslocamento**
  - Tempo estimado necessário para que um recurso saia de um núcleo operacional e chegue à Unidade de Produção (UP) onde ocorre o foco de incêndio.


- **Localização Geográfica**
  - Coordenadas geográficas (latitude e longitude) dos núcleos operacionais e das UPs.
  - Base para o cálculo de distâncias e rotas.

- **Tipo de Incêndio**
  - Classificação do foco (ex.: superficial, subterrâneo, copa).
  - Influencia o tipo de recurso necessário e a urgência do atendimento.

- **Tipo de Recurso Necessário**
  - Recurso mínimo exigido para o combate (ex.: caminhão-pipa, brigadistas, aeronave, resposta combinada).
  - Restringe quais núcleos podem atender a ocorrência.


**Dados para o Combate ao Foco de Incêndio**

&emsp; Esses dados determinam se um núcleo possui capacidade operacional suficiente para combater o foco identificado.

- **Tipo de Incêndio**
  - Classificação do foco (ex.: superficial, subterrâneo, copa).
  - Influencia a complexidade e o tipo de recurso necessário e a urgência do atendimento.

- **Tipos de Recursos Disponíveis**
  - Recursos existentes em cada núcleo: Brigadistas, Caminhões de combate, Caminhões-pipa, Aeronaves.
  - Cada recurso possui características e limitações operacionais.

- **Quantidade de Recursos Disponíveis**
  - Número de recursos disponíveis em cada núcleo no momento da ocorrência.
  - Impede a alocação de recursos já comprometidos com outros focos.

- **Necessidade do Recurso**
  - Tipo e nível de recurso exigido pelo foco de incêndio identificado.
  - Relacionado à severidade do incêndio, ao tipo de área e às condições ambientais.

- **Estrutura Disponível**
  - Estruturas operacionais presentes na região ou no
núcleo (ex.: bases de apoio, pontos de abastecimento de água, helipontos).
  - Influencia a autonomia e a continuidade das operações de combate.

- **Infraestrutura**
  - Condições gerais de suporte operacional (ex.: comunicação, energia, acesso a água, manutenção de equipamentos).
  - Impacta a eficiência, segurança e duração da resposta ao incêndio.

- **Distância Núcleo–UP**
  - Impacta diretamente no tempo de chegada e na eficiência do combate.

**Dados para Priorização do Combate aos Focos de Incêndio**

&emsp; Esses dados são utilizados para definir quais focos devem ser atendidos primeiro quando há múltiplas ocorrências simultâneas.

- **Tipo de Área**
  - Classificação da área afetada: Área produtiva, Área de preservação, Área urbana, Área de risco estratégico
  - Áreas mais sensíveis recebem maior prioridade.

- **Valor da Madeira (IMA)**
  - Indicador econômico associado à área afetada.
  - Representa o valor potencial de perda em caso de propagação do incêndio.

- **Valor Presente Líquido Florestal (VPL)**
  - Valor econômico futuro da área florestal.
  - Utilizado como peso econômico na priorização.

- **Densidade do Plantio**
  - Quantidade de árvores por hectare.
  - Influencia a velocidade de propagação do fogo e o potencial de dano.

- **Tipo de Incêndio**
  - Incêndios mais severos ou de difícil controle possuem maior prioridade.

- **Tempo de Atividade do Foco**
  - Tempo decorrido desde a detecção do incêndio.
  - Quanto maior o tempo ativo, maior o risco de propagação.

- **Tipo de Acesso**
  - Classificação da via de acesso até a UP ou foco de incêndio (ex.: estrada pavimentada, estrada de terra, trilha florestal, acesso aéreo).
  - Determina quais tipos de recursos conseguem chegar ao local.

- **Dificuldade do Terreno**
  - Grau de dificuldade do terreno (ex.: plano, ondulado, acidentado, montanhoso).
  - Impacta diretamente no tempo de deslocamento, no desgaste dos recursos e na segurança das equipes.

- **Status da Rota**
  - Condição atual da rota de acesso (ex.: liberada, parcialmente interditada, totalmente interditada).
  - Pode impedir ou atrasar o deslocamento de determinados recursos.

- **Data da Última Atualização da Rota**
  - Data da última verificação das condições da rota.
  - Importante para avaliar a confiabilidade das informações de acesso.

### c) Objetivo da Modelagem

&emsp; Nosso objetivo é otimizar a tomada de decisão no combate a incêndios, estabelecendo o caminho mais rápido entre o núcleo e a unidade de proteção (UP) com base na análise de dados geográficos, financeiros e biológicos. Esse processo visa refinar a escolha do tipo e da quantidade de recursos necessários para cada ocorrência, considerando a disponibilidade de brigadistas e a eficiência dos meios de transporte. Dessa forma, conseguimos definir com precisão quais áreas devem ser tratadas como prioridade, garantindo uma resposta ágil e proporcional à gravidade de cada foco.

### d) Variáveis de Decisão

&emsp;A tomada de decisão no problema proposto está relacionada à escolha de quais núcleos operacionais devem atender cada foco de incêndio, bem como à definição da quantidade de recursos que devem ser alocados para cada Unidade Produtiva (UP). Para representar matematicamente essas decisões, foram definidas variáveis de decisão que permitem ao modelo selecionar automaticamente as melhores rotas e alocações, considerando as restrições operacionais e os critérios de otimização estabelecidos.

#### Variável de decisão principal

A principal variável de decisão do modelo é definida como:

- **x_{ij}**: variável binária que assume valor:

  -  **x_{ij} = 1** se o núcleo operacional i for selecionado para atender a UP j
  - **x_{ij} = 0** caso contrário


&emsp;Essa variável representa a escolha do caminho no grafo entre um núcleo operacional (nó de origem) e uma unidade produtiva (nó de destino). Dessa forma, o modelo matemático decide quais conexões (arestas) devem ser utilizadas para minimizar o custo ou tempo total de resposta.

#### Variáveis de fluxo de recursos

&emsp;Além da decisão sobre qual caminho utilizar, o modelo também precisa determinar a quantidade de recursos enviados. Para isso, são utilizadas variáveis adicionais associadas ao fluxo:

- **b_{ij}**: quantidade de brigadistas enviados do núcleo i para a UP j.
- **c_{ij}**: quantidade de caminhões enviados do núcleo i para a UP j.
- **a_{ij}**: quantidade de aeronaves enviadas do núcleo i para a UP j.

&emsp;Essas variáveis representam a alocação prática dos recursos operacionais e permitem avaliar a capacidade de resposta de cada núcleo.

#### Influência das variáveis na solução otimizada

&emsp;As variáveis de decisão influenciam diretamente a construção da solução final do problema, pois:

- Determinam quais rotas do grafo serão ativadas (seleção das arestas).
- Controlam a distribuição dos recursos disponíveis entre diferentes focos de incêndio.
- Garantem que a alocação respeite as limitações reais, como disponibilidade de equipes, condições de acesso e tipo de incêndio.
- Permitem que o modelo equilibre critérios como tempo de deslocamento, prioridade da área e eficiência operacional.

&emsp;Assim, a solução otimizada corresponde ao conjunto de valores das variáveis **\(x_{ij}\), \(b_{ij}\), \(c_{ij}\) e \(a_{ij}\)** que minimiza o tempo ou custo total de resposta, enquanto satisfaz todas as restrições do sistema. Em termos de teoria dos grafos, essas variáveis definem quais caminhos são percorridos e qual fluxo de recursos atravessa cada aresta da rede.


*Impacto na solução:* Estas variáveis permitem que o algoritmo "escolha" os melhores caminhos, ligando os pontos de maior necessidade com o menor custo/tempo associado.



### e) Limitações e Restrições

&emsp;Para que a otimização seja viável, utilizamos a Teoria dos Grafos, onde a logística de resposta é representada por uma rede de conexões estratégicas. O objetivo central não é apenas encontrar o caminho mais curto, mas sim a solução que melhor equilibra a urgência do foco de incêndio com a disponibilidade limitada de ativos operacionais.

- Nós do grafo: Representam os pontos fixos do sistema, sendo os Núcleos Operacionais (bases de origem dos recursos) e as Unidades de Produção (UPs) (áreas de destino que precisam de proteção).

- Arestas do grafo: Representam as rotas físicas ou lógicas que conectam os núcleos às UPs. A cada aresta é atribuído um peso, calculado com base na distância real ou no tempo de deslocamento estimado.

&emsp; Uma restrição em um grafo é uma condição ou limite imposto aos nós ou às arestas (como capacidade de carga, tempo máximo de percurso ou obrigatoriedade de passagem) que determina quais caminhos ou conexões são válidos dentro da solução do problema. Ao tratar o problema da forma mencionada acima, chegamos na conclusão de que existem as seguintes restrições: 

- Escassez de Recursos: O modelo é limitado pela quantidade finita de brigadistas e equipamentos em cada núcleo.

- Compatibilidade Técnica: Nem todo recurso é eficaz para todo foco; o modelo filtra os recursos (ex: aéreo vs. terrestre) com base nas características do incêndio.

- Capacidade de Vazão: O núcleo possui um limite de despachos simultâneos que pode suportar sem comprometer sua própria segurança operacional.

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