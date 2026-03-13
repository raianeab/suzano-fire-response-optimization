# Projeto grafo_alg1

Este é o projeto `grafo_alg1` do repositório, desenvolvido em **Java
17** e organizado com **Maven**.

Esse módulo é responsável pela **construção do grafo logístico e
execução do algoritmo de alocação de recursos**, utilizando estruturas
de grafos e algoritmos de caminho mínimo.

O projeto depende do módulo `dominio`, que contém as entidades
utilizadas pelo sistema.

O objetivo deste README é descrever como **configurar, compilar e
executar o projeto no Visual Studio Code**.

------------------------------------------------------------------------

## Pré-requisitos

Antes de rodar o projeto, você precisa ter instalado em sua máquina:

-   **Java 17** (OpenJDK 17 ou Oracle JDK 17)
-   **Apache Maven 3.6+**
-   O módulo **dominio já instalado no Maven local**

Para verificar:

``` bash
java -version
mvn -version
```

------------------------------------------------------------------------

## Clonando o repositório

``` bash
git clone https://git.inteli.edu.br/graduacao/2026-1a/t15/g02.git
cd g02/apps/grafo_alg1
```

------------------------------------------------------------------------

## Estrutura do projeto

``` bash
grafo_alg1/
├── src/
│   └── main/java/
│       └── grafo/
│           ├── Aresta.java
│           ├── Dijkstra.java
│           ├── Grafo.java
│           ├── Main.java
│           ├── No.java
│           ├── ResultadoAlocacao.java
│           └── SSP.java
│
├── pom.xml
└── target/
```

-   `src/main/java` contém o código-fonte do algoritmo de grafo.
-   `pom.xml` contém a configuração do Maven e a dependência do módulo
    `dominio`.
-   `target/` contém os arquivos gerados na compilação.

------------------------------------------------------------------------

## Instalando a dependência dominio

Antes de compilar o `grafo_alg1`, é necessário instalar o módulo
`dominio` no repositório local do Maven.

Entre na pasta do domínio:

``` bash
cd ../dominio
```

Execute:

``` bash
mvn clean install
```

Isso irá gerar os artefatos dentro de:

    ~/.m2/repository/br/com/g02/dominio/1.0-SNAPSHOT

Após isso, volte para o módulo do grafo:

``` bash
cd ../grafo_alg1
```

------------------------------------------------------------------------

## Compilando o projeto

Para compilar o módulo e gerar os arquivos `.class`:

``` bash
mvn clean package
```

O diretório `target/` será criado automaticamente.

Os arquivos compilados estarão em:

    target/classes

------------------------------------------------------------------------

## Executando o projeto

A aplicação pode ser executada a partir da classe `Main`.

Execute:

``` bash
java -cp target/grafo_alg1-1.0-SNAPSHOT.jar grafo.Main
```

O programa irá:

1.  Ler os dados das planilhas
2.  Construir o grafo logístico
3.  Executar o algoritmo de alocação de recursos
4.  Gerar um relatório logístico no terminal

------------------------------------------------------------------------

## Executando no Visual Studio Code

### 1. Instalar o Java Extension Pack

No VSCode:

-   Abra a aba **Extensões**
-   Procure por **Java Extension Pack**
-   Clique em **Instalar**

Esse pacote inclui:

-   Java Language Support
-   Debugger for Java
-   Maven Support
-   Java Test Runner

------------------------------------------------------------------------

### 2. Abrir o projeto

Abra a pasta:

    apps/grafo_alg1

no VSCode.

O VSCode detectará automaticamente o projeto Maven.

------------------------------------------------------------------------

### 3. Executar o programa

Abra o arquivo:

    Main.java

e clique em **Run ▶** acima do método `main`.

O programa será executado diretamente no terminal integrado do VSCode.

------------------------------------------------------------------------

### 4. Executar os testes

Para executar os testes unitários:

1. Clique no ícone de **Beaker** (ícone de teste) na barra lateral esquerda do VSCode
2. Clique no botão **Executar Testes** (ícone de play)

Os testes serão executados e o resultado será exibido na aba de testes do VSCode.

Você pode também executar os testes via terminal com:

``` bash
mvn test
```

------------------------------------------------------------------------

## Observações importantes

-   O diretório `target/` é gerado automaticamente pelo Maven.
-   Ele **não deve ser versionado no Git**.

Exemplo de `.gitignore`:

``` bash
# Maven
target/

# VSCode
.vscode/

# IntelliJ
.idea/
*.iml
```

------------------------------------------------------------------------

## Comandos úteis do Maven

| Comando | Descrição |
|--------|-----------|
| `mvn compile` | Compila o código |
| `mvn package` | Compila e gera o .jar |
| `mvn clean` | Remove o diretório target |
| `mvn clean install` | Compila e instala dependências no Maven local |

Com isso, qualquer pessoa que clonar o repositório conseguirá **compilar
e executar o algoritmo de grafo logístico** presente no módulo
`grafo_alg1`.