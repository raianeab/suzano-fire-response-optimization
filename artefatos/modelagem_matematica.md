# Modelagem Matemática e Representação em Grafos

&emsp; Este documento detalha a modelagem matemática do problema abordado no projeto, bem como sua representação visual através da teoria dos grafos.


## 1. Modelagem Matemática

### a) Contexto do Problema

&emsp; O projeto ofertado para a empresa Suzano foca na otimização da mobilidade e alocação de recursos para o combate a incêndios, onde a escolha correta entre o transporte aéreo ou terrestre e a definição estratégica de prioridades são fundamentais para reduzir o tempo de resposta e mitigar danos de patrimônio ambiental.

### b) Dados Relevantes

Para a construção deste modelo, foram identificados os seguintes dados fundamentais:

* **[Dado 1]:** [Ex: Localização geográfica das unidades (latitude/longitude)].
* **[Dado 2]:** [Ex: Custo médio de combustível por quilômetro rodado].
* **[Dado 3]:** [Ex: Janela de tempo de funcionamento de cada estabelecimento].

### c) Objetivo da Modelagem

&emsp; Nosso objetivo é otimizar a tomada de decisão no combate a incêndios, estabelecendo o caminho mais rápido entre o núcleo e a unidade de proteção (UP) com base na análise de dados geográficos, financeiros e biológicos. Esse processo visa refinar a escolha do tipo e da quantidade de recursos necessários para cada ocorrência, considerando a disponibilidade de brigadistas e a eficiência dos meios de transporte. Dessa forma, conseguimos definir com precisão quais áreas devem ser tratadas como prioridade, garantindo uma resposta ágil e proporcional à gravidade de cada foco.

### d) Variáveis de Decisão
As variáveis de decisão que determinam a solução otimizada são:
* $x_{ij}$: Variável binária que assume valor $1$ se o trajeto entre o ponto $i$ e o ponto $j$ for selecionado para a rota, e $0$ caso contrário.
* $u_{i}$: [Exemplo: Variável auxiliar para evitar sub-rotas ou indicar a ordem de visita ao nó $i$].

*Impacto na solução:* Estas variáveis permitem que o algoritmo "escolha" os melhores caminhos, ligando os pontos de maior necessidade com o menor custo/tempo associado.

### e) Limitações e Restrições
A principal limitação que impacta este modelo é:
* **[Descrição da Limitação]:** [Exemplo: Restrição de Capacidade de Carga. O modelo deve garantir que a soma das demandas em uma rota não exceda o limite de $Q$ unidades do veículo, o que impede a solução teórica de menor distância pura e simples].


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