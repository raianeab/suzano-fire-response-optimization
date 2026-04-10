# Aplicação — Apagrafo: Otimização no Combate a Incêndios

## 1. Descrição da Aplicação

O **Apagrafo** é um Sistema de Apoio à Decisão (SAD) desenvolvido para a Suzano, voltado à alocação otimizada de recursos no combate a incêndios florestais. A plataforma processa múltiplas variáveis simultaneamente — tempo de deslocamento, malha viária, disponibilidade de frotas — e fornece recomendações em tempo real sobre quais bases, caminhões e aeronaves devem ser acionados para cada ocorrência.

A solução é composta por:

- **Frontend** — Single Page Application (SPA) com mapa interativo, dashboards e formulários de cadastro.
- **Backend** — Servidor HTTP em Java que expõe uma API REST de alocação, integrada ao banco de dados Supabase e à API de rotas OpenRouteService.
- **Algoritmos de grafos** — Dois algoritmos implementados em Java: SSP (*Successive Shortest Path*) e Network Simplex, usados para calcular a alocação ótima de recursos.

### Perfis de usuário

| Perfil     | Funcionalidades principais                                                              |
|------------|----------------------------------------------------------------------------------------|
| **Gestor** | Dashboard com mapa, gráficos de alocação, histórico de ocorrências                     |
| **Operador** | Dashboard com mapa, cadastro de ocorrências, gestão de rastreadores de veículos       |

---

## 2. Estrutura de Pastas de Código (`/apps`)

```
apps/
├── .env                  # Credenciais (Supabase, OpenRouteService)
├── pom.xml               # Configuração Maven (projeto pai — multi-módulo)
├── start.sh              # Script de inicialização para Linux/macOS
├── start.bat             # Script de inicialização para Windows
│
├── dominio/              # Módulo com as entidades de domínio do problema
│   └── src/main/java/main/
│       ├── OcorrenciaIncendio.java   # Representa um incêndio ativo
│       ├── Rastreadores.java         # Veículos/aeronaves rastreados
│       ├── UnidadeProdutiva.java     # Bases de recursos da Suzano
│       └── ...
│
├── grafo_alg1/           # Algoritmo 1 — SSP (Successive Shortest Path)
│   └── src/main/java/grafo/
│       ├── Grafo.java, No.java, Aresta.java   # Estrutura do grafo
│       ├── SSP.java                           # Algoritmo SSP
│       ├── Dijkstra.java                      # Caminho mínimo auxiliar
│       └── DBScan.java                        # Clustering geográfico
│
├── grafo_alg2/           # Algoritmo 2 — Network Simplex
│   └── src/main/java/grafo2/
│       ├── Grafo.java, No.java, Aresta.java   # Estrutura do grafo
│       ├── NetworkSimplex.java                # Algoritmo Network Simplex
│       ├── ArvoreBase.java                    # Árvore geradora base
│       └── DBScan.java                        # Clustering geográfico
│
├── routing/              # Módulo de backend — API REST e integrações externas
│   └── src/main/java/routing/
│       ├── server/       # ApiServer (porta 8080) e AlocacaoHandler
│       ├── data/         # SupabaseClient (acesso ao banco de dados)
│       ├── costmatrix/   # Cálculo de custos (Haversine e ORS API)
│       ├── integration/  # Construtores de grafo (ponte entre routing e algoritmos)
│       └── config/       # RoutingConfig (leitura do .env)
│
└── webapps/              # Módulo de frontend — SPA
    ├── index.html        # Ponto de entrada da aplicação
    ├── js/
    │   ├── supabase.js   # Conexão com o banco de dados
    │   ├── auth.js       # Autenticação (login/logout)
    │   └── router.js     # Navegação entre páginas
    ├── pages/
    │   ├── login.html
    │   ├── dashboard-gestor.html
    │   ├── dashboard-operador.html
    │   ├── historico-gestor.html
    │   ├── historico-operador.html
    │   ├── ocorrencia-operador.html
    │   ├── rastreadores-operador.html
    │   ├── unidade-produtiva.html
    │   └── ...
    ├── components/       # Sidebar e header reutilizáveis
    └── assets/css/       # Estilos globais
```

---

## 3. Pré-requisitos

| Programa      | Versão mínima | Finalidade                          |
|---------------|---------------|-------------------------------------|
| **Java JDK**  | 17            | Execução do backend (API Java)      |
| **Maven**     | 3.8+          | Compilação do projeto multi-módulo  |
| **Python**    | 3.x           | Servidor HTTP local para o frontend |

### Instalação — Windows

