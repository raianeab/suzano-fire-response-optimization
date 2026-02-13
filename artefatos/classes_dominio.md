## RegiaoOperacional
Representa uma região ou estado onde a Suzano possui operação florestal, agregando bases e recursos disponíveis.

## BaseOperacional
Representa uma base física responsável pelo despacho e gestão de recursos para combate a incêndios em uma região.

## OcorrenciaIncendio
Representa um foco de incêndio florestal detectado, com informações sobre localização, severidade e status operacional.

## Recurso
Classe abstrata que representa qualquer recurso utilizado no combate a incêndios.

## RecursoAereo
Especialização de Recurso que representa meios aéreos como aviões e helicópteros.

## VeiculoTerrestre
Especialização de Recurso que representa veículos de combate terrestre, como caminhões-pipa e veículos 4x4.

## Equipamento
Representa equipamentos operacionais utilizados pelas equipes de campo.

## Infraestrutura
Representa estruturas fixas de apoio à operação, como torres, pistas de pouso e pontos de captação.

## Equipe
Representa grupos de brigadistas alocados às bases, podendo ser fixos ou spot.
- **Hierarquia Territorial**: `BaseOperacional`, `NucleoOperacional`, `FazendaOperacional` e `UnidadeProdutiva`
- **Elementos Operacionais**: `Rastreadores`, `Equipe` e `OcorrenciaIncendio`
- **Recursos**: hierarquia de classes derivadas da classe abstrata `Recurso`
- **Elementos de Suporte**: `RotaAcesso`

## Localizacao
Representa a posição geográfica de bases e ocorrências.

## CondicaoClimatica
Representa condições ambientais que influenciam o comportamento do incêndio.
<br>
<p align="center">
   <b>Figura 4 -</b> Diagrama de classes
</p>
<p align="center">
   <img src="assets/diagrama_Classe.png" alt="Diagrama de Classes" border="0">
</p>
<p align="center">
   Fonte: Elaborado pelos próprios alunos (2026)
</p>
<br>


## 3. Justificativa da Modelagem do Domínio

Esta seção apresenta o **raciocínio conceitual** que fundamentou a abstração das classes e seus relacionamentos no diagrama UML.


### 3.1 Estrutura Hierárquica Territorial

O domínio do problema envolve a organização territorial das operações de combate a incêndios florestais. Para representar essa estrutura administrativa e geográfica, foi adotado um modelo hierárquico composto por:

* `BaseOperacional`

* `NucleoOperacional`

* `FazendaOperacional`

* `UnidadeProdutiva`

A decisão de modelar essas entidades como classes independentes, organizadas por associações hierárquicas (1 para muitos), reflete a realidade organizacional do parceiro do projeto.

#### Justificativa da Hierarquia

* Uma **BaseOperacional** gerencia múltiplos **Núcleos Operacionais**.

* Cada **Núcleo Operacional** é responsável por diversas **Fazendas Operacionais**.

* Cada **Fazenda Operacional** contém múltiplas **Unidades Produtivas**.

Essa modelagem permite:

* Escalabilidade territorial

* Segmentação administrativa

* Clareza na responsabilização operacional

* Possibilidade de expansão futura (ex.: novos níveis hierárquicos)


### 3.2 Elementos Operacionais

As operações de combate a incêndio envolvem agentes ativos e eventos dinâmicos. Para isso, foram modeladas as seguintes entidades:

* `Rastreadores`

* `Equipe`

* `OcorrenciaIncendio`

#### Rastreadores

A classe `Rastreadores` representa o centro coordenador das operações. Sua responsabilidade é:

* Gerenciar capacidade operacional

* Alocar equipes

* Distribuir recursos

Essa classe atua como ponto estratégico de controle, justificando sua associação com equipes, recursos e rotas.


#### Equipe

A classe `Equipe` representa o agrupamento de brigadistas. A separação dessa classe em relação a `Rastreadores` foi intencional para:

* Permitir mobilidade entre rastreadores

* Modelar disponibilidade operacional

* Representar alocação dinâmica em ocorrências

Essa separação reduz acoplamento e melhora a coesão do modelo.


#### OcorrenciaIncendio

`OcorrenciaIncendio` representa o evento central do domínio. Todas as demais entidades orbitam essa classe.

Ela concentra regras de negócio como:

* Registro da ocorrência

* Cálculo de tempo de resposta

