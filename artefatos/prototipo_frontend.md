# Protótipo Frontend

&emsp; Este documento detalha o desenvolvimento do frontend abordado no projeto.

## 1. Introdução e Contexto

&emsp; O protótipo de front-end foi feito com o objetivo de estruturar a interface que será desenvolvida para a implementação do algoritmo, trazendo uma representação visual para a solução de maneira que facilite a interpretação dos dados apresentados e a navegação na plataforma. O wireframe permite validar a arquitetura da informação e o fluxo de navegação antes da implementação de alta fidelidade e, posteriormente, técnica, garantindo maior clareza e alinhamento com as necessidades do usuário final.

## 2. Rascunho Inicial

&emsp; O rascunho inicial da estrutura (realizado no papel) foi o primeiro passo para esse desenvolvimento, onde decidimos quais telas seriam necessárias e como seria o fluxo para acessá-las, além da diferença na visualização entre operador e gestor. Na imagem abaixo segue esse rascunho inicial, no qual a base para desenvolvimento foram as user stories e as personas, que nos permitiram entender as necessidades da interface que estamos construindo.
<br>
<div align="center">
<sub>Figura - Rascunho Papel.jpg</sub><br>
<img src="assets/Rascunho Papel.jpg" width="50%">
<br>
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

&emsp; Como é possível ver na imagem acima, foram descritas algumas necessidades das personas, baseadas nas user stories, no canto superior da folha, como a página inicial e a tela de explicação sobre o sistema. Ao longo do processo, foram detectadas outras necessidades que adicionamos como novas user stories durante a sprint 02.

&emsp; A primeira tela desenhada consiste na página de login, para que apenas funcionários autorizados e que façam parte da Suzano possam acessar o sistema. O tipo de acesso depende do cargo do usuário e é definido durante o cadastro. (operador e gestor). A partir do cadastro, o sistema identifica o tipo de usuário e redireciona para o ambiente correspondente.

&emsp; A próxima tela é a Página inicial,  que tem como objetivo acompanhar o status das bases, recursos e localização de focos de incêndio e a uma página chamada “Alinhamento” que explicaria para o gestor como o sistema funciona. Já no fluxo do operador, a ideia é que ele também tenha acesso ao dashboard, acesso a uma página “Sugestão Base” que seria a exibição do algoritmo de fato, e também outra chamada “Modelagem Matemática” onde seria explicado a modelagem matemática por trás do algoritmo de grafos.

## 3. Wireframe

&emsp;Após a definição do rascunho inicial em papel e da estrutura de navegação da solução, foi desenvolvido o wireframe digital com o objetivo de estruturar visualmente os elementos da interface antes da aplicação de identidade visual, cores e refinamentos estéticos. Essa etapa teve como foco principal a organização da informação, a hierarquia dos componentes e a validação do fluxo de interação entre as telas.

&emsp;O wireframe permitiu transformar as ideias inicialmente esboçadas em uma representação mais estruturada, possibilitando a visualização clara da disposição de elementos da interface. Além disso, essa etapa foi importante para validar a distinção entre os acessos de operador e gestor, garantindo que cada perfil tenha acesso  apenas às funcionalidades adequadas às suas responsabilidades.

&emsp;Durante o desenvolvimento do wireframe, o objetivo foi reduzir a complexidade das ações necessárias para executar tarefas essenciais, como adicionar ocorrências, visualizar focos de incêndio e acessar relatórios.

&emsp;Abaixo segue a representação do wireframe desenvolvido para a solução:

&emsp;[Wireframe](https://www.figma.com/design/Xw6kUIfqkxXlJqC3bieaGa/Interface-Apagrafo?node-id=0-1&t=cl42XpXDAPLhvNpK-1)

## 4. Protótipo de Alta Fidelidade

&emsp;Partindo desse wireframe foi iniciado o trabalho no Figma, onde buscamos dar vida ao que foi feito no papel e chegamos na primeira versão do front end.

&emsp;[Primeiro Protótipo de Alta Fidelidade](https://www.figma.com/design/TNApuDVwv9vqFGtcAdGnSl/Vers%C3%A3o-Inicial-apagrafos?node-id=0-1&t=29vE4owvWkeKcovk-1)

&emsp;Nesse link está justamente essa primeira versão, que após revisões e absorção de feedbacks foi constatado a necessidade de mudança em alguns sentidos tanto visuais quanto logísticos. Por exemplo, para informar o local da ocorrência a interface pedia a latitude e longitude do tal, o que não só é lento mas também é extremamente propício a erros. Outro exemplo, foi a cor escolhida para o histórico, como foi colocado um tom de vermelho, se era passado um tom de urgência desnecessário para o usuário, podendo gerar confusão.

&emsp;Após a correção dos erros localizados na interface chegamos na versão final:

&emsp;[Versão Final do Protótipo de Alta FIdelidade](https://www.figma.com/design/Xw6kUIfqkxXlJqC3bieaGa/Interface-Apagrafo?node-id=0-1&t=cl42XpXDAPLhvNpK-1)

&emsp;Essa versão possui correções para atingir uma versão coerente, que cumpra com as necessidades das personas e suas dores, como é possível ver no fluxo de usabilidade da solução.

&emsp; Durante o processo de refinamento do protótipo de alta fidelidade, foram consideradas as Heurísticas de Usabilidade de Nielsen como referência para aprimorar a experiência do usuário. A heurística de Prevenção de Erros foi aplicada ao substituir a inserção manual de latitude e longitude por mecanismos mais intuitivos, reduzindo a probabilidade de erros operacionais. A heurística de Consistência e Padrões foi implementada na padronização de cores, botões e estruturas de navegação ao longo das telas. Já a heurística de Visibilidade do Status do Sistema foi aplicada nos indicadores de intensidade das ocorrências e nos status exibidos nas listagens, permitindo que o usuário compreenda rapidamente a situação atual. Além disso, a organização das informações na "Página Inicial" e na "Histórico de Ocorrências" atende à heurística de Reconhecimento em vez de Memorização, uma vez que os dados são apresentados de forma visual e estruturada, facilitando o reconhecimento e a interpretação do usuário.


## 5. Fluxos

### Fluxo US001 

&emsp;O operador quer a sugestão de qual o melhor rastreador para enviar os recursos para a base, o mais rápido possível.
<br>
<div align="center">
<sub>Figura - Fluxo1.jpg</sub>
<img src="assets/Fluxo1.jpg" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

&emsp;Ele consegue acessar a página de “Adicionar Ocorrências” e, nessa página, segue o seguinte fluxo para gerar a sugestão: primeiro, filtra por uma base; em seguida, filtra por uma das fazendas dessa base; depois, escolhe uma ocorrência, o tipo dessa ocorrência e o nível do incêndio. Após essa filtragem e a escolha dos recursos necessários para a ocorrência, o operador clica em “Adicionar” e recebe uma resposta otimizada pelo algoritmo, indicando qual é o melhor rastreador para trazer esses recursos, cumprindo esse critério da User Story.

### Fluxo US003

&emsp;O operador quer visualizar em um mapa interativo todos os focos de incêndio ativos com indicadores visuais de prioridade.
<br>
<div align="center">
<sub>Figura - Fluxo2.jpg</sub>
<img src="assets/Fluxo2.jpg" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

&emsp;O mapa está disponível na página inicial, logo após o log in permitindo que o operador visualize de forma clara e intuitiva os focos de incêndio (o fluxo foi iniciado da página de log in para representar que logo após entrar na plataforma o operador já visualizará o mapa). A intensidade de cada ocorrência é representada por indicadores com diferentes cores e tamanhos, variando conforme a gravidade do evento.
Nessa mesma página, o operador também pode visualizar um gráfico de barras com as ocorrências ao longo do tempo. As barras apresentam tonalidades mais avermelhadas à medida que o tempo decorrido desde a ocorrência é maior, facilitando a identificação de eventos que demandam maior atenção.
Além disso, há uma tabela que exibe os recursos utilizados. Por padrão, são apresentados todos os recursos disponíveis; entretanto, ao selecionar uma ocorrência específica no mapa, a tabela é automaticamente filtrada para exibir apenas os recursos alocados àquela ocorrência.
Por fim, a interface disponibiliza um gráfico do tipo Donut, que apresenta a distribuição dos recursos disponíveis, categorizados por tipo, proporcionando uma visão consolidada da capacidade operacional, assim, se alinhando a à heurística de Visibilidade do Status do Sistema, permitindo identificação rápida do grau das ocorrências.

### Fluxo US005

&emsp;O gestor quer acessar o histórico de uma ocorrência para ver seus detalhes (localização, tempo decorrido, recursos alocados, ações registradas), para investigar situações específicas em profundidade.
<br>
<div align="center">
<sub>Figura - Fluxo3.jpg</sub>
<img src="assets/Fluxo3.jpg" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

&emsp; Na página de “Histórico de ocorrências”, o gestor pode analisar uma ocorrência específica e seus detalhes de forma aprofundada. A interface exibe informações completas como a localização do foco, o tempo decorrido desde sua abertura, os recursos que foram alocados, o status atual e o registro das ações realizadas ao longo do atendimento. Além disso, o histórico de ações apresenta quem executou cada atividade e em qual momento ela foi registrada, garantindo rastreabilidade e transparência no processo. Dessa forma, o sistema possibilita uma investigação estruturada e detalhada de cada caso, oferecendo ao gestor maior controle operacional para decisões estratégicas.

### Fluxo US007

 &emsp;O gestor quer gerar um relatório que mostre métricas de desempenho operacional para demonstrar eficiência das operações a stakeholders e identificar oportunidades de melhoria.
<br>
<div align="center">
<sub>Figura - Fluxo4.jpg</sub>
<img src="assets/Fluxo4.jpg" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

 &emsp;Na parte do histórico o gestor pode baixar o relatório das ocorrências em PDF para poder analisar melhor o desempenho operacional e a eficiência, cumprindo com a solução das suas dores.

 ### Fluxo US009

  &emsp;O operador quer adicionar, editar e deletar rastreadores, para manter configurações de localização e capacidade atualizadas.

  ### Fluxo de Adicionar Rastreadores
<br>
<div align="center">
<sub>Figura - Fluxo5.jpg</sub>
<img src="assets/Fluxo5.jpg" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

### Fluxo de Editar Rastreadores
<br>
<div align="center">
<sub>Figura - Fluxo6.jpg</sub>
<img src="assets/Fluxo6.jpg" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

 &emsp;Na página de “Editar rastreadores”, o operador do sistema pode visualizar todos os rastreadores cadastrados em formato de tabela, contendo informações como nome, localização, capacidades disponíveis (aeronaves, caminhões e brigadistas), base associada e datas de criação e atualização. A interface permite realizar ações de edição ou exclusão diretamente na listagem, garantindo maior agilidade na manutenção dos dados. Além disso, é possível adicionar novos rastreadores por meio de um formulário específico, no qual são definidas suas configurações operacionais e status de atividade, cumprindo assim com à heurística de Prevenção de Erros, garantindo maior confiabilidade das informações inseridas.

 &emsp;O desenvolvimento do protótipo frontend estruturou a interface de forma clara e organizada, alinhando-se às necessidades das personas, user stories e fluxos operacionais. Com base em feedbacks, reduzimos a complexidade das interações e tornamos a navegação intuitiva, utilizando princípios de usabilidade para uma interface orientada à tomada de decisão. Além disso, o protótipo é responsivo, adaptando-se a diferentes tamanhos de tela, o que fortalece a eficiência e aplicabilidade prática no ambiente da Suzano.

## 6. Ferramentas de Interface

 &emsp;Os wireframes da interface foram desenvolvidos na ferramenta Figma, permitindo estruturar visualmente as telas e validar os fluxos de navegação do sistema.

 &emsp;Os protótipos de alta fidelidade foram implementados utilizando HTML e CSS, com estilização baseada em princípios de design responsivo, possibilitando a adaptação da interface a diferentes tamanhos de tela. Nesta etapa, o frontend foi desenvolvido apenas para fins de visualização e validação da interface, não possuindo ainda integração com o backend do sistema.

## 7. Próximas Implementações

 &emsp;Algumas funcionalidades previstas para o sistema ainda não foram implementadas nesta etapa do projeto e estão planejadas para a próxima sprint de desenvolvimento. Entre elas, destaca-se a implementação do mapa de visualização das UPs (Unidades de Produção), que permitirá a representação geográfica das ocorrências e dos recursos operacionais diretamente na interface do sistema, com integração ao backend para obtenção e atualização dos dados em tempo real.

 &emsp;Além disso, a seção “Como Rodar”, que apresentará as instruções necessárias para executar a aplicação localmente, também será desenvolvida na próxima sprint. Essa seção terá como objetivo orientar os usuários sobre a configuração do ambiente e a execução da aplicação com a integração completa entre frontend e backend.