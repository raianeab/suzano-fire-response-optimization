# Documentação do Front-end

 &emsp;Esta documentação detalha a implementação da interface contida na pasta `/apps/webapp`, focando na experiência do operador e na visualização de dados para tomada de decisão.

## 1. Guia de Execução Local

 &emsp;Para rodar o front-end localmente, siga os passos abaixo:

**1.1. 📋 Pré-requisitos**
&emsp;O front-end foi desenvolvido utilizando apenas tecnologias web padrão (HTML, CSS e JavaScript), não exigindo frameworks ou ferramentas de build. Portanto, pode ser executado em qualquer navegador moderno.
Para facilitar a execução local durante o desenvolvimento, recomendamos utilizar o Visual Studio Code com a extensão Live Server.

* **Visual Studio Code** instalado no computador. Para instalar, acesse <https://code.visualstudio.com/download> e selecione o link referente ao seu sistema operacional.
* **Extensão Live Server** instalada no Visual Studio Code.

**1.2. 🚀 Instalação e Execução**
1. **Clonar o Repositório:**
   Abra o terminal e execute:
   ```bash
   git clone https://git.inteli.edu.br/graduacao/2026-1a/t15/g02.git
   ```
2. **Abrir no VS Code:**
   Abra a pasta raiz do projeto no seu Visual Studio Code.

3. **Localizar o Arquivo:**
   No navegador de arquivos (Explorer) do VS Code, navegue até:
`apps/webapp/index.html`

4. **Executar:**
   Clique com o botão direito sobre o arquivo index.html e selecione a opção: "Open with Live Server" (Abrir com Live Server). O projeto abrirá automaticamente no seu navegador padrão no endereço http://127.0.0.1:5500.


 &emsp;As ferramentas utilizadas para desenvolvimento dos gráficos e do front-end foram:

- JavaScript puro (sem React, Vue, Angular)
- CSS customizado com variáveis CSS (sem Bootstrap, Tailwind, etc.)
- HTML vanilla com componentes carregados dinamicamente via fetch()
- Google Fonts para tipografia

 &emsp;Características arquiteturais:

- Roteador customizado simples (router.js) - mapeia rotas para páginas HTML
- Carregamento dinâmico de componentes - sidebar, header e páginas são carregados como HTML fragmentos
- Estrutura modular - componentes reutilizáveis (header, sidebar) e páginas separadas
- MPA dinâmica - carrega HTMLs conforme a navegação, não SPA tradicional
- CSS modular - separação em main.css, components.css, pages.css, etc.

&emsp;Essa arquitetura foi adotada para manter o projeto simples e facilmente iterável durante as sprints iniciais do desenvolvimento. O roteador customizado é responsável por interceptar eventos de navegação e carregar dinamicamente os fragmentos HTML correspondentes às páginas do sistema. Dessa forma, componentes reutilizáveis como `header` e `sidebar` são carregados apenas uma vez e reaproveitados nas diferentes telas da aplicação.


## 2. User Stories Priorizadas

 &emsp;As seguintes User Stories foram principais implementações nesta entrega parcial (sprint 3, primeira versão do front-end funcional).

### 2.1 User Stories - Equipe Operadora: Central (Carlos Alves)

#### US002: Exibir Recomendação na Interface

**Como** Operador da Central, **eu quero** ver a recomendação de alocação calculada pelo sistema apresentada em uma tela clara, **para** revisar a sugestão rapidamente.

**Critérios de Aceitação:**
1. Recomendação deve aparecer em tela única
2. Deve exibir: rastreador(es) recomendado(s), recursos terrestres, recursos aéreos
3. Fonte e tamanho ajustados para leitura rápida sob pressão

<div align="center">
  <img src="artefatos/assets/castradoOcorrencia.gif" width="100%">
  <br>
  <sub>Figura 1 - GIF da Tela de Cadastro de Ocorrências e Sugestão de Rastreadores</sub>
  <br>
  <sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>

#### US003: Visualizar Focos de Incêndio no Mapa com Prioridade Visual

**Como** Operador da Central, **eu quero** ver em um mapa todos os focos de incêndio ativos com cores indicando prioridade (vermelho=alta, laranja=média, amarelo=baixa), **para** identificar rapidamente qual foco precisa de atenção.

**Critérios de Aceitação:**
1. Mapa deve mostrar todos os focos detectados e ativos
2. Focos coloridos por prioridade: vermelho (alta), laranja (média), amarelo (baixa)
3. Mapa permite zoom/pan mantendo clareza visual

<br>
<div align="center">
<sub>Figura 2 - GIF da Página Inicial com interação no Mapa</sub>
<img src="..\artefatos\assets\movimentacaoMapa.gif" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

### 2.2 User Stories - Equipe Executiva: Gestores (Luís Azevedo)

#### US004: Visualizar Status Consolidado em Painel Executivo

**Como** Gestor Executivo, **eu quero** acessar um painel que mostre métricas principais: quantas ocorrências ativas, % de utilização de recursos, **para** ter visão consolidada da situação operacional.

**Critérios de Aceitação:**
1. Painel exibe cards/blocos com: (a) número de ocorrências ativas, (b) % utilização de recursos
2. Informações atualizam automaticamente a cada 30 segundos
3. Acessível via navegador web (desktop e tablet minimum 768px)
4. Carregamento rápido (< 3 segundos)


<br>
<div align="center">
<sub>Figura 3 - GIF da Página Inicial com os gráficos e da tela de histórico de ocorrências com os dados críticos em destaque </sub>
<img src="..\artefatos\assets\telaInicialHistOcorrencia.gif" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

## 3. Correspondência com o Protótipo

