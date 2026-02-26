# Entendimento da Experiência do Usuário 

&emsp;O projeto Apagrafo trata-se de um Sistema de Apoio à Decisão para otimizar a resposta operacional a incêndios florestais na Suzano S.A. 

&emsp;O projeto é uma plataforma digital (web responsivo) que utiliza algoritmos baseados na teoria dos grafos para fornecer recomendações automáticas e em tempo real sobre alocação de recursos operacionais.

&emsp;Atualmente, a Suzano enfrenta um processo 100% manual e empírico de alocação de recursos para combate a incêndios:

- Decisões baseadas apenas em experiência dos operadores (sem suporte computacional);
- Atrasos críticos em tempo de resposta (cada segundo importa no combate a fogo);
- Desperdício de recursos (acionamento inadequado de caminhões, helicópteros, brigadistas);
- Aumento da área queimada devido a decisões subótimas (propagação exponencial do fogo).

&emsp;Como solução, o sistema fornece:

1. **Motor de Recomendação Baseado em Teoria dos Grafos**: Processa simultaneamente múltiplas variáveis (distância, tempo de deslocamento, severidade do incêndio, disponibilidade de recursos, condições de acesso) para **apresentar recomendação estruturada** sobre qual rastreador (base) seria mais viável. A decisão final é sempre do operador ou gestor — o sistema apoia, não automatiza.

2. **Dashboard Operacional Integrado**: Interface unificada para operadores da central de monitoramento, mostrando visualização integrada de focos de incêndio, status de bases, e recomendações estruturadas. Também fornece métricas em tempo real e histórico de ações para rastreamento.

3. **Painel Executivo com Rastreabilidade**: Métricas consolidadas de desempenho para gestores, permitindo supervisão remota e avaliação de ROI através de comparações antes/depois. Cada decisão tomada é registrada automaticamente para auditoria e aprendizado.

4. **Transparência Matemática**: Explicabilidade das recomendações baseada na modelagem de grafos, permitindo que operadores e gestores entendam o raciocínio por trás de cada sugestão — essencial para confiança e adoção do sistema.

&emsp;Os benefícios esperados são:

- Redução do tempo de resposta (de minutos para segundos);
- Otimização de recursos (menor desperdício, melhor aproveitamento);
- Aumento da segurança de brigadistas (decisões mais assertivas);
- Padronização operacional entre diferentes unidades;
- Rastreabilidade e governança (auditoria de decisões).

## 1. Personas

&emsp;As Personas a seguir foram identificadas através do entendimento do contexto operacional da Suzano e validadas com o parceiro de negócios. Cada persona representa um usuário típico com necessidades, dores e contexto específico em relação à solução proposta.

### 1.1 Persona: Luís Azevedo 

<div align="center">
<sub>Figura 1 - Persona: Luís Azevedo</sub>
<img src="assets/LuisAzevedo.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>

#### 1.1.1 Contexto, Responsabilidade e Indicadores de Desempenho

&emsp;Luís Azevedo é Gestor Operacional Senior vinculado ao Centro de Operações Integradas (COI) da Suzano, responsável pela supervisão estratégica e conformidade de operações de combate a incêndios em uma ou mais fazendas operacionais. Ele atua como elo crítico entre a operação de ponta (operadores como Carlos Alves) e a gestão executiva da empresa.

&emsp;Luís trabalha em um ambiente corporativo de pressão constante, onde:
- Monitora ocorrências de incêndios florestais em tempo quase-real de escritório (principalmente) ou central de monitoramento;
- Supervisiona múltiplos operadores e coordenadores de combate distribuídos em diferentes regionais;
- É responsável por validar as recomendações de alocação de recursos feitas pelos operadores;
- Participa de reuniões estratégicas onde deve justificar decisões operacionais com dados e demonstrar ROI;
- Enfrenta pressão constante por conformidade ESG e relatórios de sustentabilidade para clientes globais.

&emsp;Luís tem responsabilidades em três dimensões:

1. Operacional: Garantir respostas rápidas e eficientes a incêndios, minimizar perdas florestais, proteger brigadistas em campo;
2. Financeira: Otimizar custos de operação (combustível de aeronaves, deslocamento de caminhões, folha de brigadistas), evitar desperdícios de recursos;
3. Estratégica: Manter indicadores ESG dentro de metas, demonstrar conformidade regulatória, justificar investimentos tecnológicos à alta liderança.

