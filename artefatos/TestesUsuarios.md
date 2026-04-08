# Testes de Usuários — Registro Completo

---

## 1. Introdução

Este documento registra o planejamento e a estrutura dos testes de usabilidade elaborados sobre o sistema **Apagrafo**, desenvolvido para a Suzano como solução de apoio ao combate a incêndios florestais e gerenciamento de recursos. O sistema utiliza algoritmos de otimização baseados em grafos para recomendar a alocação de recursos (aeronaves, veículos, brigadistas) às Unidades Produtivas (UPs) com ocorrências ativas.

Foram planejados **três casos de teste**, um por categoria:

- **Teste de Visualização:** avalia se o usuário consegue interpretar e compreender os elementos visuais apresentados na tela.
- **Teste de Conteúdo:** avalia se o usuário entende o significado das informações exibidas, sem necessariamente interagir com o sistema.
- **Teste de Tarefas:** avalia se o usuário consegue completar uma ação específica dentro do sistema de forma autônoma.

A metodologia adotada em todos os casos foi a **técnica do funil** (Nielsen Norman Group), que parte de perguntas abertas e exploratórias em direção a questões cada vez mais específicas e direcionadas. Essa abordagem permite observar como o usuário interpreta a interface de forma espontânea antes de ser guiado para aspectos concretos do sistema, evitando a indução de respostas nas etapas iniciais.

Os testes foram planejados de forma assíncrona, com cada aluno elaborando seu roteiro de forma independente como atividade ponderada da semana 10. Os testes foram conduzidos presencialmente, com sessões individuais de aproximadamente 20 minutos em ambiente controlado com notebook e acesso ao protótipo do sistema.

---

## 2. Roteiro de Testes

---

### 🔵 TC-01 — Teste de Visualização
### Pop-up de Informações dos Algoritmos

**Responsável:** Raiane Araujo Brandão  
**Tela analisada:** Tela de Histórico de Ocorrências → aba "Detalhes" → botão "i" ao lado do nome do algoritmo 
**Objetivo:** Descobrir se os usuários (Gestores) conseguem, de forma espontânea, localizar e compreender as informações sobre os algoritmos de otimização apresentadas no pop-up, sem auxílio externo.

**Contexto apresentado ao usuário:**
> *"Na tela de Histórico de Ocorrências, cada card exibe qual algoritmo gerou a alocação de recursos. Ao clicar no botão 'i' ao lado do nome do algoritmo, um pop-up modal se abre com a descrição técnica do método utilizado."*

**Algoritmos cobertos pelo teste:**
- **Algoritmo 1 — Sucessivos Caminhos Mais Curtos (SSP):** usa Dijkstra iterativamente para encontrar o caminho de menor custo entre rastreadores e UPs até esgotar a demanda.
- **Algoritmo 2 — Otimização Alternativa (Network Simplex):** opera sobre árvore geradora da rede de fluxo, realizando pivoteamentos para minimizar o custo total.

**Fluxo de navegação necessário para o teste:**

| Passo | Tela | Ação |
|-------|------|------|
| 1 | Dashboard do Gestor (Login) | Acessar o sistema |
| 2 | Histórico de Ocorrências | Localizar card de ocorrência |
| 3 | Aba "Detalhes" (fechada → aberta) | Expandir os detalhes da ocorrência |
| 4 | Botão "i" ao lado do algoritmo | Clicar para abrir o pop-up |
| 5 | Pop-up do Algoritmo 1 ou 2 | Ler a descrição do método |

**Sequência de ações planejadas:**

| Etapa | Ação / Pergunta | Objetivo |
|-------|----------------|----------|
| 1 | "Ao olhar para essa tela, o que chama mais a sua atenção? O que você consegue identificar sobre como os recursos foram alocados nessa ocorrência?" | Coletar percepção espontânea da interface sem direcionamento |
| 2 | "Você percebeu alguma informação sobre o método ou critério utilizado pelo sistema para fazer essa alocação? Como você chegou a essa informação?" | Verificar se o usuário descobre os elementos de algoritmo por conta própria |
| 3 | "Se você quisesse entender melhor por que o sistema escolheu determinados recursos para essa ocorrência, o que você faria nessa tela?" | Avaliar comportamento de busca ativa de informação |
| 4 | "Você viu o botão 'i' ao lado do nome do algoritmo?" | Verificar localização do elemento e expectativa do usuário |
| 5 | "Após ler o conteúdo do pop-up, você consegue explicar com suas próprias palavras a diferença entre os dois algoritmos disponíveis no sistema?" | Verificar clareza e compreensão do conteúdo exibido |