A implementação buscou fidelidade ao planejamento visual definido durante a etapa de prototipação, com base nos wireframes e protótipos desenvolvidos previamente. Os wireframes serviram como referência para estruturar a organização das telas, a hierarquia das informações e os fluxos de navegação do sistema.

- **Uso dos wireframes:** os wireframes elaborados no Figma foram utilizados como base estrutural para o desenvolvimento da interface. A partir deles foram definidos elementos como a organização da página inicial, a área de visualização do mapa de ocorrências, o cadastro de ocorrências e a exibição das recomendações do algoritmo.

- **Fidelidade Visual:** o layout para o cadastro de ocorrências e o painel de sugestões foi mantido conforme o protótipo planejado, preservando a organização dos componentes e a lógica de navegação definida na fase de design.

- **Alterações realizadas:** adicionamos um botão que permite adicionar mais de uma ocorrência e visualizar suas respectivas sugestões. Além disso, adicionamos 3 cards de visualização de dados na tela de histórico de ocorrências.


<br>
<div align="center">
<sub>Figura 4 - Tela com botão de adição de mais uma ocorrência em um único cadastro (adicionada após iteração do protótipo)</sub>
<img src="..\artefatos\assets\OcorrenciaAmais.gif" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

<br>
<div align="center">
<sub>Figura 5 - Tela do histórico de ocorrências com 3 cards com visualização de dados em destaque</sub>
<img src="..\artefatos\assets\3cardHistorico.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

- **Justificativa das alterações realizadas:** adicionamos um botão que permite cadastrar múltiplas ocorrências em um único envio de formulário, pois identificamos que, quando mais de um foco de incêndio ocorre simultaneamente, a necessidade de registrar cada ocorrência separadamente torna o processo mais lento e menos eficiente para o operador. Além disso, os três cards adicionados na tela de histórico apresentam indicadores rápidos sobre a quantidade de ocorrências em combate, em supervisão e encerradas, facilitando a visualização de informações importantes para a tomada de decisão.


## 4. Visualização de Dados e Canvas

O elemento central desta entrega é a visualização para tomada de decisão:

- **Estrutura de Canvas:** Implementamos uma área de visualização clara que apresenta as sugestões do algoritmo de forma gráfica e intuitiva.

- **Interatividade:** O operador pode clicar nas opções sugeridas, o que dispara um feedback visual imediato (highlight) indicando a escolha selecionada (isso acontece principalmente na tela principal).

- **Representação Adequada:** Utilizamos elementos visuais (cards/gráficos) que permitem diferenciar rapidamente a prioridade de cada ocorrência.

<br>
<div align="center">
<sub>Para ver a demonstração interações com visualizações de dados apenas reveja a Figura 3.</sub>
</div>
<br>

## 5. Ferramentas de Interface

 &emsp;Os wireframes da interface foram desenvolvidos na ferramenta Figma, permitindo estruturar visualmente as telas e validar os fluxos de navegação do sistema.

 &emsp;Os protótipos de alta fidelidade foram implementados utilizando HTML e CSS, com estilização baseada em princípios de design responsivo, possibilitando a adaptação da interface a diferentes tamanhos de tela. Nesta etapa, o frontend foi desenvolvido apenas para fins de visualização e validação da interface, não possuindo ainda integração com o backend do sistema.

## 6. Próximas Implementações

 &emsp;Algumas funcionalidades previstas para o sistema ainda não foram implementadas nesta etapa do projeto e estão planejadas para a próxima sprint de desenvolvimento. Entre elas, destaca-se a implementação do mapa de visualização das UPs (Unidades de Produção), que permitirá a representação geográfica das ocorrências e dos recursos operacionais diretamente na interface do sistema, com integração ao backend para obtenção e atualização dos dados em tempo real.

 &emsp;Além disso, a seção “Como Rodar”, que apresentará as instruções necessárias para executar a aplicação localmente, também será desenvolvida na próxima sprint. Essa seção terá como objetivo orientar os usuários sobre a configuração do ambiente e a execução da aplicação com a integração completa entre frontend e backend.

## 7. Conclusão

A implementação do front-end da plataforma de prevenção de incêndios florestais resultou em uma interface intuitiva, responsiva e orientada para a tomada de decisão rápida em cenários críticos.

**Principais Conquistas:**

1. **Arquitetura Leve e Escalável:** A abordagem vanilla stack (JavaScript puro, CSS customizado, HTML dinâmico) elimina dependências externas, garantindo desempenho otimizado e facilidade de manutenção sem overhead de frameworks pesados.

2. **Alinhamento com Requisitos:** As três User Stories principais (US002, US003, US004) foram implementadas com sucesso, atendendo às necessidades específicas do Operador da Central (Carlos Alves) e do Gestor Executivo (Luís Azevedo), permitindo visualização clara de recomendações, mapa interativo de focos e painel consolidado de métricas.

3. **Fidelidade ao Design:** O layout mantém elevada fidelidade ao protótipo aprovado, com melhorias iterativas (adição de botão multi-ocorrência, cards de dados no histórico) que agregam valor sem desviar da visão original.

4. **Experiência do Usuário Otimizada:** Componentes modularizados, carregamento dinâmico eficiente e feedback visual imediato garantem uma experiência responsiva compatível com ambientes de pressão operacional.

**Próximas Etapas Recomendadas:**

- Integração com API backend para alimentação dinâmica de dados (focos de incêndio, recursos disponíveis, histórico de ocorrências)
- Implementação de gráficos avançados (D3.js) para análises mais detalhadas no painel executivo
- Testes de usabilidade (guerrilha) com usuários em cenários simulados

A entrega atual fornece uma base sólida e funcional para iterações futuras e integração com o backend da plataforma, além do sistema de decisão em grafos.