&emsp;As métricas (KPIs) que Luís é avaliado incluem:

| KPI | Descrição | Meta Esperada |
|-----|-----------|---------------|
| **Tempo Médio de Resposta** | Tempo entre detecção e acionamento da primeira base | < 5 minutos |
| **Taxa de Cobertura de Incêndios** | % de focos controlados vs. não controlados | > 95% |
| **Taxa de Utilização de Recursos** | % de tempo que bases, caminhões e aeronaves estão alocados | Otimização sem desperdício |
| **Tempo para Relatório** | Tempo decorrido até apresentação de análise pós-incêndio | < 24 horas |

&emsp;Luís possui uma relação de supervisão estratégica, não operacional direta:
- Durante ocorrências: Acompanha em tempo real sem interferir nas decisões táticas do operador (confia na experiência do Carlos);
- Pós-ocorrência: Revisa as decisões tomadas, questiona se houve desperdício de recursos ou atrasos desnecessários;
- Na melhoria contínua: Fornece feedback periódico aos operadores sobre padrões, inconsistências ou oportunidades de otimização;
- Na escalação: Em ocorrências críticas ou múltiplos focos simultâneos, pode participar de decisões sobre priorização e mobilização extraordinária de recursos. 

&emsp;Luís assume papel de validador e rastreador de decisões operacionais:
- Não toma decisões em tempo real durante incêndios (essa é responsabilidade do operador Carlos);
- Valida a qualidade das decisões feitas pelo operador através de dados históricos;
- Justifica decisões à alta liderança através de evidências (por isso a pressão por relatórios);
- Identifica padrões de boas e más práticas entre diferentes operadores e regionais;
- Recomenda melhorias ao sistema e guias operacionais baseado em análise de impacto, por isso, apesar de sempre delegar desenvolvimento aos profissionais de tecnologia, precisa ter um entendimento básico da funcionalidade técnica dos grafos do sistema.

#### 1.1.2 Dores e Necessidades

&emsp;Dores Identificadas (Tensionamentos Reais):

- **Insegurança na Validação de Decisões Operacionais**: Sem dados consolidados, Luís enfrenta dificuldade em validar se as decisões dos operadores foram realmente ótimas ou apenas aceitáveis. Decisões subótimas em cascata resultam em perdas florestais maiores, mas a responsabilidade recai sobre ele.

- **Risco de Uso Ineficiente de Recursos Caros**: Lucros de operações florestais são diretamente impactados por custos de operação. Desperdício de combustível em aeronaves (recurso mais caro) ou mobilização inadequada de caminhões representa perdas de milhões. Sem visibilidade consolidada, não consegue identificar padrões de ineficiência.

- **Pressão ESG e Conformidade sem Rastreabilidade**: Clientes globais exigem comprovação de sustentabilidade. Sem auditoria consolidada de decisões, Luís não consegue demonstrar que cada decisão foi tomada com responsabilidade ambiental e segurança operacional.

&emsp;Necessidades Primárias (Resultados Desejados):

- **Visibilidade consolidada de operações em tempo real**: Acompanhar status de focos, tempo de resposta de cada base, e utilização de recursos.
- **Base técnica e dados para justificar decisões**: Poder demonstrar com evidências por que cada decisão foi tomada e qual foi seu resultado.
- **Rastreabilidade completa de decisões**: Registrar automaticamente quem decidiu o quê, quando, por quê e qual foi o resultado — essencial para auditoria e aprendizado.

#### 1.1.3 Como a Solução Atende este Cenário

&emsp;A solução proposta aborda as dores de Luís através de:

1. **Painel Executivo em Tempo Real**: painel acessível que centraliza informações críticas: status de ocorrências ativas, tempos de ocorrência em cada UP, utilização de recursos em tempo real.

2. **Relatórios Estruturados para Conformidade ESG**: Geração de relatórios com histórico de ocorrência e dados do painel, permitindo que Luís justifique investimentos em tecnologia e demonstre a stakeholders corporativos.

3. **Alinhamento com Processos Reais e Rastreamento de Decisões**: A solução modelou o contexto real de operação (bases, rotas, capacidades de recursos) mantendo auditoria de cada decisão tomada, permitindo que Luís valide a qualidade das decisões de seus operadores com base em dados, não apenas em percepção.