**Resultado esperado:** O usuário localiza o botão "i", abre o pop-up correspondente e compreende, em linhas gerais, qual método foi aplicado na alocação — diferenciando o Algoritmo 1 do Algoritmo 2 com base na descrição apresentada.

---

### 🟡 TC-02 — Teste de Conteúdo
### Tabela de Rastreadores

**Responsável:** Eduardo Jesus Tavares Sant'Anna  
**Tela analisada:** Tela de Rastreadores 
**Objetivo:** Garantir que a tabela de rastreadores transmite clareza sobre as informações exibidas e que o usuário percebe a possibilidade de edição dos dados sem que isso seja explicitamente indicado.

**Contexto apresentado ao usuário:**
> *"Você é um operador e está verificando a tela de rastreador, com o objetivo de garantir que nenhum dado esteja incorreto no sistema."*

**Sequência de ações planejadas:**

| Etapa | Momento | Ação / Pergunta | Objetivo | Resultados 
|-------|---------|----------------|----------|
| 1 | Antes | Apresentar a tela de rastreadores sem dar instruções | Observar reação inicial e leitura espontânea |
| 2 | Antes | "Você entende o que essa página é?" | Verificar compreensão da identidade e propósito da tela |
| 3 | Durante | "Você consegue entender as informações que estão sendo repassadas pela tabela à sua frente?" | Verificar leitura e interpretação do conteúdo tabular |
| 4 | Durante | "Conseguiria explicar para uma pessoa qualquer o que está nessa página de forma clara?" | Avaliar clareza e explicabilidade do conteúdo para um leigo |
| 5 | Durante | "Você percebe que dá para fazer mais do que só observar?" | Verificar percepção espontânea da funcionalidade de edição |

**Resultado esperado:** O usuário compreende os dados de cada rastreador exibidos na tabela e percebe que há a possibilidade de editar informações incorretas, sem que isso precise ser explicitamente cobrado durante o teste.

---

### 🟢 TC-03 — Teste de Tarefas
### Criar uma Nova Ocorrência

**Responsável:** Antônio Augusto Tavares Ribeiro André  
**Tela analisada:** Dashboard → Tela de Adicionar Ocorrência  
**Objetivo:** Verificar se o usuário consegue identificar a necessidade de registrar uma ocorrência, localizar a funcionalidade correta dentro da interface e completar o processo de criação sem dúvidas ou erros significativos.

**Cenário apresentado ao usuário:**
> *"Você identificou um foco de incêndio. Precisa registrá-lo no sistema para iniciar o processo de alocação de recursos."*

**Fluxo esperado:** Dashboard → Tela de Ocorrências → Botão Adicionar → Preencher dados → Confirmar

**Sequência de ações planejadas:**

| Etapa | Ação / Pergunta | Objetivo |
|-------|----------------|----------|
| 1 | "O que você faria ao identificar um foco de incêndio usando esse sistema?" | Verificar a intenção e o raciocínio inicial do usuário |
| 2 | "Onde você procuraria no sistema para registrar essa situação?" | Verificar navegabilidade e localização da funcionalidade |
| 3 | "O que você acha que a página de Ocorrências faz?" | Verificar compreensão da finalidade da tela |
| 4 | "O que você acha que o botão de adicionar faz dentro da tela de ocorrências?" | Verificar clareza do elemento de ação principal |
| 5 | "Crie uma ocorrência para esse cenário." | Executar a tarefa completa na interface |

**Resultado esperado:** O usuário deve conseguir localizar o botão de criação de ocorrência, entender sua função e completar o processo de registro sem dúvidas ou erros significativos.

---

## 3. Tabulação dos Testes