* Seleção de melhor recurso

* Seleção de melhor rota

Essa centralização é intencional, pois a ocorrência é o elemento que dispara a mobilização do sistema.


### 3.3 Rotas de Acesso

A classe `RotaAcesso` foi modelada como entidade independente para representar a infraestrutura logística entre rastreadores e unidades produtivas.

A decisão de modelá-la separadamente permite:

* Avaliação dinâmica de acessibilidade

* Atualização de status das rotas

* Cálculo de tempo estimado

* Escolha otimizada de deslocamento

Essa modelagem evita acoplamento direto entre unidade produtiva e rastreador, permitindo múltiplas rotas alternativas.


### 3.4 Hierarquia de Recursos

Os recursos operacionais possuem características comuns e especializações distintas. Para representar isso adequadamente, foi criada a classe abstrata:

* `Recurso`

E suas especializações:

* `RecursoAereo`

* `VeiculoTerrestre`

* `Equipamento`

#### Justificativa da Classe Abstrata

A classe `Recurso` concentra atributos e comportamentos comuns, como:

* Status

* Disponibilidade

* Tipo

* Verificação de disponibilidade

A utilização de herança permite:

* Reuso de código

* Redução de redundância

* Polimorfismo na seleção de recursos

* Maior extensibilidade futura

Essa decisão segue princípios de orientação a objetos, especialmente:

* Princípio da Responsabilidade Única

* Princípio Aberto/Fechado

* Alta coesão e baixo acoplamento


### 3.5 Considerações sobre a Modelagem

A modelagem priorizou:

* Clareza estrutural

* Separação de responsabilidades

* Representação fiel do domínio

* Uso correto de herança e associações

* Não utilização de atributos para representar relacionamentos já modelados no diagrama

O diagrama foi desenvolvido com foco conceitual, mantendo getters e setters apenas na implementação, conforme boas práticas de UML.



## 4. Implementação

&emsp;A implementação das classes foi realizada seguindo as melhores práticas de desenvolvimento em Java. Cada classe possui seus atributos e métodos definidos de acordo com a modelagem apresentada no diagrama de classes.

### 4.1. Estrutura do Projeto

```
/projeto
|-- src
|   |-- main
|   |   |-- BaseOperacional.java
|   |   |-- NucleoOperacional.java
|   |   |-- FazendaOperacional.java
|   |   |-- UnidadeProdutiva.java
|   |   |-- Rastreadores.java
|   |   |-- Equipe.java
|   |   |-- OcorrenciaIncendio.java
|   |   |-- RotaAcesso.java
|   |   |-- Recurso.java
|   |   |-- RecursoAereo.java
|   |   |-- VeiculoTerrestre.java
|   |   |-- Equipamento.java
|-- test
|   |-- BaseOperacionalTest.java
|   |-- NucleoOperacionalTest.java
|   |-- FazendaOperacionalTest.java
|   |-- UnidadeProdutivaTest.java
|   |-- RastreadoresTest.java
|   |-- EquipeTest.java
|   |-- OcorrenciaIncendioTest.java
|   |-- RotaAcessoTest.java
|   |-- RecursoTest.java
|   |-- RecursoAereoTest.java
|   |-- VeiculoTerrestreTest.java
|   |-- EquipamentoTest.java
```


## 5. Testes Unitários

### 5.1 Estratégia de Testes

Os testes foram desenvolvidos com o objetivo de validar:

* Criação correta das entidades

* Integridade dos atributos

* Funcionamento dos métodos de negócio

* Comportamento esperado em regras básicas

Foi utilizada a ferramenta JUnit 4 para implementação dos testes unitários.


### 5.2 Estrutura dos Testes

Cada classe do domínio possui uma classe de teste correspondente, garantindo:

* Isolamento

* Organização

* Facilidade de manutenção

* Clareza na validação de responsabilidades

Estrutura:

`/test`
   `BaseOperacionalTest.java`
   `NucleoOperacionalTest.java`
   `FazendaOperacionalTest.java`
   `UnidadeProdutivaTest.java`
   `RastreadoresTest.java`
   `EquipeTest.java`
   `OcorrenciaIncendioTest.java`
   `RotaAcessoTest.java`
   `RecursoTest.java`
   `RecursoAereoTest.java`
   `VeiculoTerrestreTest.java`
   `EquipamentoTest.java`

---

### 5.3 Tipos de Testes Implementados

