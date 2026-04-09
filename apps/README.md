# Sistema de Prevenção e Combate a Incêndios Florestais

Sistema web para alocação otimizada de recursos de combate a incêndios florestais. Utiliza algoritmos de grafos (SSP e Network Simplex) para calcular a melhor distribuição de veículos, aeronaves e equipes entre ocorrências ativas.

---

## Sumário

1. [Pré-requisitos](#pré-requisitos)
2. [Instalação dos pré-requisitos](#instalação-dos-pré-requisitos)
3. [Configuração do projeto](#configuração-do-projeto)
4. [Como rodar](#como-rodar)
5. [Acessando o sistema](#acessando-o-sistema)
6. [Solução de problemas](#solução-de-problemas)
7. [Estrutura do projeto](#estrutura-do-projeto)

---

## Pré-requisitos

Você vai precisar de **3 programas** instalados na sua máquina:

| Programa    | Versão mínima | Para que serve                        |
| ----------- | ------------- | ------------------------------------- |
| **Java JDK** | 17           | Roda o backend (servidor da API)      |
| **Maven**    | 3.8+         | Compila o código Java                 |
| **Python**   | 3.x          | Serve os arquivos do frontend (HTML)  |

---

## Instalação dos pré-requisitos

### Windows

#### Java 17

1. Acesse https://adoptium.net/
2. Clique em **"Latest LTS Release"** e baixe o instalador `.msi` para Windows
3. Execute o instalador. Na tela de opções, marque **"Set JAVA_HOME variable"** e **"Add to PATH"**
4. Após instalar, abra o **Prompt de Comando** (pesquise "cmd" no menu Iniciar) e digite:
   ```
   java -version
   ```
   Deve aparecer algo como `openjdk version "17.x.x"`

#### Maven

1. Acesse https://maven.apache.org/download.cgi
2. Baixe o arquivo **"Binary zip archive"** (ex: `apache-maven-3.9.x-bin.zip`)
3. Extraia o conteúdo para `C:\Program Files\Maven`
4. Adicione ao PATH do sistema:
   - Pesquise **"Variáveis de ambiente"** no menu Iniciar
   - Clique em **"Variáveis de Ambiente"**
   - Em **"Variáveis do sistema"**, selecione `Path` e clique em **Editar**
   - Clique em **Novo** e adicione: `C:\Program Files\Maven\apache-maven-3.9.x\bin`
   - Clique OK em tudo
5. Abra um **novo** Prompt de Comando e teste:
   ```
   mvn -version
   ```

#### Python

1. Acesse https://www.python.org/downloads/
2. Baixe o instalador para Windows
3. **IMPORTANTE**: Na primeira tela do instalador, marque a caixa **"Add Python to PATH"**
4. Clique em "Install Now"
5. Teste no Prompt de Comando:
   ```
   python --version
   ```

---

### Linux (Ubuntu/Debian)

Abra o terminal e execute:

```bash
# Java 17
sudo apt update
sudo apt install openjdk-17-jdk -y

# Maven
sudo apt install maven -y

# Python 3 (geralmente já vem instalado)
sudo apt install python3 -y
```

Verifique as instalações:

```bash
java -version
mvn -version
python3 --version
```

---

### macOS

Abra o Terminal e execute:

```bash
# Instalar Homebrew (se ainda não tiver)
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"

# Java 17
brew install openjdk@17
sudo ln -sfn $(brew --prefix)/opt/openjdk@17/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-17.jdk

# Maven
brew install maven

# Python 3 (geralmente já vem instalado)
brew install python
```

Verifique as instalações:

```bash
java -version
mvn -version
python3 --version
```

---

## Configuração do projeto

### 1. Baixar o código

Se você recebeu o projeto como um `.zip`, extraia-o em qualquer pasta.

Se for clonar do Git:
```bash
git clone https://git.inteli.edu.br/graduacao/2026-1a/t15/g02.git
```

### 2. Arquivo de configuração (.env)

O projeto inclui um arquivo `.env.example` com o formato necessário. Você precisa criar o arquivo `.env` real com as credenciais:

```bash
cp apps/.env.example apps/.env
```

Depois edite `apps/.env` com os valores corretos:

```
SUPABASE_URL=https://<seu-projeto>.supabase.co
SUPABASE_KEY=<sua-chave-anonima-do-supabase>
ORS_API_KEY=<chave-da-api-openrouteservice>
```

#### Como obter as credenciais

**Supabase (banco de dados):**
1. Acesse [https://supabase.com](https://supabase.com) e faça login
2. Abra o projeto do grupo
3. Vá em **Settings → API**
4. Copie a **Project URL** para `SUPABASE_URL`
5. Copie a chave **anon / public** para `SUPABASE_KEY`

> Se você **não tem acesso ao projeto Supabase**, consulte a seção [Dados](#dados) abaixo.

**OpenRouteService (cálculo de rotas — opcional):**
1. Crie uma conta gratuita em [https://openrouteservice.org/](https://openrouteservice.org/)
2. Gere uma API Key e coloque em `ORS_API_KEY`

> Se `ORS_API_KEY` ficar vazio, o sistema usa automaticamente a estratégia euclidiana corrigida (Haversine), sem necessidade de conta externa.

---

## Como rodar

### Forma rápida (recomendada)

#### Linux / macOS

```bash
cd apps
chmod +x start.sh
./start.sh
```

#### Windows

Navegue até a pasta `apps` no Explorador de Arquivos e dê **duplo-clique** em `start.bat`.

Ou pelo Prompt de Comando:
```
cd apps
start.bat
```

O script vai:
1. Compilar todo o projeto automaticamente
2. Iniciar o servidor backend na porta **8080**
3. Iniciar o servidor frontend na porta **5500**
4. Mostrar os endereços para acessar

Quando aparecer a mensagem abaixo, o sistema está pronto:

```
=========================================
  Backend:  http://localhost:8080/api/alocacao
  Frontend: http://localhost:5500
=========================================
```

Para **parar** o sistema:
- **Linux/macOS**: pressione `Ctrl+C` no terminal
- **Windows**: feche as janelas de terminal que foram abertas

---

### Forma manual (passo a passo)

Se o script não funcionar, você pode rodar cada parte manualmente.

#### Passo 1: Compilar o projeto

Abra o terminal na pasta `apps/` e execute:

```bash
mvn install -DskipTests
```

Aguarde a mensagem `BUILD SUCCESS`.

#### Passo 2: Iniciar o backend

No mesmo terminal (ou em um novo), execute:

```bash
mvn -f routing/pom.xml exec:java -Dexec.mainClass="routing.server.ApiServer" -Dexec.classpathScope="compile"
```

Aguarde aparecer a mensagem indicando que o servidor está rodando na porta 8080. **Mantenha este terminal aberto.**

#### Passo 3: Iniciar o frontend

Abra **outro terminal** na pasta `apps/` e execute:

**Linux/macOS:**
```bash
python3 -m http.server 5500 --directory webapps
```

**Windows:**
```
python -m http.server 5500 --directory webapps
```

**Mantenha este terminal aberto também.**

---

### Execução pelo VS Code

O VS Code pode executar cada aplicação diretamente pelo botão **Run** (ou `F5`). Crie os arquivos abaixo dentro de `apps/.vscode/`:

#### `apps/.vscode/tasks.json`

```json
{
    "version": "2.0.0",
    "tasks": [
        {
            "label": "mvn: install todos os módulos",
            "type": "shell",
            "command": "mvn install -DskipTests",
            "options": { "cwd": "${workspaceFolder}" },
            "group": "build",
            "presentation": { "reveal": "always", "panel": "shared" },
            "problemMatcher": "$javac"
        },
        {
            "label": "mvn: install grafo_alg1",
            "type": "shell",
            "command": "mvn install -pl dominio,grafo_alg1 -am -DskipTests",
            "options": { "cwd": "${workspaceFolder}" },
            "group": "build",
            "presentation": { "reveal": "always", "panel": "shared" },
            "problemMatcher": "$javac"
        },
        {
            "label": "mvn: install grafo_alg2",
            "type": "shell",
            "command": "mvn install -pl dominio,grafo_alg2 -am -DskipTests",
            "options": { "cwd": "${workspaceFolder}" },
            "group": "build",
            "presentation": { "reveal": "always", "panel": "shared" },
            "problemMatcher": "$javac"
        }
    ]
}
```

#### `apps/.vscode/launch.json`

```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "type": "java",
            "name": "Algoritmo 1 (SSP)",
            "request": "launch",
            "mainClass": "grafo.Main",
            "projectName": "grafo_alg1",
            "cwd": "${workspaceFolder}/grafo_alg1",
            "preLaunchTask": "mvn: install grafo_alg1"
        },
        {
            "type": "java",
            "name": "Algoritmo 2 (Network Simplex)",
            "request": "launch",
            "mainClass": "grafo2.Main",
            "projectName": "grafo_alg2",
            "cwd": "${workspaceFolder}/grafo_alg2",
            "preLaunchTask": "mvn: install grafo_alg2"
        },
        {
            "type": "java",
            "name": "Routing API Server",
            "request": "launch",
            "mainClass": "routing.server.ApiServer",
            "projectName": "routing",
            "cwd": "${workspaceFolder}/routing",
            "preLaunchTask": "mvn: install todos os módulos"
        }
    ]
}
```

Abra a pasta `apps/` como workspace no VS Code, selecione a configuração desejada no menu **Run and Debug** e pressione `F5`.

Para abrir com o front, use a extensão, Open Live Server, ao clicar no index.html

> **Requisito**: extensão [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack) instalada no VS Code.

---

## Acessando o sistema

1. Abra o navegador (Chrome, Firefox, Edge, etc.)
2. Acesse: **http://localhost:5500**
3. Você será redirecionado para a tela de login

### Tipos de usuário

O sistema possui dois perfis com funcionalidades diferentes:

| Perfil       | Funcionalidades                                                       |
| ------------ | --------------------------------------------------------------------- |
| **Gestor**   | Dashboard com mapa, gráficos de alocação, histórico de ocorrências    |
| **Operador** | Dashboard com mapa, cadastro de ocorrências, gestão de rastreadores   |

### Funcionalidades do Dashboard

- **Mapa interativo**: mostra ocorrências de incêndio, clusters de recursos e rotas de alocação
- **Algoritmo de alocação**: escolha entre SSP (Algoritmo 1) ou Network Simplex (Algoritmo 2) no seletor do mapa
- **Filtro por UP**: clique em uma Unidade Produtiva para ver os recursos alocados
- **Filtro de raio**: ajuste o raio máximo de busca de recursos
- **Gráficos**: distribuição de recursos, severidade das ocorrências, status

---

## Solução de problemas

### "java não é reconhecido como comando"

O Java não está no PATH do sistema. Reinstale seguindo as instruções acima, garantindo que a opção de adicionar ao PATH está marcada.

### "mvn não é reconhecido como comando"

O Maven não está no PATH. No Windows, siga o passo de adicionar a pasta `bin` do Maven às variáveis de ambiente.

### "python não é reconhecido como comando"

No Windows, reinstale o Python marcando **"Add Python to PATH"**. No Linux, use `python3` em vez de `python`.

### A compilação falha com erros

Verifique se está usando Java 17:
```bash
java -version
```
Se aparecer uma versão diferente (ex: 11 ou 21), instale o JDK 17 e configure o `JAVA_HOME`:

**Windows:**
```
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.x.x
```

**Linux/macOS:**
```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
```

### O mapa não carrega / não mostra rotas

- Verifique se o backend está rodando (terminal do backend aberto e sem erros)
- Verifique se existem ocorrências ativas no banco de dados
- Abra o console do navegador (F12 → aba Console) para ver mensagens de erro

### Porta já em uso

Se aparecer erro de porta ocupada:

**Linux/macOS:**
```bash
# Descobrir o que está usando a porta 8080
lsof -i :8080
# Encerrar o processo (substitua PID pelo número mostrado)
kill PID
```

**Windows:**
```
netstat -ano | findstr :8080
taskkill /PID <numero> /F
```

---

## Dados

### Sobre os arquivos de dados

O projeto usa dois tipos de dados dependendo do modo de execução:

| Arquivo | Origem | Versionado? | Usado por |
|---|---|---|---|
| `data/rastreadores.xlsx` | Sintético (gerado pelo grupo) | ✅ Sim | grafo_alg1 e grafo_alg2 standalone |
| `data/Fazendas_MS_com_ID.xlsx` | Dados reais do parceiro Suzano | ❌ Não (dado sensível) | grafo_alg1 e grafo_alg2 standalone |

> **A aplicação web completa** (executada via `start.sh` / `start.bat`) **lê os dados diretamente do Supabase**, não dos arquivos Excel. O Excel só é necessário para rodar os módulos `grafo_alg1` e `grafo_alg2` de forma isolada (standalone).

---

### Se você quer rodar a aplicação web completa

Configure o Supabase conforme descrito na seção [Configuração do projeto](#configuração-do-projeto) acima e execute via `start.sh` ou `start.bat`. Não é necessário nenhum arquivo Excel.

---

### Se você quer rodar os algoritmos de forma standalone

Os módulos `grafo_alg1` e `grafo_alg2` possuem um `Main.java` que lê dados do Excel para testes isolados dos algoritmos.

**Se você tem acesso aos dados do parceiro (Suzano):**

Coloque os arquivos recebidos nas pastas:
```
apps/grafo_alg1/data/Fazendas_MS_com_ID.xlsx
apps/grafo_alg2/data/Fazendas_MS_com_ID.xlsx
```

**Se você não tem acesso aos dados do parceiro:**

Crie um arquivo `Fazendas_MS_com_ID.xlsx` com dados sintéticos nas mesmas pastas. O arquivo deve conter as seguintes colunas na primeira aba:

| Coluna | Conteúdo |
|---|---|
| 0 | Código UP |
| 1 | ID (número) |
| 2 | Nome da Fazenda |
| 3 | Área (ha) |
| 4 | Nome do Núcleo |
| 5 | Longitude (X) |
| 6 | Latitude (Y) |
| 7 | Estado/Base |

O arquivo `rastreadores.xlsx` já está incluído no repositório com dados sintéticos e não precisa ser substituído.

---

## Estrutura do projeto

```
apps/
├── .env                  # Credenciais (Supabase, OpenRouteService) — não versionado
├── .env.example          # Template do arquivo de credenciais
├── start.sh              # Script de inicialização (Linux/macOS)
├── start.bat             # Script de inicialização (Windows)
├── pom.xml               # Configuração Maven (projeto pai)
│
├── dominio/              # Entidades do domínio (Java)
│   └── src/main/java/dominio/
│       ├── OcorrenciaIncendio.java
│       ├── Rastreadores.java
│       ├── UnidadeProdutiva.java
│       └── ...
│
├── grafo_alg1/           # Algoritmo 1 — SSP (Successive Shortest Path)
│   └── src/main/java/grafo/
│       ├── Grafo.java, No.java, Aresta.java
│       ├── SSP.java, Dijkstra.java
│       └── DBScan.java
│
├── grafo_alg2/           # Algoritmo 2 — Network Simplex
│   └── src/main/java/grafo2/
│       ├── Grafo.java, No.java, Aresta.java
│       ├── NetworkSimplex.java, ArvoreBase.java
│       └── DBScan.java
│
├── routing/              # Backend — servidor HTTP e integrações
│   └── src/main/java/routing/
│       ├── server/       # ApiServer (porta 8080), AlocacaoHandler
│       ├── data/         # SupabaseClient (acesso ao banco)
│       ├── costmatrix/   # Cálculo de custos (Haversine, ORS API)
│       ├── integration/  # Construtores de grafo (ponte entre routing e algoritmos)
│       └── config/       # RoutingConfig (.env)
│
└── webapps/              # Frontend — SPA (Single Page Application)
    ├── index.html        # Página principal
    ├── js/
    │   ├── supabase.js   # Conexão com o banco
    │   ├── auth.js       # Login/logout
    │   └── router.js     # Navegação entre páginas
    ├── pages/
    │   ├── dashboard-gestor.html
    │   ├── dashboard-operador.html
    │   ├── historico-*.html
    │   └── ...
    ├── components/       # Sidebar, header
    └── assets/css/       # Estilos
```

### Fluxo de dados

```
Navegador (frontend :5500)
    │
    ├── Login/dados ──────→ Supabase (banco de dados na nuvem)
    │
    └── Mapa/alocação ───→ Backend Java (:8080)
                               │
                               ├── Lê dados ──→ Supabase (UPs, rastreadores, ocorrências)
                               ├── Calcula rotas ──→ OpenRouteService API (custos rodoviários)
                               ├── Agrupa recursos ──→ DBSCAN (clustering geográfico)
                               └── Otimiza alocação ──→ SSP ou Network Simplex
                                       │
                                       └── JSON com rotas e alocações ──→ Frontend renderiza no mapa
```