> As tabelas abaixo devem ser preenchidas pelo aluno condutor de cada sessão **durante ou imediatamente após** a realização do teste com cada participante. Registre as respostas e observações com fidelidade ao que o usuário expressou.

---

### TC-01 — Visualização — Pop-up de Informações dos Algoritmos
**Condutor:** Raiane Araujo Brandão

| Pergunta | Participante 1 | Participante 2 | Participante 3 |
|----------|---------------|---------------|---------------|
| **P1 —** "Ao olhar para essa tela, o que chama mais a sua atenção? O que você consegue identificar sobre como os recursos foram alocados nessa ocorrência?" | | | |
| **P2 —** "Você percebeu alguma informação sobre o método ou critério utilizado pelo sistema para fazer essa alocação? Como você chegou a essa informação?" | | | |
| **P3 —** "Se você quisesse entender melhor por que o sistema escolheu determinados recursos para essa ocorrência, o que você faria nessa tela?" | | | |
| **P4 —** "Você viu o botão 'i' ao lado do nome do algoritmo?" | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não |
| **P5 —** "Após ler o conteúdo do pop-up, você consegue explicar com suas próprias palavras a diferença entre os dois algoritmos disponíveis no sistema?" | | | |
| **Conseguiu abrir o pop-up sem ajuda?** | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não |
| **Diferenciou os dois algoritmos?** | ☐ Sim / ☐ Parcial / ☐ Não | ☐ Sim / ☐ Parcial / ☐ Não | ☐ Sim / ☐ Parcial / ☐ Não |
| **Observações gerais do condutor** | | | |

---

### TC-02 — Conteúdo — Tabela de Rastreadores
**Condutor:** Eduardo Jesus Tavares Sant'Anna

| Pergunta | Participante 1 | Participante 2 | Participante 3 |
|----------|---------------|---------------|---------------|
| **P1 —** Reação inicial ao ver a tela (registrar comportamento observado antes de qualquer pergunta) | | | |
| **P2 —** "Você entende o que essa página é?" | | | |
| **P3 —** "Você consegue entender as informações que estão sendo repassadas pela tabela à sua frente?" | | | |
| **P4 —** "Conseguiria explicar para uma pessoa qualquer o que está nessa página de forma clara?" | | | |
| **P5 —** "Você percebe que dá para fazer mais do que só observar?" | | | |
| **Identificou o propósito da tela?** | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não |
| **Percebeu a funcionalidade de edição espontaneamente?** | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não |
| **Observações gerais do condutor** | | | |

---

### TC-03 — Tarefa — Criar uma Nova Ocorrência
**Condutor:** Antônio Augusto Tavares Ribeiro André

| Pergunta | Participante 1 | Participante 2 | Participante 3 |
|----------|---------------|---------------|---------------|
| **P1 —** "O que você faria ao identificar um foco de incêndio usando esse sistema?" | | | |
| **P2 —** "Onde você procuraria no sistema para registrar essa situação?" | | | |
| **P3 —** "O que você acha que a página de Ocorrências faz?" | | | |
| **P4 —** "O que você acha que o botão de adicionar faz dentro da tela de ocorrências?" | | | |
| **P5 —** "Crie uma ocorrência para esse cenário." | | | |
| **Localizou a funcionalidade sem ajuda?** | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não |
| **Completou a criação da ocorrência?** | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não | ☐ Sim / ☐ Não |
| **Tempo total da tarefa** | | | |
| **Observações gerais do condutor** | | | |

---

## 4. Resultados dos Testes

> Esta seção deve ser preenchida pelo grupo **após a consolidação de todos os dados** coletados na Seção 3. Para cada teste, analise os padrões encontrados entre os participantes, destaque os principais achados e registre as conclusões coletivas.

---

### TC-01 — Visualização — Pop-up de Informações dos Algoritmos

**Análise consolidada do grupo:**

> _[Descreva aqui o que o grupo observou nos três participantes. Quantos localizaram o botão "i" espontaneamente? Quantos conseguiram abrir o pop-up sem ajuda? A linguagem dos algoritmos foi compreendida? Houve diferença de comportamento entre participantes? Registre padrões e exceções.]_

