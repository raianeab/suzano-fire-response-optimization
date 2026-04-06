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

## 4. Procedimento de Execução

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

---

### Acessando o sistema

1. Abra o navegador e acesse: **http://localhost:5500**
2. Faça login com as credenciais do perfil desejado (Gestor ou Operador)

---

## 5. Evidências de Funcionamento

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

## 6. Solução de Problemas Comuns

| Problema | Causa provável | Solução |
|---|---|---|
| `java` não reconhecido | Java não está no PATH | Reinstalar com a opção "Add to PATH" marcada |
| `mvn` não reconhecido | Maven não está no PATH | Adicionar `bin/` do Maven às variáveis de ambiente |
| `python` não reconhecido | Python não está no PATH | Reinstalar marcando "Add Python to PATH" |
| Compilação falha | Versão errada do Java | Verificar `java -version`; deve ser Java 17 |
| Mapa não carrega | Backend não está rodando | Verificar se o terminal do backend está aberto e sem erros |
| Porta já em uso | Processo anterior ainda ativo | Linux: `lsof -i :8080` e `kill PID`; Windows: `netstat -ano \| findstr :8080` e `taskkill /PID <n> /F` |
