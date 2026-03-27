# Documentação de Alterações - Front-end Sprint 4

&emsp;Este documento documenta todas as alterações, novidades e melhorias realizadas no front-end da plataforma de prevenção de incêndios florestais durante a Sprint 4. A partir da versão inicial funcional (descrita em `frontend.md`), foram implementadas otimizações, correções de bugs e novas funcionalidades que incrementam a experiência do operador na tomada de decisão.

**Período:** Sprint 4 - 16 de março de 2026 a 26 de março de 2026

**Versão Anterior:** Descrita em `frontend.md` (Sprint 3 - 2 de março a 12 de março de 2026). A versão anterior à anterior (protótipo inicial do front-end) está em `prototipo_frontend.md` e foi desenvolvida na sprint 2 (16 a 26 de fevereiro de 2026).


## 1. Alterações e Melhorias Realizadas

**1.1.** Adicionamos o botão de alocar recurso no dashboard (figura 2). Antes, a função de alocar recursos era realizada apenas na página de adicionar ocorrência. Ou seja, quando você  adicionava uma ocorrência, a alocação já aparecia como recomendação, como pode ser observado na figura 1.

<div align="center">
<sub>Figura 1 - Cadastro de ocorrência com alocação recomendada - versão da entrega da sprint 03</sub>
  <img src="/artefatos/assets/previsao-s3.png" width="100%">
  <br>
  <br>
  <sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>

<div align="center">
<sub>Figura 2 - Alocação recomendada pelo dashboard - versão da entrega da sprint 04</sub>
  <img src="/artefatos/assets/alocar-s4.jpeg" width="100%">
  <br>
  <br>
  <sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>

**1.2.** Na página inicial, substituímos o gráfico de barras (Figura 3) por um gráfico de linhas (Figura 2). O motivo dessa mudança foi porque identificamos que a apresentação da severidade das ocorrências por meio de barras (que antes era um gráfico que continha o tempo de duração versus as ocorrências) e mudamos o propósito do gráfico. Escolhemos substituí-lo por um gráfico mais alinhado à necessidade do usuário, que além de apontar a data de início da UP, aponta a severidade. No gráfico de linhas, o operador consegue visualizar a relação da ocorrência, com a severidade ao longo do tempo. O gráfico de linhas possui interações ao passar o mouse sobre o gráfico.

<div align="center">
<sub>Figura 3 - Gráfico de barras - versão da entrega da sprint 03</sub>
  <img src="/artefatos/assets/barras-s3.png" width="100%">
  <br>
  <br>
  <sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>

**1.3.** Adicionamos um novo estado para cada ocorrência, o estado em "Sem Alocação", além de "Em Combate", "Em Rescaldo" e "Encerrado" (que já estavam antes, na versão da sprint 03). Existia um visualização do percentual desses status na tela de histórico de ocorrência, mas passamos para a páginal inicial (o dashboard, como pode ser visto na Figura 4).

<div align="center">
<sub>Figura 4 - Status de ocorrências com alteração - versão da entrega da sprint 06</sub>
  <img src="/artefatos/assets/historico-ocorrencias-s3.png" width="100%">
  <br>
  <br>
  <sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>

**1.4.** Na página inicial, também implementamos uma visualização em migalha (breadcrumb, apresentado na Figura 5), com o objetivo de deixar claro para o usuário a evolução dos filtros selecionados no mapa.

<div align="center">
<sub>Figura 5 - Progressão de filtros com breadcrumb - versão da entrega da sprint 04</sub>
  <img src="/artefatos/assets/granularidade.png" width="100%">
  <br>
  <br>
  <sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>

**1.5.** Removemos o donut chart referente a recursos disponíveis e alocados (Figura 3), porque notamos que representar cada tipo de recurso em percentual não faz sentido quando pensamos em representar o todo. Dessa forma, retiramos e deixamos apenas uma tabela que mostra os recursos disponíveis (Figura 6). Assim, o operador sabe o que precisa alocar ou não. 

<div align="center">
<sub>Figura 6 - Dashboard com tabela - versão da entrega da sprint 04</sub>
  <img src="/artefatos/assets/dashboard-s4.jpeg" width="100%">
  <br>
  <br>
  <sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>

**1.6.** Adicionamos uma visualização que apresenta um resumo dos status das ocorrências (pode ser observado no canto superior esquerdo da Figura 5).

**1.7.** Realizamos alterações na tela de adicionar ocorrência, onde alteramos a estilização do botão de adicionar mais uma ocorrência.

<div align="center">
<sub>Figura 7 - Tela de cadastro de ocorrências - versão da entrega da sprint 04</sub>
  <img src="/artefatos/assets/cadastro-ocors3.jpeg" width="100%">
  <br>
  <br>
  <sub>Fonte: Elaborado pelos autores (2026)</sub>
</div>

## 2. Próximos Passos Identificados

&emsp;Ao longo do desenvolvimento, pensando em eficiência da entrega final, alocamos uma melhoria para a sprint 5:

- Tornar a alocação funcional através do dashboard (no momento, funciona apenas pelo cadastro de ocorrência). Para isso, teremos que alterar algumas rotas do back-end.
- Realizar deploy da aplicação completa no Vercel. 


## Anexo - Especificações Técnicas

### Compatibilidade de Navegadores 
- Chrome/Chromium 90+
- Firefox 88+
- Safari 14+
- Edge 90+