**Principal achado:**

> _[Em uma frase, descreva o resultado mais relevante deste teste.]_

**O resultado esperado foi atingido?**

> ☐ Sim, integralmente  ☐ Sim, parcialmente  ☐ Não

**Justificativa:**

> _[Explique brevemente por que o resultado esperado foi ou não foi atingido com base nas respostas coletadas.]_

---

### TC-02 — Conteúdo — Tabela de Rastreadores

**Análise consolidada do grupo:**

> _[Descreva aqui o que o grupo observou nos três participantes. Os usuários compreenderam os dados da tabela? Conseguiram explicar o conteúdo para um leigo? A funcionalidade de edição foi percebida espontaneamente ou precisou ser indicada? Registre padrões e exceções.]_

**Principal achado:**

> _[Em uma frase, descreva o resultado mais relevante deste teste.]_

**O resultado esperado foi atingido?**

> ☐ Sim, integralmente  ☐ Sim, parcialmente  ☐ Não

**Justificativa:**

> _[Explique brevemente por que o resultado esperado foi ou não foi atingido com base nas respostas coletadas.]_

---

### TC-03 — Tarefa — Criar uma Nova Ocorrência

**Análise consolidada do grupo:**

> _[Descreva aqui o que o grupo observou nos três participantes. Quantos localizaram o botão de adicionar ocorrência sem ajuda? Em qual etapa do funil houve maior dificuldade — no reconhecimento da necessidade, na navegação ou na execução? O fluxo foi concluído com sucesso? Registre padrões e exceções.]_

**Principal achado:**

> _[Em uma frase, descreva o resultado mais relevante deste teste.]_

**O resultado esperado foi atingido?**

> ☐ Sim, integralmente  ☐ Sim, parcialmente  ☐ Não

**Justificativa:**

> _[Explique brevemente por que o resultado esperado foi ou não foi atingido com base nas respostas coletadas.]_

---

## 5. Apontamento de Melhorias

> Esta seção deve ser preenchida pelo grupo **após a realização dos testes e consolidação dos feedbacks** recebidos dos participantes. Liste os problemas observados durante as sessões e proponha ajustes concretos para cada um, indicando a prioridade de correção.

---

### Melhorias — TC-01 (Visualização — Pop-up dos Algoritmos)

| # | Problema identificado | Melhoria sugerida | Prioridade |
|---|----------------------|-------------------|-----------|
| M-01 | _[Preencher após os testes]_ | _[Preencher após os testes]_ | |
| M-02 | _[Preencher após os testes]_ | _[Preencher após os testes]_ | |
| M-03 | _[Preencher após os testes]_ | _[Preencher após os testes]_ | |

---

### Melhorias — TC-02 (Conteúdo — Tabela de Rastreadores)

| # | Problema identificado | Melhoria sugerida | Prioridade |
|---|----------------------|-------------------|-----------|
| M-04 | _[Preencher após os testes]_ | _[Preencher após os testes]_ | |
| M-05 | _[Preencher após os testes]_ | _[Preencher após os testes]_ | |
| M-06 | _[Preencher após os testes]_ | _[Preencher após os testes]_ | |

---

### Melhorias — TC-03 (Tarefa — Criar Ocorrência)

| # | Problema identificado | Melhoria sugerida | Prioridade |
|---|----------------------|-------------------|-----------|
| M-07 | _[Preencher após os testes]_ | _[Preencher após os testes]_ | |
| M-08 | _[Preencher após os testes]_ | _[Preencher após os testes]_ | |
| M-09 | _[Preencher após os testes]_ | _[Preencher após os testes]_ | |

---

## Referências dos Roteiros

| Aluno | Repositório |
|-------|-------------|
| Raiane Araujo Brandão | https://github.com/raianeab/raianeab-atividade-ux-3-teste-usabilidade |
| Eduardo Jesus Tavares Sant'Anna | https://github.com/EduardoJesusTavaresSantAnna/Ponderada_UX_Sem10 |
| Antônio Augusto Tavares Ribeiro André | https://github.com/antonioatra/Relatorio_Funil |