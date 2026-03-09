# Documentação do Front-end

Esta documentação detalha a implementação da interface contida na pasta `/apps/webapp`, focando na experiência do operador e na visualização de dados para tomada de decisão.

## 1. Guia de Execução Local

Para rodar o front-end localmente, siga os passos abaixo:

**1.1. 📋 Pré-requisitos**
* **Visual Studio Code** instalado no computador.
* **Extensão Live Server** instalada no Visual Studio Code.

**1.2. 🚀 Instalação e Execução**
1. **Clonar o Repositório:**
   Abra o terminal e execute:
   ```bash
   git clone [URL_DO_REPOSITORIO]

2. Abrir no VS Code:
   Abra a pasta raiz do projeto no seu Visual Studio Code.

3. Localizar o Arquivo:
   No navegador de arquivos (Explorer) do VS Code, navegue até:
`apps/webapp/index.html`

4. Executar:
   Clique com o botão direito sobre o arquivo index.html e selecione a opção: "Open with Live Server" (Abrir com Live Server). O projeto abrirá automaticamente no seu navegador padrão no endereço http://127.0.0.1:5500.

## 2. User Stories Priorizadas

As seguintes User Stories foram priorizadas e implementadas nesta entrega parcial (sprint 3, primeira versão do front-end funcional)

## 3. Correspondência com o Protótipo

A implementação buscou fidelidade ao planejamento visual, com as seguintes observações:

- Fidelidade Visual: O layout de colunas para o cadastro e o painel lateral de sugestões foram mantidos conforme o protótipo.- Melhorias Realizadas: Refinamos a tipografia e o contraste das cores para garantir acessibilidade (WCAG), facilitando a leitura em ambientes de operação de baixa luminosidade.Justificativa de 

## 4. Visualização de Dados e Canvas 

O elemento central desta entrega é a visualização para tomada de decisão:

- Estrutura de Canvas: Implementamos uma área de visualização clara que apresenta as sugestões do algoritmo de forma gráfica e intuitiva.

- Interatividade: O operador pode clicar nas opções sugeridas, o que dispara um feedback visual imediato (highlight) indicando a escolha selecionada.

- Representação Adequada: Utilizamos elementos visuais (cards/gráficos) que permitem diferenciar rapidamente a prioridade de cada ocorrência.

