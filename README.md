# Inteli - Instituto de Tecnologia e Liderança 

<p align="center">
  <img src="inteli.png" width="45%" />
  <img src="SUZANO.jpeg" width="45%" />
</p>

<br>

# Apagrafo: Otimização no Combate a Incêndios

## Grupo 2 - Apagrafos

## 👨‍🎓 Integrantes: 

- <a href="https://www.linkedin.com/in/antonio-augusto-tavares-ribeiro-andré-613937345/">Antonio Augusto</a>

- <a href="https://www.linkedin.com/in/anneestherlf/">Anne Esther</a>

- <a href="https://www.linkedin.com/in/raianearaujobrandao/">Raiane Araujo</a>

- <a href="https://www.linkedin.com/in/jo%C3%A3o-vitor-furtado-de-freitas-4b1974244/">João Vitor</a>

- <a href="https://www.linkedin.com/in/eduardo-jesus-/">Eduardo Jesus</a>

- <a href="https://www.linkedin.com/in/luiz-gustavo-0b33b62b7/">Luiz Oliveira</a>

- <a href="https://www.linkedin.com/in/bruno-gabriel-giordano-guilherme-kadayan-ab86762a0/">Bruno Kadayan</a>

- <a href="https://github.com/ViniCadena1405">Vinícius Cadena</a>

## 👩‍🏫 Professores:
### Orientador(a) 
- <a href="https://www.linkedin.com/in/tmsasaki/">Tomaz Mikio</a>

### Instrutores
- <a href="https://www.linkedin.com/in/bruna-mayer/">Bruna Mayer Costa</a>

- <a href="https://www.linkedin.com/in/cristinagramani/">Cristina Gramani</a>

- <a href="https://www.linkedin.com/in/fillipe-resina-b2211a22/">Felipe Resina</a> 

- <a href="https://www.linkedin.com/in/laizaribeiro/">Laíza Ribeiro</a>

- <a href="https://www.linkedin.com/in/natalia-k-37a62052/">Natalia K.</a>

## 📜 Descrição
&emsp; O projeto visa solucionar o desafio da Suzano na gestão de respostas a incêndios florestais, um processo atualmente prejudicado pela alocação manual e subjetiva de recursos, o que gera atrasos operacionais, eleva os custos e aumenta a área queimada. Para otimizar esse cenário, o grupo desenvolveu um Sistema de Apoio à Decisão inteligente baseado em algoritmos de grafos, capaz de processar simultaneamente múltiplas variáveis, como tempo de deslocamento da malha viária e disponibilidade de frotas. Essa plataforma atua como um orquestrador logístico, fornecendo aos operadores recomendações matemáticas e em tempo real sobre quais bases, caminhões e aeronaves devem ser acionados para cada ocorrência. Com isso, a solução garante a redução do tempo médio de resposta, minimiza os impactos ambientais e aumenta significativamente a segurança das equipes de combate em campo.

### Instruções para Uso

É possível acessar a plataforma aqui: <https://apagrafos-suzano.vercel.app/#login>

Ou, para configurar o ambiente de desenvolvimento e executar o projeto localmente, siga os passos abaixo:

**Pré-requisitos:** Java JDK 17, Maven 3.8+, Python 3.x

```bash
# 1. Clone o repositório
git clone <url-do-repositorio>
cd g02

# 2. Configure as credenciais
cp apps/.env.example apps/.env
# Edite apps/.env com as credenciais do Supabase e OpenRouteService

# 3. Execute a aplicação
cd apps
./start.sh        # Linux/macOS
start.bat         # Windows (duplo clique ou via terminal)
```

> Instruções detalhadas de instalação, configuração e execução estão em [apps/README.md](apps/README.md).

- [dominio](apps/dominio/README.md) - Módulo de domínio com código, testes e documentação.
- [grafo_alg1](apps/grafo_alg1/README.md) - Módulo do algorítmo 1 com código, testes e documentação.
- [frontend](artefatos/frontend.md) - Módulo com o frontend da aplicação
- [backend](apps/README.md) - Módulo de backend da aplicação

#### Status e entregas por sprint
- Sprint 1: Entendimento do usuário, entendimento da experiência do usuário, classes de domínio do problema, modelagem matemática e representação do problema em grafos.
- Sprint 2: Concretização do problema, Aperfeiçoamento da modelagem, Esboço inicial do front-end, Estruturação do artigo.
- Sprint 3: Estruturação do Grafo, Estruturação do Algoritmo, Front-end da aplicação, Artigo versão 2).
- Sprint 4: Artigo (versão 3), Front-end com Algoritmo, Comparação ente Algoritmos, Estruturação do Algoritmo 2.
- Sprint 5: Artigo completo, Análise da corretude, Registros de testes de usabilidade, Refinamento da aplicação e do repositório, Apresentação Final.



