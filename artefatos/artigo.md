# Modelo de grafos para roteirização de equipes de equipes de emergência para distribuição de gasistas em pontos de demanda

**Autores:**
- Anne Esther Lins Figueirôa
- Antônio Augusto Tavares Ribeiro André
- Bruno Gabriel Giordano Guilherme Kadayan
- Eduardo Jesus Tavares Sant'Anna
- João Vitor Furtado de Freitas
- Luiz Gustavo Borges Oliveira
- Raiane Araujo Brandão
- Vinícius de Castro Cadena


**Sumário**
1. [Resumo](#1-resumo)
2. [Introdução](#2-introducao)
3. [Recursos e Metodologia](#3-recursos-e-metodologia)
4. [Trabalhos Relacionados](#4-trabalhos-relacionados)
5. [Resultados](#5-resultados)

---

# 1. Resumo
[Conteúdo do Resumo]

# 2. Introdução
[Conteúdo da Introdução]

# 3. Materiais e métodos 
Nesta seção, são descritos os materiais e métodos empregados na construção da solução proposta. A organização foi estruturada em duas partes principais: (i) os recursos utilizados para desenvolvimento e implementação e (ii) os procedimentos metodológicos adotados para modelagem, implementação e validação do problema de alocação de recursos.

### 3.1 Materiais
Os materiais utilizados concentram-se em ferramentas computacionais e bases de dados necessárias para o desenvolvimento e teste do modelo matemático e do sistema implementado. Entre os principais recursos empregados, destacam-se:
- **IntelliJ IDEA** – IDE utilizada para o desenvolvimento e organização do sistema em linguagem Java, permitindo versionamento, testes e estruturação modular do código;
- **Java (OpenJDK 11.0.28 – Temurin 11.0.28+6, 64-Bit Server VM)** – linguagem escolhida para implementação da solução computacional, utilizada na modelagem dos algoritmos, estruturas de dados e regras de negócio do sistema;
- **Neo4j** – banco de dados orientado a grafos utilizado para modelagem e armazenamento das relações entre bases, focos de incêndio e recursos operacionais, permitindo consultas estruturadas sobre conexões e caminhos na rede;
- **Supabase** – plataforma backend utilizada para armazenamento e gerenciamento de dados estruturados, autenticação e integração com a aplicação;
- **Bases de dados fornecidas pelo parceiro** – conjunto de dados operacionais contendo informações sobre bases, recursos disponíveis, localização geográfica e registros de ocorrências;
- **Planilhas auxiliares** – utilizadas para organização, limpeza e tratamento preliminar dos dados antes da integração ao sistema.

Esses recursos possibilitam a modelagem, implementação, execução de testes e análise dos resultados obtidos.

### 3.2 Métodos
A metodologia adotada foi estruturada em quatro etapas principais: (i) definição do problema e modelagem matemática, (ii) implementação computacional, (iii) integração modelo–sistema e (iv) validação preliminar.


#### 3.2.1 Definição do Problema e Modelagem Matemática

O problema foi estruturado como um modelo de **Fluxo de Custo Mínimo (Minimum Cost Flow)** em rede bipartida direcionada, representando a alocação ótima de recursos operacionais (brigadistas, caminhões e aeronaves) de múltiplas origens (rastreadores) para múltiplos destinos (UPs com ocorrência ativa).

A rede é representada por um grafo bipartido direcionado:

- Conjunto de nós de origem \( I \): rastreadores com oferta limitada de recursos;
- Conjunto de nós de destino \( J \): UPs com demandas específicas por tipo de recurso;
- Conjunto de arestas \( E = I \times J \): rotas potenciais entre rastreadores e UPs.

Para cada recurso \( R \in \{B, C, A\} \), define-se a variável de decisão inteira:

\[
f_{ij}^R \in \mathbb{Z}_{\geq 0}
\]

onde \( f_{ij}^R \) representa a quantidade do recurso \( R \) enviada do rastreador \( i \) para a UP \( j \).

Define-se também a variável de não atendimento:

\[
u_j^R \in \mathbb{Z}_{\geq 0}
\]

representando a parcela da demanda do recurso \( R \) na UP \( j \) que não foi atendida.

---

**a) Custo Logístico**

Cada aresta \((i,j)\) possui custo logístico normalizado \(C_{ij} \in [0,1]\), calculado a partir de:

- Tempo de deslocamento;
- Distância geográfica (via fórmula de Haversine);
- Confiabilidade da rota.

Após normalização min-max dos componentes, o custo agregado é dado por:

\[
C_{ij} = \alpha \tilde{T}_{ij} + \beta \tilde{D}_{ij} + \theta \widetilde{Conf}_{ij},
\quad \alpha + \beta + \theta = 1
\]

---

**b) Prioridade das UPs**

Cada UP possui um índice de prioridade \(P_j \in [0,1]\), composto por:

- Severidade do incêndio;
- Valor estimado da madeira;
- Idade da área de plantio.

Após normalização, define-se:

\[
P_j = w_S \tilde{S}_j + w_V \tilde{V}_j + w_A \tilde{A}_j,
\quad w_S + w_V + w_A = 1
\]

Esse índice traduz a criticidade estratégica da UP.

---

**c) Função Objetivo**

A função objetivo equilibra dois critérios:

1. Minimização do déficit ponderado por prioridade;
2. Minimização do custo logístico total.

\[
\min\ \lambda \sum_{j \in J} \sum_{R} P_j u_j^R
+
(1-\lambda) \sum_{R} \sum_{(i,j)\in E} C_{ij} f_{ij}^R
\]

O parâmetro \(\lambda \in [0,1]\) controla o trade-off entre cobertura estratégica e eficiência logística.

---

**d) Restrições**

**Atendimento da demanda:**

\[
\sum_{i \in I} f_{ij}^R + u_j^R = Demanda_j^R,
\quad \forall j, R
\]

**Limite de oferta por rastreador:**

\[
\sum_{j \in J} f_{ij}^R \leq Disp_i^R,
\quad \forall i, R
\]

**Capacidade da rota:**

\[
f_{ij}^R \leq Cap_{ij}^R
\]

**Integralidade:**

\[
f_{ij}^R, u_j^R \in \mathbb{Z}_{\geq 0}
\]

Como capacidades e demandas são inteiras, pelo Teorema da Integralidade de Fluxo, a solução ótima do problema relaxado linearmente é naturalmente inteira.

### 3.2.2 Desenvolvimento Computacional

Após a formalização matemática, iniciou-se a implementação do modelo em Java.

A estrutura do sistema foi organizada segundo os princípios de Programação Orientada a Objetos, com separação entre:

- Camada de modelagem em grafos;
- Camada de cálculo de custos e normalização;
- Camada de execução dos algoritmos de fluxo;
- Camada de integração com banco de dados;
- Camada de interface.

Foram implementados:

- Construção automática do grafo bipartido completo;
- Cálculo dinâmico dos parâmetros \(C_{ij}\) e \(P_j\);
- Representação explícita de arestas de penalização para modelar \(u_j^R\);
- Execução dos algoritmos:
  - Min-Cost Flow via Successive Shortest Paths (SSP);
  - Network Simplex.

A implementação permite execução em tempo real para múltiplas ocorrências simultâneas.


#### 3.2.3 Validação e Análise dos Resultados

A validação inicial será conduzida por meio de cenários simulados, nos quais diferentes níveis de disponibilidade e necessidade serão testados, a fim de observar o comportamento do modelo frente a variações de parâmetros.

Posteriormente, pretende-se realizar testes exploratórios com equipe externa da empresa parceira, com o objetivo de avaliar:
- Coerência dos resultados obtidos;
- Adequação da alocação às necessidades reais;
- Robustez do modelo frente a mudanças de demanda;

**Os resultados serão analisados sob três perspectivas:**
- Consistência matemática (viabilidade das soluções);
- Eficiência computacional (tempo de execução);
- Aplicabilidade prática (aderência ao cenário real).


# 4. Trabalhos Relacionados
[Conteúdo de Recursos e Metodologia]

# 5. Resultados
[Conteúdo de Recursos e Metodologia]

# 6. Referências Bibliográficas

[Optimizing Emergency Response Efficiency in Urban Road Networks](https://www.mdpi.com/2673-7590/5/3/123)

[Forest fire management and fire suppression strategies](https://link.springer.com/article/10.1007/s11069-025-07227-x)

[Innovative Strategies for Firefighting Resource Allocation in Forest Fires](https://link.springer.com/chapter/10.1007/978-3-031-88071-1_9)