Foram aplicados:

#### ✔ Testes Estruturais

* Verificação de construtores

* Validação de getters e setters

* Checagem de estados internos

#### ✔ Testes de Comportamento

* Métodos como `verificarDisponibilidade()`

* Métodos de cálculo como `calcularTempoResposta()`

* Métodos de seleção como `verificarMelhorRecurso()`

#### ✔ Testes de Consistência

* Alteração de status

* Atualização de atributos

* Validação de retorno esperado

Neste momento do projeto, alguns métodos possuem implementações simplificadas ("fake implementations"), com o objetivo de permitir validação estrutural e integração inicial.

### 5.4 Exemplos de teste
&emsp; Exemplo dos testes criados para as classes do problema, nele consta a avaliação do retorno esperado pelos gets e a alteração correta pelos sets, além de métodos adicionais com um retorno para verificar a implementação da estrutura.

```java
@Test
    public void createOcorrenciaIncendio_ValidInputs_CorrectValues() {
        UnidadeProdutiva unidadeProdutiva = new UnidadeProdutiva("C1JH01", 350.0);
        LocalDateTime dataHoraDeteccao = LocalDateTime.of(2024, 2, 11, 14, 30);

        // Criando entidade
        OcorrenciaIncendio ocorrencia = new OcorrenciaIncendio(
                "Alta", "Florestal", "Ativo", dataHoraDeteccao,
                -21.7945, -48.1759, unidadeProdutiva
        );

        assertEquals("Alta", ocorrencia.getSeveridade());
        assertEquals("Florestal", ocorrencia.getTipoIncendio());
        assertEquals("Ativo", ocorrencia.getStatus());
        assertEquals(dataHoraDeteccao, ocorrencia.getDataHoraDeteccao());
        assertEquals(-21.7945, ocorrencia.getLatitude(), 0.0001);
        assertEquals(-48.1759, ocorrencia.getLongitude(), 0.0001);
        assertEquals(unidadeProdutiva, ocorrencia.getUnidadeProdutiva());
        assertNull(ocorrencia.getId());

        //Testando os sets
        ocorrencia.setSeveridade("Baixa");
        ocorrencia.setTipoIncendio("Copa");
        ocorrencia.setStatus("Inativo");
        ocorrencia.setDataHoraDeteccao(dataHoraDeteccao);
        ocorrencia.setLatitude(-32.6345);
        ocorrencia.setLongitude(-63.9805);

        assertEquals("Baixa", ocorrencia.getSeveridade());
        assertEquals("Copa", ocorrencia.getTipoIncendio());
        assertEquals("Inativo", ocorrencia.getStatus());
        assertEquals(dataHoraDeteccao, ocorrencia.getDataHoraDeteccao());
        assertEquals(-32.6345, ocorrencia.getLatitude(), 0.0001);
        assertEquals(-63.9805, ocorrencia.getLongitude(), 0.0001);

        //Testando metodos adicionais
        assertTrue(ocorrencia.registrarOcorrencia());
        assertEquals(30, ocorrencia.calcularTempoResposta());
        assertEquals("RecursoTerrestre", ocorrencia.verificarMelhorRecurso());
        assertEquals("RotaPrincipal", ocorrencia.verificarMelhorRota());
    }
```

### 5.5 Execução dos Testes

Os testes podem ser executados:

* Diretamente pela IDE (IntelliJ)

* Executando a pasta `/test`

* Utilizando o comando de execução do JUnit

Todos os testes implementados passaram com sucesso na execução atual.


### 5.6 Cobertura e Limitações

A cobertura atual contempla:

* Instanciação das classes

* Métodos principais de negócio

* Fluxos básicos de comportamento

Como se trata da primeira versão do domínio, a lógica implementada é inicial e será expandida nas próximas sprints, onde testes mais complexos e de integração poderão ser incluídos.



## 6. Conclusão

&emsp;Este documento apresentou a modelagem e implementação das classes do domínio do sistema de gestão territorial e operacional para combate a incêndios florestais. A implementação seguiu as especificações do diagrama de classes e incluiu testes unitários para validação das funcionalidades, com todas as funcionalidades passando no teste.
&emsp;A separação clara entre hierarquia territorial, elementos operacionais e recursos permite que cada módulo do sistema seja desenvolvido e mantido de forma independente, respeitando os princípios de alta coesão e baixo acoplamento da engenharia de software.