## 📁 Estrutura de pastas

Dentre os arquivos e pastas presentes na raiz do projeto, definem-se:

- <b>README.md</b>: arquivo que serve como guia e explicação geral sobre o projeto (o mesmo que você está lendo agora).

- <b>.gitignore</b>: define os arquivos e pastas ignorados pelo controle de versão.

- <b>inteli.png</b> e <b>SUZANO.jpeg</b>: logos do Inteli e da empresa parceira Suzano.

- <b>artefatos/</b>: contém todos os documentos do projeto — artigo, modelagem matemática, documentação de algoritmos, protótipos de frontend, entendimento de negócio e UX.

- <b>apps/</b>: todo o código fonte do projeto, organizado em submódulos (dominio, grafo_alg1, grafo_alg2, routing, webapps).



## 🗃 Histórico de lançamentos

* 0.5.0 - 10/04/2026
    * Artigo completo (versão final)
    * Análise da corretude dos algoritmos
    * Registros dos testes de usabilidade
    * Refinamento da aplicação e do repositório
    * Apresentação Final

* 0.4.0 - 27/03/2026
    * Algoritmo 2 (Network Simplex) e análise de complexidade
    * Aplicação integrada (front-end com execução dos algoritmos)
    * Artigo (versão 3)
    * Repositório de código (Sprint 4)

* 0.3.0 - 13/03/2026
    * Estrutura do grafo e implementação do Algoritmo 1 (SSP)
    * Front-end da aplicação (dashboards gestor e operador, cadastro de ocorrências)
    * Artigo (versão 2)
    * Repositório de código (Sprint 3)

* 0.2.0 - 27/02/2026
    * Refinamento da modelagem matemática e da representação do problema em grafos
    * Protótipo do front-end
    * Artigo (versão 1)
    * Repositório de código (Sprint 2)

* 0.1.0 - 13/02/2026
    * Entendimento de Negócio e Entendimento da Experiência do Usuário
    * Classes de domínio do problema
    * Modelagem matemática e representação do problema em grafos

## 📋 Licença/License

<p xmlns:cc="http://creativecommons.org/ns#" xmlns:dct="http://purl.org/dc/terms/">
<a property="dct:title" rel="cc:attributionURL" href="https://git.inteli.edu.br/graduacao/2026-1a/t15/g02.git">Apagrafos</a> 
by 
<a rel="cc:attributionURL dct:creator" property="cc:attributionName" href="https://github.com/Inteli-College/2025-1B-T18-IN02-G02">
INTELI, 
<a href="https://www.linkedin.com/in/antonio-augusto-tavares-ribeiro-andré-613937345/">Antonio Augusto</a>, 
<a href="https://www.linkedin.com/in/anneestherlf/">Anne Esther</a>, 
<a href="https://www.linkedin.com/in/raianearaujobrandao/">Raiane Araujo</a>, 
<a href="https://www.linkedin.com/in/jo%C3%A3o-vitor-furtado-de-freitas-4b1974244/">João Vitor</a>, 
<a href="https://www.linkedin.com/in/eduardo-jesus-/">Eduardo Jesus</a>, 
<a href="https://www.linkedin.com/in/luiz-gustavo-0b33b62b7/">Luiz Oliveira</a>, 
<a href="https://www.linkedin.com/in/bruno-gabriel-giordano-guilherme-kadayan-ab86762a0/">Bruno Kadayan</a>, 
<a href="https://github.com/ViniCadena1405">Vinícius Cadena</a>
</a> 
is licensed under 
<a href="https://creativecommons.org/licenses/by/4.0/?ref=chooser-v1" target="_blank" rel="license noopener noreferrer" style="display:inline-block;">
Creative Commons Attribution 4.0 International
<img style="height:22px!important;margin-left:3px;vertical-align:text-bottom;" src="https://mirrors.creativecommons.org/presskit/icons/cc.svg?ref=chooser-v1" alt="CC">
<img style="height:22px!important;margin-left:3px;vertical-align:text-bottom;" src="https://mirrors.creativecommons.org/presskit/icons/by.svg?ref=chooser-v1" alt="BY">
</a>
</p>