5. **Redução de Variabilidade Entre Operadores**: Ao fornecer recomendações estruturadas, reduz inconsistências entre diferentes operadores (cada um tem um estilo diferente), tornando as operações mais padronizadas e previsíveis — facilitando supervisão e relatórios consolidados.

### 1.2 Persona: Carlos Alves

<div align="center">
<sub>Figura 2 - Persona: Carlos Alves</sub>
<img src="assets/Carlos Alvez.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>

#### 1.2.1 Contexto, Responsabilidade e Indicadores de Desempenho

&emsp;Carlos Alves é Operador de Centrais de Monitoramento e Decisão na Suzano, atuando no Centro de Operações Integradas (COI). Ele é o responsável direto por receber, validar e processar alertas de incêndios florestais de múltiplas fontes (satélites, denúncias telefônicas, câmeras de monitoramento) e tomar decisões críticas sobre alocação de recursos operacionais em tempo real.

&emsp;Carlos trabalha em um ambiente de alta pressão e dinamismo constante, caracterizado por:
- Jornadas de trabalho intensas, especialmente durante períodos críticos de seca (julho a setembro);
- Necessidade de tomar decisões em questão de minutos ou até segundos;
- Estar conectado a sistemas de detecção em tempo quase-real (satélites, sensores, câmeras via Starlink);
- Coordenar comunicação com múltiplos rastreadores (bases operacionais) distribuídos geograficamente;
- Ser responsável direto pela segurança de brigadistas em campo (decisões erradas podem resultar em morte ou ferimentos).

&emsp;Carlos é responsável por decisões operacionais de impacto crítico:

1. Alocação de Recursos: Decidir quais bases, caminhões, brigadistas e aeronaves devem ser acionados;
2. Definição de Estratégia: Escolher entre resposta terrestre (caminhões + brigadistas), aérea (helicópteros/aviões), ou combinada;
3. Autosuficiência Decisória: Geralmente não pode esperar aprovação de gestores — precisa decidir em segundos;
4. Segurança de Equipes: Suas decisões determinam se brigadistas vão para um local de alto risco ou não.

&emsp;As métricas de desempenho de Carlos incluem:

| KPI | Descrição | Impacto Direto |
|-----|-----------|----------------|
| **Tempo de Decisão** | Tempo entre recebimento do alerta e acionamento da primeira base | Menor tempo = menos área queimada |
| **Assertividade de Alocação** | % de recomendações que resultaram em foco controlado vs. inefetividade | Indica qualidade de julgamento |
| **Eficiência de Recursos** | Não enviar aeronaves quando caminhões bastam (economia de combustível) | Redução de custos operacionais |
| **Consistência de Decisões** | Padrão de decisões entre Carlos e outros operadores para cenários similares | Padronização desejada |
| **Tempo de Resposta Total** | Da detecção ao controle efetivo do incêndio | Redução contínua |

&emsp;Carlos tem uma relação de confiança operacional com respeito estratégico:
- Durante ocorrências: Luís acompanha mas não interfere nas decisões táticas de Carlos (respeitam sua experiência);
- Feedback pós-ocorrência: Luís questiona e analisa as decisões de Carlos para melhorias contínuas.

