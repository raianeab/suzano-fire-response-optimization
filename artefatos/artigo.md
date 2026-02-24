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

### 2.1 Materiais
Os materiais utilizados concentram-se em ferramentas computacionais e bases de dados necessárias para o desenvolvimento e teste do modelo matemático e do sistema implementado. Entre os principais recursos empregados, destacam-se:
- **IntelliJ IDEA** – IDE utilizada para o desenvolvimento e organização do sistema em linguagem Java, permitindo versionamento, testes e estruturação modular do código;
- **Java (OpenJDK 11.0.28 – Temurin 11.0.28+6, 64-Bit Server VM)** – linguagem escolhida para implementação da solução computacional, utilizada na modelagem dos algoritmos, estruturas de dados e regras de negócio do sistema;
- **Neo4j** – banco de dados orientado a grafos utilizado para modelagem e armazenamento das relações entre bases, focos de incêndio e recursos operacionais, permitindo consultas estruturadas sobre conexões e caminhos na rede;
- **Supabase** – plataforma backend utilizada para armazenamento e gerenciamento de dados estruturados, autenticação e integração com a aplicação;
- **Bases de dados fornecidas pelo parceiro** – conjunto de dados operacionais contendo informações sobre bases, recursos disponíveis, localização geográfica e registros de ocorrências;
- **Planilhas auxiliares** – utilizadas para organização, limpeza e tratamento preliminar dos dados antes da integração ao sistema.

Esses recursos possibilitam a modelagem, implementação, execução de testes e análise dos resultados obtidos.

### 2.2 Métodos
A metodologia adotada foi estruturada em quatro etapas principais: (i) definição do problema e modelagem matemática, (ii) implementação computacional, (iii) integração modelo–sistema e (iv) validação preliminar.

**2.2.1 Definição do Problema e Modelagem Matemática:**

O problema foi estruturado como um modelo de Programação Linear Inteira (ILP) voltado à alocação quantitativa de recursos às Unidades Prioritárias (UPs) com diferentes níveis de necessidade.
A modelagem foi representada por meio de um grafo direcionado, no qual:
Os nós representam centros de distribuição de recursos (R ou pontos de atendimento);

As arestas representam as rotas da malha viária e os tempos de deslocamento (ex.: possibilidade de envio de recurso, conexão logística ou fluxo viável);

Foram definidas variáveis de decisão inteiras do tipo:
xij = quantidade de recurso () enviada da origem i para a UP 
jx_{ij} = quantidade de recurso() enviada da origem i para a UP 
jxij ​= quantidade de recurso () enviada da origem i para a UP j

O modelo considera:
Restrições de capacidade de envio de recursos;
Restrições de atendimento mínimo ou necessidade das UPs;
Restrições de disponibilidade total de recursos;

A função objetivo foi estruturada para otimizar o tempo de resposta operacional (ex.: minimizar custo logístico, minimizar déficit de atendimento ou maximizar cobertura de necessidade), considerando critérios como a severidade do incêndio, o tempo estimado de deslocamento e a disponibilidade de caminhões e aeronaves.
A escolha por um modelo ILP justifica-se pelo caráter discreto das decisões envolvidas, uma vez que a variável representa quantidade inteira de recursos alocados.

**2.2.2 Desenvolvimento Computacional**

Após a formalização matemática, iniciou-se a implementação do modelo em Java, utilizando a IDE IntelliJ IDEA.

A estrutura do sistema foi organizada segundo os princípios de Programação Orientada a Objetos, com separação entre:
* Camada de modelagem matemática utilizando grafos;
* Camada de processamento dos dados utilizando classes;
* Camada de interface ou web;

Foram implementados métodos responsáveis por:
Leitura e estruturação dos dados de entrada;


Construção das matrizes de parâmetros;
Execução do algoritmo de otimização ILP e ;
Geração dos relatórios de saída contendo a alocação final de recursos.
programação linear inteira

Testes unitários serão realizados para verificar a consistência das restrições e o correto funcionamento da função objetivo.

**2.2.3 Validação e Análise dos Resultados**

A validação inicial será conduzida por meio de cenários simulados, nos quais diferentes níveis de disponibilidade e necessidade serão testados, a fim de observar o comportamento do modelo frente a variações de parâmetros.

Posteriormente, pretende-se realizar testes exploratórios com equipe externa da empresa parceira, com o objetivo de avaliar:
- Coerência dos resultados obtidos;
- Adequação da alocação às necessidades reais;
- Robustez do modelo frente a mudanças de demanda;
- Os resultados serão analisados sob três perspectivas:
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
