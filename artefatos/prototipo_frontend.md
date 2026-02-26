# Protótipo Frontend

&emsp; Este documento detalha o desenvolvimento do frontend abordado no projeto.

## 1. Introdução e Contexto

&emsp; O protótipo de front-end foi feito com o objetivo de estruturar a interface que será desenvolvida para a implementação do algoritmo, trazendo uma representação visual para a solução de maneira que facilite a interpretação dos dados apresentados e a navegação na plataforma. O wireframe permite validar a arquitetura da informação e o fluxo de navegação antes da implementação de alta fidelidade e, posteriormente, técnica, garantindo maior clareza e alinhamento com as necessidades do usuário final.

## 2. Rascunho Inicial

&emsp; O rascunho inicial da estrutura (realizado no papel) foi o primeiro passo para esse desenvolvimento, onde decidimos quais telas seriam necessárias e como seria o fluxo para acessá-las, além da diferença na visualização entre operador e gestor. Na imagem abaixo segue esse rascunho inicial, no qual a base para desenvolvimento foram as user stories e as personas, que nos permitiram entender as necessidades da interface que estamos construindo.
<br>
<div align="center">
<sub>Figura - Rascunho Papel.jpg</sub>
<img src="assets/Rascunho Papel.jpg" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

&emsp; Como é possível ver na imagem acima, foram descritas algumas necessidades das personas, baseadas nas user stories, no canto superior da folha, como a página inicial e a tela de explicação sobre o sistema. Ao longo do processo, foram detectadas outras necessidades que adicionamos como novas user stories durante a sprint 02.
&emsp; A primeira tela desenhada consiste na página de login, para que apenas funcionários autorizados e que façam parte da Suzano possam acessar o sistema. O tipo de acesso, dependente do tipo de cargo do usuário e é definido no cadastro(operador e gestor). A partir do cadastro, a página de login sabe para qual acesso direcionar o usuário.

&emsp; A próxima tela é a Página inicial,  que tem como objetivo acompanhar status das bases, recursos e localização de focos de incêndio e a uma página chamada “Alinhamento” que explicaria para o gestor como o sistema funciona. Já no fluxo do operador, a ideia é que ele também tenha acesso ao dashboard, acesso a uma página “Sugestão Base” que seria a exibição do algoritmo de fato, e também outra chamada “Modelagem Matemática” onde seria explicado a modelagem matemática por trás do algoritmo de grafos.

## 3. Wireframe

ESPAÇO PARA O WIREFRAME


## 4. Protótipo de Alta Fidelidade

&emsp;Partindo desse rascunho foi iniciado o trabalho no Figma, onde buscamos dar vida ao que foi feito no papel e chegamos na primeira versão do front end.

&emsp;https://www.figma.com/design/TNApuDVwv9vqFGtcAdGnSl/Vers%C3%A3o-Inicial-apagrafos?node-id=0-1&t=29vE4owvWkeKcovk-1

&emsp;Nesse link está justamente essa primeira versão, que após revisões e absorção de feedbacks foi constatado a necessidade de mudança em alguns sentidos tanto visuais quanto logísticos. Por exemplo, para informar o local da ocorrência a interface pedia a latitude e longitude do tal, o que não só é lento mas também é extremamente propício a erros. Outro exemplo, foi a cor escolhida para o histórico, como foi colocado um tom de vermelho, se era passado um tom de urgência desnecessário para o usuário, podendo gerar confusão.

&emsp;Após a correção dos erros localizados na interface chegamos na versão final:

&emsp;https://www.figma.com/design/Xw6kUIfqkxXlJqC3bieaGa/Interface-Apagrafo?node-id=0-1&t=cl42XpXDAPLhvNpK-1

&emsp;Essa versão possuí correções para atingir uma versão coerente, que cumpra com as necessidades das personas e suas dores, como é possível ver no fluxo de usabilidade da solução.

## 5. Fluxos

### Fluxo US001 

&emsp;O operador quer a sugestão de qual o melhor rastreador para enviar os recursos para a base, o mais rápido possível.
<br>
<div align="center">
<sub>Figura - Fluxo1.jpg</sub>
<img src="assets/Fluxo1.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

&emsp;Ele consegue acessar a página de “Adicionar Ocorrências” e, nessa página, segue o seguinte fluxo para gerar a sugestão: primeiro, filtra por uma base; em seguida, filtra por uma das fazendas dessa base; depois, escolhe uma ocorrência, o tipo dessa ocorrência e o nível do incêndio. Após essa filtragem e a escolha do tipo de recursos necessários para a ocorrência, o operador clica em “Adicionar” e recebe uma resposta otimizada pelo algoritmo, indicando qual é o melhor rastreador para trazer esses recursos, cumprindo esse critério da User Story.

### Fluxo US003

&emsp;O operador quer visualizar em um mapa interativo todos os focos de incêndio ativos com indicadores visuais de prioridade.
<br>
<div align="center">
<sub>Figura - Fluxo2.jpg</sub>
<img src="assets/Fluxo2.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

&emsp;O mapa está disponível na página inicial, permitindo que o operador visualize de forma clara e intuitiva os focos de incêndio. A intensidade de cada ocorrência é representada por indicadores com diferentes cores e tamanhos, variando conforme a gravidade do evento.
Nessa mesma página, o operador também pode visualizar um gráfico de barras com as ocorrências ao longo do tempo. As barras apresentam tonalidades mais avermelhadas à medida que o tempo decorrido desde a ocorrência é maior, facilitando a identificação de eventos que demandam maior atenção.
Além disso, há uma tabela que exibe os recursos utilizados. Por padrão, são apresentados todos os recursos disponíveis; entretanto, ao selecionar uma ocorrência específica no mapa, a tabela é automaticamente filtrada para exibir apenas os recursos alocados àquela ocorrência.
Por fim, a interface disponibiliza um gráfico do tipo Donut, que apresenta a distribuição dos recursos disponíveis, categorizados por tipo, proporcionando uma visão consolidada da capacidade operacional.

### Fluxo US005

&emsp;O gestor quer acessar um painel visual que mostre em tempo real as ocorrências ativas e suas informações para supervisionar a operação remotamente e tomar decisões estratégicas baseadas em dados atualizados.
<br>
<div align="center">
<sub>Figura - Fluxo2.jpg</sub>
<img src="assets/Fluxo2.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

&emsp;O painel de visualização do gestor é o mesmo que o operador tem acesso, em que ele pode ver em tempo real as ocorrências no mapa, sua intensidade, e os outros dados que já foram mencionados, além disso ele também tem acesso a uma página de “Histórica de ocorrências” onde ele pode ver todas as ocorrências com suas informações como: UP que aconteceu o foco, tipo da ocorrência, data e os recursos que foram alocados.

### Fluxo US006

 &emsp;O gestor quer gerar um relatório que mostre métricas de desempenho operacional para demonstrar eficiência das operações a stakeholders e identificar oportunidades de melhoria.
<br>
<div align="center">
<sub>Figura - Fluxo3.jpg</sub>
<img src="assets/Fluxo3.png" width="100%">
<sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>
<br>

 &emsp;Na parte do histórico o gestor pode baixar o relatório das ocorrências em PDF para poder analisar melhor o desempenho operacional e a eficiência, cumprindo com a solução das suas dores.