&emsp;Carlos é o protagonista principal na tomada de decisão operacional:
- Recebe dados de múltiplas fontes (satélite, câmeras, denúncias) e precisa processar simultaneamente;
- Usa experiência acumulada (\"esse padrão de fogo é típico de copa, precisa de aeronave\") para tomar decisões;
- Sozinho decide quais bases acionar sem esperar aprovação;
- Sua decisão é auditada posteriormente por Luís e gestores para fins de aprendizado;
- Anseia por suporte computacional que reduza a sobrecarga cognitiva mantendo suas decisões rápidas(relacionadas à definição do rastreador de onde virão os recursos). 

#### 1.2.2 Dores e Necessidades

&emsp;Dores Identificadas (Tensionamentos Reais):

- **Sobrecarga Cognitiva em Ambiente de Pressão Extrema**: Em segundos, deve processar simultaneamente: localização de múltiplos focos, estado de cada base (caminhões disponíveis? helicópteros livres?), condições de acesso (estrada bloqueada?), severidade do fogo (copa, terrestre, subterrâneo?), e capacidade de cada recurso. Sem suporte computacional, isso é praticamente impossível quando há 3+ focos simultâneos, o que impede que ele decida o rastreador rapidamente. 

- **Tempo de Resposta Crítico Comprometido por Lentidão Mental**: Cada segundo conta. Mas se Carlos demora 2-3 minutos processando informações manualmente, já perdeu tempo crítico enquanto fogo se propaga exponencialmente. Precisa de recomendação em questão de segundos para ser útil.

&emsp;Necessidades Primárias (Resultados Desejados):

- **Segurança na tomada de decisão**: Base técnica clara para justificar por que recomenda uma alocação específica ("o algoritmo identifica que esse rastreador é o mais próximo e tem capacidade compatível").
- **Recomendação rápida e confiável**: Receber sugestão fundamentada em menos de 5 segundos, sem perder tempo cognitivo processando dados manualmente.
- **Visibilidade consolidada de estado operacional**: Saber instantaneamente: quais bases estão sobrecarregadas, quais recursos estão disponíveis — tudo em uma tela integrada.

#### 1.2.3 Como a Solução Atende este Cenário

&emsp;A solução proposta aborda as dores de Carlos através de:

1. **Recomendação Estruturada em Tempo Real (Não Automação Completa)**: O sistema processa dados de localização, disponibilidade de recursos, rotas de acesso, e severidade para apresentar recomendação fundamentada (qual rastreador). 

2. **Visibilidade Integrada em Mapa Interativo**: Uma tela única mostra: focos ativos (coloridos por prioridade), bases disponíveis (status de recursos), rotas viáveis, e histórico de cada foco. Carlos entende situação geral em seu relance, reduzindo carga cognitiva de processar dados desagregados.

3. **Interface Otimizada para Pressão**: Fluxo rápido (recomendação → review → confirmação em <30s), botões grandes, sem navegação profunda. Ações críticas sempre visíveis. Reduz fricção operacional em momentos de pressão extrema.


## 2. User Stories

&emsp;As User Stories a seguir mapeiam ações específicas que os usuários (Personas) precisam realizar para atingir seus objetivos. Todas as histórias foram desenvolvidas seguindo os princípios do INVEST (Independent, Negotiable, Valuable, Estimable, Small, Testable), garantindo sua qualidade e rastreabilidade.

### 2.1 User Stories - Equipe Operadora: Central (Carlos Alves)

#### US001: Receber Recomendação de Alocação de Recursos

**Como** Operador da Central, **eu quero** que o sistema apresente uma recomendação estruturada sobre qual base e quais recursos (terra/ar) seriam mais viáveis quando um novo foco de incêndio é detectado, **para** tomar decisões rápidas e tecnicamente justificadas com base em dados, em vez de apenas intuição.

**Critérios de Aceitação:**
1. O sistema deve processar a localização do foco e disponibilidade de recursos em menos de 5 segundos
2. A recomendação deve incluir: base(s) sugerida(s), recursos terrestres recomendados, recursos aéreos recomendados, rota(s) viável(is) — todos com justificativa técnica
3. O operador deve poder visualizar a recomendação em uma única tela sem necessidade de navegação complexa
4. Deve ser possível aceitar, rejeitar ou modificar a recomendação com um clique — mantendo o operador como decisor final

**Princípios INVEST Aplicados:**
- **I**: Independente de outras histórias de visualização
- **N**: Pode ser negociada a complexidade do algoritmo
- **V**: Valor direto na redução de tempo de decisão
- **E**: Estimável através de testes de performance
- **S**: Entregável em uma sprint com foco em alocação inicial
- **T**: Testável comparando tempo de resposta e qualidade da sugestão


#### US002: Visualizar Modelagem Matemática do Sistema

**Como** Operador da Central, **eu quero** acessar uma documentação clara da modelagem matemática e lógica de grafos utilizada pelo sistema, **para** entender como as recomendações de alocação são calculadas e poder validar a confiabilidade das sugestões em diferentes cenários de operação.

**Critérios de Aceitação:**
1. Deve existir uma seção "Sobre a Modelagem" acessível diretamente da interface principal
2. A documentação deve incluir: explicação dos tipos de grafo utilizados, variáveis consideradas, função objetivo e restrições
3. Deve conter no mínimo um exemplo visual (diagrama) mostrando como um foco é mapeado no grafo
4. Linguagem técnica deve ser acessível a profissionais com formação técnica (não requer doutorado)
5. Deve ser atualizável sem necessidade de redesenho da interface

**Princípios INVEST Aplicados:**
- **I**: Independente, focada apenas em disponibilizar informação
- **N**: Detalhamento pode ser negociado
- **V**: Permite que operadores confiem e adotem o sistema
- **E**: Estimável em termos de documentação e design
- **S**: Pode ser desenvolvida em paralelo com a lógica core
- **T**: Testável através de validação com usuários reais (Carlos e Luís)


#### US003: Visualizar e Priorizar Múltiplos Focos de Incêndio

**Como** Operador da Central, **eu quero** visualizar em um mapa interativo todos os focos de incêndio ativos com indicadores visuais de prioridade (cor, tamanho, numeração), **para** compreender instantaneamente a situação geral e distribuir recursos de forma balanceada sem sobrecarregar nenhuma base.

**Critérios de Aceitação:**
1. Mapa deve mostrar todas as bases, focos e recursos disponíveis simultaneamente
2. Focos devem ser coloridos e dimensionados de acordo com prioridade (ex: vermelho grande = alta prioridade)
3. Interface deve indicar quantos recursos cada base tem alocados e sua capacidade máxima
4. Seleção de um foco deve mostrar: localização exata, áreas impactadas estimadas, bases mais próximas, "trail" histórico
5. Performance: mapa deve renderizar com 50+ focos simultaneamente sem lag

**Princípios INVEST Aplicados:**
- **I**: Independente de outras histórias de interação
- **V**: Valor crítico na redução de tempo de visualização situacional
- **E**: Estimável através de especificação de performance
- **S**: Pode começar com suporte a 10 focos, evoluindo incrementalmente
- **T**: Testável com dados reais de ocorrências históricas


#### US004: Validar Recomendações Antes de Dispatch

**Como** Operador da Central, **eu quero** poder revisar e ajustar a sugestão automática do sistema antes de confirmar e enviar instrução de dispatch aos recursos alocados, **para** garantir que decisões críticas passem por validação humana e possibilitar ajustes conforme conhecimento local.

**Critérios de Aceitação:**
1. Interface deve permitir "aceitar sugestão como está", "rejeitar sugestão" ou "modificar sugestão"
2. Ao modificar, operador deve poder: trocar base, remover/adicionar recursos, ajustar rota
3. Sistema deve alertar se modificação viola restrições (ex: capacidade máxima da base)
4. Cada ação deve ser registrada em log para auditoria
5. Tempo total de processo (review + ajuste + confirmação) deve ser < 30 segundos

**Princípios INVEST Aplicados:**
- **I**: Depende de US001 mas adiciona funcionalidade específica
- **V**: Mantém segurança operacional ao preservar human-in-the-loop
- **E**: Estimável em termos de interface e validações
- **S**: Entregável com a lógica de alocação
- **T**: Testável com cenários de rejeição e modificação

### 2.2 User Stories - Equipe Executiva: Gestores (Luís Azevedo)

#### US005: Acessar Painel Executivo de Status Operacional

**Como** Gestor Executivo, **eu quero** acessar um painel visual (via desktop ou mobile) que mostre em tempo real: ocorrências ativas, tempo de resposta de cada base, utilização de recursos, status de equipes em campo, **para** supervisionar a operação remotamente e tomar decisões estratégicas baseadas em dados atualizados.

**Critérios de Aceitação:**
1. Painel deve ser acessível simultaneamente via web (desktop) e mobile (iOS/Android)
2. Deve atualizar informações automaticamente a cada 30 segundos sem necessidade de refresh manual
3. Deve mostrar: número de ocorrências ativas, tempo médio de resposta das últimas 24h, taxa de utilização de bases (%)
4. Cada base deve ter microcartão mostrando: recursos disponíveis, recursos alocados, status (ativo/standby)
5. Deve ser possível clicar em qualquer base/ocorrência para detalhes
6. Design responsivo: usável em telas de 5" até 27"

**Princípios INVEST Aplicados:**
- **I**: Independente, focado em visualização de dados existentes
- **V**: Alto valor para gestão executiva e supervisão
- **E**: Estimável através de especificação de componentes e dados
- **S**: MVP pode incluir apenas situação geral, detalhes vêm depois
- **T**: Testável com dados mock e validação visual

#### US006: Visualizar Relatório de Desempenho Operacional

**Como** Gestor Executivo, **eu quero** gerar um relatório que mostre métricas de desempenho operacional (tempo de resposta, utilização de recursos, custo operacional, conformidade com protocolos), **para** demonstrar eficiência das operações a stakeholders e identificar oportunidades de melhoria.

**Critérios de Aceitação:**
1. Relatório deve cobrir período: últimas 24h, 7 dias, 30 dias ou intervalo customizado
2. Deve incluir gráficos de: tempo de resposta por base, distribuição de recursos (terra/ar), taxa de sucesso (focos controlados)
3. Comparação com períodos anteriores (se dados disponíveis)
4. Exportação em PDF e CSV
5. Posibilidade de compartilhamento automático por email (agendado)

**Princípios INVEST Aplicados:**
- **V**: Valor em demonstração de ROI e conformidade
- **E**: Estimável através de definição de métricas
- **S**: Começar com relatório consolidado, later dar customização
- **T**: Testável contra cenários históricos conhecidos

#### US007: Compreender Alinhamento da Solução com Processos Reais

**Como** Gestor Executivo, **eu quero** acessar documentação clara que explique como a solução reflete fielmente os processos, dores e contexto real de operação (central, campo, protocolos, atos legais), **para** validar a relevância da ferramenta, garantir adesão das equipes operacionais e minimizar riscos de erro de interpretação durante operação real.

**Critérios de Aceitação:**
1. Deve existir documento "Alinhamento com Operação Real" com seções: processos operacionais, mapeamento no sistema, validações realizadas
2. Deve incluir: regras de negócio implementadas, fluxos de decisão espelhando realidade, restrições operacionais consideradas
3. Deve documentar validações com parceiro (Suzano): quem validou, quando, feedback obtido
4. Deve ser atualizado continuamente conforme novos processos/restrições são identificados
5. Formato: combinação de texto, fluxogramas e screenshots anotados da interface

**Princípios INVEST Aplicados:**
- **V**: Validação externa, redução de riscos de adoção
- **E**: Estimável em documentação
- **S**: Documentação incremental conforme sistema evolui
- **T**: Testável através de validação com usuários (Luís, Carlos)

#### US008: Avaliar Impacto Operacional da Solução

**Como** Gestor Executivo, **eu quero** que o sistema capture e analise métricas sobre como a solução impactou operações (comparação antes/depois: tempo de resposta, custos, utilização de recursos, quantidade de focos controlados), **para** quantificar ROI e justificar investimentos em tecnologia operacional.

**Critérios de Aceitação:**
1. Sistema deve registrar automaticamente: tempo de detecção, tempo de primeira resposta, tempo de controle, recursos utilizados, resultado (controlado/não controlado)
2. Dashboard de impacto mostra: comparação período "pré-sistema" vs "pós-sistema" para mesmas localidades
3. Estatísticas não devem usar dados de período de ramp-up (primeiros 30 dias)
4. Deve ser possível filtrar por: base, tipo de ocorrência, estação do ano, outros critérios relevantes
5. Regressão automática: se impacto for < 0, sistema alerta para revisão

**Princípios INVEST Aplicados:**
- **V**: Demonstração de valor é crítica para sustentação do projeto
- **E**: Estimável através de definição clara de métricas
- **S**: Começa com coleta, análise vem incrementalmente
- **T**: Testável contra variação de dados

### 2.3 User Stories Adicionais - Requisitos Transversais

#### US009: Gerenciar Cadastro de Bases, Veículos e Rotas

**Como** Administrador do Sistema, **eu quero** poder adicionar, editar e deletar informações de bases operacionais, veículos (terrestres e aéreos), e rotas de acesso mapeadas, **para** manter a base de dados atualizada e garantir que o algoritmo de alocação trabalhe com informações corretas.

**Critérios de Aceitação:**
1. Interface CRUD para cada entidade (Base, Veículo, Rota)
2. Validações: capacidades não-negativas, rotas com distância/tempo calculados automaticamente via mapa
3. Histórico de alterações (auditoria)
4. Importação em lote via CSV
5. Sincronização com sistemas legados (se necessário)

#### US010: Receber Alertas de Anomalias Operacionais

**Como** Operador ou Gestor, **eu quero** ser notificado automaticamente quando anomalias são detectadas (ex: base sobrecarregada, recurso fora de operação, tempo de resposta anormal), **para** reagir rapidamente e prevenir degradação operacional.

**Critérios de Aceitação:**
1. Notificações push, SMS ou in-app conforme configuração do usuário
2. Alertas devem incluir: tipo, severidade, base/recurso afetado, ação sugerida
3. Teste mensal obrigatório
4. Log de todos os alertas para auditoria
5. Possibilidade de customizar limiares de alerta por base