**Java 17**
1. Acesse [https://adoptium.net/](https://adoptium.net/) e baixe o instalador `.msi`
2. Durante a instalação, marque **"Set JAVA_HOME variable"** e **"Add to PATH"**
3. Verifique: `java -version`

**Maven**
1. Acesse [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi) e baixe o zip binário
2. Extraia em `C:\Program Files\Maven`
3. Adicione `C:\Program Files\Maven\apache-maven-3.x.x\bin` ao PATH do sistema (Variáveis de Ambiente)
4. Verifique: `mvn -version`

**Python**
1. Acesse [https://www.python.org/downloads/](https://www.python.org/downloads/) e instale
2. Marque **"Add Python to PATH"** durante a instalação
3. Verifique: `python --version`

### Instalação — Linux (Ubuntu/Debian)

```bash
sudo apt update
sudo apt install openjdk-17-jdk maven python3 -y
```

### Instalação — macOS

```bash
brew install openjdk@17 maven python
sudo ln -sfn $(brew --prefix)/opt/openjdk@17/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-17.jdk
```

---

## 4. Configuração do Projeto

### Baixar o código

Se você recebeu o projeto como `.zip`, extraia em qualquer pasta. Para clonar via Git:

```bash
git clone https://git.inteli.edu.br/graduacao/2026-1a/t15/g02.git
```

### Arquivo de credenciais (`.env`)

O projeto inclui um `.env.example` com o formato necessário. Crie o arquivo real a partir do template:

```bash
cp apps/.env.example apps/.env
```

Edite `apps/.env` com os valores corretos:

```
SUPABASE_URL=https://<seu-projeto>.supabase.co
SUPABASE_KEY=<sua-chave-anonima-do-supabase>
ORS_API_KEY=<chave-da-api-openrouteservice>
```

### Como obter as credenciais

**Supabase (banco de dados):**
1. Acesse [https://supabase.com](https://supabase.com) e faça login
2. Abra o projeto do grupo → **Settings → API**
3. Copie a *Project URL* para `SUPABASE_URL` e a chave *anon / public* para `SUPABASE_KEY`

**OpenRouteService — cálculo de rotas (opcional):**
1. Crie uma conta gratuita em [https://openrouteservice.org/](https://openrouteservice.org/)
2. Gere uma API Key e coloque em `ORS_API_KEY`

> Se `ORS_API_KEY` ficar vazio, o sistema usa automaticamente a estratégia euclidiana corrigida (Haversine), sem necessidade de conta externa.

---

## 5. Procedimento de Execução

### Forma rápida (recomendada)

**Linux / macOS:**
```bash
cd apps
chmod +x start.sh
./start.sh
```

**Windows** — dê duplo clique em `start.bat` ou execute via terminal:
```
cd apps
start.bat
```

O script compila todo o projeto, inicia o backend na porta **8080** e o frontend na porta **5500**. Quando o sistema estiver pronto, será exibida a mensagem:

```
=========================================
  Backend:  http://localhost:8080/api/alocacao
  Frontend: http://localhost:5500
=========================================
```

Para parar: `Ctrl+C` no terminal (Linux/macOS) ou feche as janelas abertas (Windows).

---

### Forma manual (passo a passo)

Se o script não funcionar, execute cada parte separadamente.

**Passo 1 — Compilar o projeto**

```bash
cd apps
mvn install -DskipTests
```

Aguarde `BUILD SUCCESS`.

**Passo 2 — Iniciar o backend**

```bash
mvn -f routing/pom.xml exec:java -Dexec.mainClass="routing.server.ApiServer" -Dexec.classpathScope="compile"
```

Aguarde a mensagem de servidor pronto na porta **8080**. Mantenha o terminal aberto.

**Passo 3 — Iniciar o frontend** (em outro terminal, dentro de `apps/`)

Linux/macOS:
```bash
python3 -m http.server 5500 --directory webapps
```

Windows:
```bash
python -m http.server 5500 --directory webapps
```

---

### Execução pelo VS Code

Esta é a forma mais prática de rodar o projeto durante o desenvolvimento, sem precisar de terminal.

**Passo 1 — Iniciar o backend**

1. Abra a pasta `apps/routing/` no VS Code (ou o workspace `apps/`)
2. Navegue até `routing/src/main/java/routing/server/ApiServer.java`
3. Clique em **Run Without Debugging** (ícone de play sem inseto, ou `Ctrl+F5`)

O VS Code compila o módulo e sobe o servidor na porta **8080** automaticamente. Aguarde a mensagem de servidor pronto no terminal integrado.

**Passo 2 — Iniciar o frontend**

1. No Explorer do VS Code, navegue até `apps/webapps/index.html`
2. Clique com botão direito sobre o arquivo e selecione **"Open with Live Server"**
3. O navegador abrirá automaticamente em `http://127.0.0.1:5500`

> **Requisitos**: extensões [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack) e [Live Server](https://marketplace.visualstudio.com/items?itemName=ritwickdey.LiveServer) instaladas no VS Code.

#### Configuração do workspace (opcional — para rodar via Run and Debug)

Crie os arquivos abaixo dentro de `apps/.vscode/` para habilitar o menu **Run and Debug** (`F5`):

**`apps/.vscode/tasks.json`**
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

**`apps/.vscode/launch.json`**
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

Abra a pasta `apps/` como workspace no VS Code, selecione a configuração desejada em **Run and Debug** e pressione `F5`.

---

### Acessando o sistema

1. Abra o navegador e acesse: **http://localhost:5500**
2. Faça login com as credenciais do perfil desejado (Gestor ou Operador)

---

## 6. Evidências de Funcionamento

### Dashboard do Gestor

O dashboard do gestor exibe um mapa interativo com as ocorrências ativas, os clusters de recursos e as rotas de alocação calculadas pelos algoritmos.

![Dashboard Gestor](assets/dashboard-s4.jpeg)

### Cadastro de Ocorrência (Operador)

O operador registra novas ocorrências de incêndio diretamente pela interface, informando localização, severidade e recursos necessários.

![Cadastro de Ocorrência](assets/cadastro-ocors3.jpeg)

### Fluxo de Cadastro de Ocorrência

Demonstração animada do fluxo completo de cadastro de uma nova ocorrência pelo operador.

![Fluxo de Cadastro](assets/castradoOcorrencia.gif)

### Alocação de Recursos no Mapa

Visualização da alocação de recursos (caminhões, aeronaves) calculada pelo algoritmo selecionado, com rotas desenhadas no mapa.

![Alocação de Recursos](assets/alocar-s4.jpeg)

### Movimentação no Mapa

Navegação interativa pelo mapa com filtros de Unidade Produtiva e raio de busca de recursos.

![Movimentação no Mapa](assets/movimentacaoMapa.gif)

### Histórico de Ocorrências

Tela de histórico que permite ao gestor e ao operador consultarem ocorrências anteriores com seus status e recursos alocados.

![Histórico de Ocorrências](assets\historicoOcorrencia.png)

### Gráficos de Severidade das UPs

Gráfico de linha que compõe em mostrar como está a distribuição de nivieis de severidade.

![Gráficos](assets\dasboardGrafico.png)

### Nova Ocorrência Adicionada

Demonstração da atualização em tempo real do mapa após o registro de uma nova ocorrência.

![Nova Ocorrência](assets\geradorOcorrencia.png)

---

## 7. Solução de Problemas Comuns

| Problema | Causa provável | Solução |
|---|---|---|
| `java` não reconhecido | Java não está no PATH | Reinstalar com a opção "Add to PATH" marcada |
| `mvn` não reconhecido | Maven não está no PATH | Adicionar `bin/` do Maven às variáveis de ambiente |
| `python` não reconhecido | Python não está no PATH | Reinstalar marcando "Add Python to PATH" |
| Compilação falha | Versão errada do Java | Verificar `java -version`; deve ser Java 17 |
| Mapa não carrega | Backend não está rodando | Verificar se o terminal do backend está aberto e sem erros |
| Porta já em uso | Processo anterior ainda ativo | Linux: `lsof -i :8080` e `kill PID`; Windows: `netstat -ano \| findstr :8080` e `taskkill /PID <n> /F` |
| Mapa sem rotas / ocorrências | Banco sem dados ativos | Verificar se há ocorrências ativas no Supabase; conferir console do navegador (F12) |

---

## 8. Dados

### Sobre os arquivos de dados

O projeto usa dois tipos de dados dependendo do modo de execução:

| Arquivo | Origem | Versionado? | Usado por |
|---|---|---|---|
| `data/rastreadores.xlsx` | Sintético (gerado pelo grupo) | ✅ Sim | `grafo_alg1` e `grafo_alg2` standalone |
| `data/Fazendas_MS_com_ID.xlsx` | Dados reais do parceiro Suzano | ❌ Não (dado sensível) | `grafo_alg1` e `grafo_alg2` standalone |

> **A aplicação web completa** (executada via `start.sh` / `start.bat`) lê os dados diretamente do **Supabase**, não dos arquivos Excel. O Excel só é necessário para rodar os módulos `grafo_alg1` e `grafo_alg2` de forma isolada (standalone).

### Se você quer rodar a aplicação web completa

Configure o Supabase conforme descrito na seção [Configuração do Projeto](#4-configuração-do-projeto) e execute via `start.sh` ou `start.bat`. Nenhum arquivo Excel é necessário.

### Se você quer rodar os algoritmos de forma standalone

Os módulos `grafo_alg1` e `grafo_alg2` possuem um `Main.java` que lê dados do Excel para testes isolados.

**Com acesso aos dados do parceiro (Suzano):** coloque os arquivos em:
```
apps/grafo_alg1/data/Fazendas_MS_com_ID.xlsx
apps/grafo_alg2/data/Fazendas_MS_com_ID.xlsx
```

**Sem acesso aos dados do parceiro:** crie um arquivo sintético `Fazendas_MS_com_ID.xlsx` nas mesmas pastas com as colunas abaixo (primeira aba):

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

## 9. Fluxo de Dados

```
Navegador (frontend :5500)
    │
    ├── Login/dados ──────────→ Supabase (banco de dados na nuvem)
    │
    └── Mapa/alocação ────────→ Backend Java (:8080)
                                    │
                                    ├── Lê dados ──────────→ Supabase (UPs, rastreadores, ocorrências)
                                    ├── Calcula rotas ─────→ OpenRouteService API (custos rodoviários)
                                    ├── Agrupa recursos ───→ DBSCAN (clustering geográfico)
                                    └── Otimiza alocação ──→ SSP ou Network Simplex
                                            │
                                            └── JSON com rotas e alocações ──→ Frontend renderiza no mapa
```
