# Projeto Dominio

Este é o projeto `dominio` do repositório, desenvolvido em Java 11, organizado com Maven e utilizando JUnit 4 para testes.  

O README descreve como configurar, compilar e gerar documentação e testes do projeto. O objetivo dessas instruções é fazer com que o projeto seja executado no `Visual Studio Code` sem apresentar erros.

---

## Pré-requisitos

Antes de rodar o projeto, você precisa ter instalado em sua máquina:

- **Java 11** (OpenJDK 11 ou Oracle JDK 11)
- **Apache Maven 3.6+**
- Navegador de internet para abrir o Javadoc

> Para verificar, rode:
```bash
java -version
mvn -version
```
> Clonando o repositório
```bash
git clone https://git.inteli.edu.br/graduacao/2026-1a/t15/g02.git
cd /apps/dominio
```
Estrutura do projeto
```bash
dominio/
├── src/
│   ├── main/java/       # Código-fonte
│   └── test/java/       # Testes unitários
├── pom.xml              # Configuração Maven
└── target/              # Build gerado pelo Maven (compilação, javadoc, testes)
```
## Compilando o projeto

### Para compilar o módulo e gerar os arquivos .class dentro do target/classes:

```bash
 mvn clean site
```
- O diretório target/ será criado automaticamente.

- Arquivos .class do código principal estarão em target/classes.

- Arquivos .class dos testes estarão em target/test-classes.

- A documentação será gerada em `target/site/apidocs/index.html`

#### Para abrir no navegador (Linux):
```bash
xdg-open target/site/apidocs/index.html
```
#### No Windows:
```bash
start target\site\apidocs\index.html
```
#### No macOS:
```bash
open target/site/apidocs/index.html
```
- Observação: Use sempre este index.html dentro de apidocs/ para acessar seus Javadocs.

### Rodando os testes

Para executar os testes unitários do projeto:
```bash
mvn test
```
Os relatórios de teste são gerados em: `target/surefire-reports`

Os relatórios de teste são gerados em: `target/surefire-reports`.

---

#### Executando os testes diretamente no Visual Studio Code

1. **Instalar o Java Extension Pack**  
   - Abra o VSCode e vá até a aba de **Extensões** (ícone de quadrado com cantos destacados).  
   - Procure por **"Java Extension Pack"** e clique em **Instalar**.  
     > Esse pacote instala todas as ferramentas necessárias para Java, incluindo **Java Language Support**, **Debugger for Java** e **Java Test Runner**.

2. **Abrir a aba de Testes**  
   - Após instalar o Extension Pack, na barra lateral do VSCode aparecerá um ícone de **Testes** (uma espécie de tubo de ensaio).  
   - Clique nele para abrir a aba de **Testing**.

3. **Rodar os testes**  
   - Para **rodar todos os testes** do projeto, clique no botão **Run Tests** no topo da aba de testes.  
   - Para **rodar apenas um teste específico**, clique em **Run Test** ao lado do método ou da classe desejada.

4. **Visualizar resultados**  
   - O VSCode exibirá quais testes passaram e quais falharam diretamente na aba de Testing.  
   - Você também pode expandir cada teste para ver detalhes, mensagens de erro e stack traces.


### Observações importantes

- O diretório target/ não deve ser versionado. Ele é gerado pelo Maven.

- O projeto utiliza UTF-8 como codificação padrão.

- Para configurar seu ambiente no VSCode, a pasta .vscode/ também é ignorada no Git.

Exemplo de .gitignore:
```bash
# Maven
target/

# VSCode
.vscode/

# IntelliJ
.idea/
*.iml
```
## Comandos úteis do Maven

| Comando                | Descrição                                              |
|------------------------|--------------------------------------------------------|
| `mvn compile`          | Compila o código principal.                            |
| `mvn test`             | Executa os testes unitários.                           |
| `mvn javadoc:javadoc`  | Gera a documentação Javadoc.                           |
| `mvn clean`            | Remove o diretório `target/`.                          |
| `mvn clean install`    | Limpa, compila, testa e instala no repositório local. |


Com isso, qualquer pessoa que clonar o repositório terá tudo necessário para compilar, testar e consultar a documentação do módulo dominio.