# Modelagem e Implementação das Classes do Domínio

## 1. Introdução

Este documento apresenta a modelagem e a implementação das classes do domínio relacionadas ao **sistema de gestão territorial e operacional para combate a incêndios florestais**, desenvolvida com base nos requisitos levantados junto ao parceiro do projeto.

A modelagem foi realizada utilizando **UML (Unified Modeling Language)**, por meio de um diagrama de classes que representa as principais entidades do domínio, seus atributos e relacionamentos. A implementação das classes é realizada em Java, seguindo boas práticas de orientação a objetos, acompanhada de testes unitários.


## 2. Diagrama de Classes

### 2.1. Visão Geral

O diagrama de classes representa as entidades principais do domínio, seus atributos e os relacionamentos entre elas, permitindo a compreensão da estrutura do sistema proposto. A modelagem está organizada em quatro grandes grupos conceituais:

- **Hierarquia Territorial**: `RegiaoOperacional`, `main.NucleoOperacional`, `main.FazendaOperacional` e `main.UnidadeProdutiva`
- **Elementos Operacionais**: `main.BaseOperacional`, `main.Equipe` e `main.OcorrenciaIncendio`
- **Recursos**: hierarquia de classes derivadas da classe abstrata `main.Recurso`
- **Elementos de Suporte**: `Localizacao`, `main.RotaAcesso` e `Infraestrutura`

### 2.2. Diagrama

<br>
<p align="center">
   <b>Figura 4 -</b> Diagrama de classes
</p>
<p align="center">
   <img src="images/diagrama_Classe.png" alt="Diagrama de Classes" border="0">
</p>
<p align="center">
   Fonte: Elaborado pelos próprios alunos (2026)
</p>
<br>


## 3. Descrição das Classes

A seguir são apresentadas as principais classes identificadas no domínio do sistema, organizadas por categoria funcional.


### 3.1. Hierarquia Territorial

Esta categoria representa a estrutura hierárquica de divisão territorial do sistema, desde a região operacional mais ampla até as unidades produtivas específicas.

#### Classe: `RegiaoOperacional`

Representa uma região geográfica de atuação operacional, sendo o nível mais alto da hierarquia territorial.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da região |
| `nome` | `String` | Nome da região operacional |
| `descricao` | `String` | Descrição detalhada da região |
| `statusOperacional` | `String` | Status atual (ativa, inativa, em manutenção) |

**Métodos:**
- getters e setters para todos os atributos


#### Classe: `main.NucleoOperacional`

Representa um núcleo operacional pertencente a uma região, funcionando como subdivisão administrativa da hierarquia territorial.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único do núcleo |
| `codigo` | `String` | Código de identificação alfanumérico |
| `nome` | `String` | Nome do núcleo operacional |
| `status` | `String` | Status atual do núcleo |

**Métodos:**
- getters e setters para todos os atributos


#### Classe: `main.FazendaOperacional`

Representa uma fazenda monitorada dentro de um núcleo operacional.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da fazenda |
| `nome` | `String` | Nome da fazenda operacional |
| `status` | `String` | Status atual (ativa, inativa, em alerta) |

**Métodos:**
- getters e setters para todos os atributos


#### Classe: `main.UnidadeProdutiva`

Representa uma unidade produtiva específica pertencente a uma fazenda, sendo o nível mais granular da hierarquia territorial.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da unidade |
| `codigo` | `String` | Código de identificação da unidade |
| `area` | `Double` | Área da unidade produtiva em hectares |
| `/ distanciaBaseProxima` | `Double` | Atributo derivado: distância até a base mais próxima |

**Métodos:**
- getters e setters para todos os atributos
- `getDistanciaBaseProxima()` — valor calculado dinamicamente via rotas de acesso

> **Observação:** O atributo `distanciaBaseProxima` é derivado (notação `/` no diagrama UML), sendo recalculado sempre que as rotas de acesso forem atualizadas.


### 3.2. Localização e Rotas

#### Classe: `Localizacao`

Representa a localização geográfica de entidades do sistema, fornecendo métodos utilitários para cálculo de distâncias e tempos de deslocamento.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `latitude` | `Double` | Coordenada de latitude em graus decimais |
| `longitude` | `Double` | Coordenada de longitude em graus decimais |
| `descricao` | `String` | Descrição textual da localização |

**Métodos:**
- `calcularDistancia(Localizacao outra) : double` — calcula a distância em km entre duas coordenadas
- `calcularTempoDeslocamento(Localizacao destino, double velocidade) : int` — retorna o tempo estimado em minutos
- getters e setters para todos os atributos


#### Classe: `main.RotaAcesso`

Representa rotas de acesso entre bases operacionais e unidades produtivas, funcionando como classe associativa que armazena informações sobre conectividade e acessibilidade do terreno.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da rota |
| `distanciaKm` | `Double` | Distância total da rota em quilômetros |
| `tempoEstimadoMinutos` | `Integer` | Tempo estimado de percurso em minutos |
| `tipoAcesso` | `String` | Tipo de acesso (pavimentada, terra, trilha) |
| `dificuldadeTerreno` | `String` | Nível de dificuldade (baixa, média, alta) |
| `statusRota` | `String` | Status da rota (transitável, bloqueada, manutenção) |
| `dataUltimaAtualizacao` | `LocalDateTime` | Data e hora da última atualização |

**Métodos:**
- getters e setters para todos os atributos


### 3.3. Elementos Operacionais

#### Classe: `main.BaseOperacional`

Representa uma base responsável pela coordenação de recursos e equipes, atuando como hub central para operações de combate a incêndios.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da base |
| `nome` | `String` | Nome da base operacional |
| `status` | `String` | Status atual (ativa, inativa, em alerta) |
| `capacidadeOperacional` | `Integer` | Capacidade máxima de operações simultâneas |

**Métodos:**
- getters e setters para todos os atributos



#### Classe: `main.Equipe`

Representa uma equipe de brigadistas alocada a uma base operacional.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da equipe |
| `tipo` | `String` | Tipo da equipe (terrestre, especializada, resgate) |
| `quantidadeBrigadistas` | `Integer` | Número de brigadistas na equipe |
| `status` | `String` | Status atual (disponível, em operação, em descanso) |

**Métodos:**
- getters e setters para todos os atributos


#### Classe: `main.OcorrenciaIncendio`

Representa uma ocorrência de incêndio registrada no sistema.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da ocorrência |
| `severidade` | `String` | Nível de severidade (baixa, média, alta, crítica) |
| `tipoIncendio` | `String` | Tipo do incêndio (florestal, campo, rasteiro) |
| `status` | `String` | Status (detectado, em combate, controlado, extinto) |
| `dataHoraDeteccao` | `LocalDateTime` | Data e hora de detecção da ocorrência |

**Métodos:**
- getters e setters para todos os atributos


### 3.4. Recursos

#### Classe Abstrata: `main.Recurso`

Classe base abstrata para os diferentes tipos de recursos operacionais disponíveis no sistema. Não pode ser instanciada diretamente — serve apenas como base para as especializações.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único do recurso |
| `tipo` | `String` | Tipo geral do recurso |
| `status` | `String` | Status (disponível, em uso, manutenção, indisponível) |
| `disponibilidade` | `Boolean` | Indicador de disponibilidade imediata |
| `necessidade` | `String` | Descrição de requisitos para uso do recurso |

**Métodos:**
- getters e setters para todos os atributos


#### Classe: `main.RecursoAereo`

Especialização de `main.Recurso` para recursos aéreos. Herda todos os atributos da classe base.

**Atributos específicos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `autonomiaVoo` | `Integer` | Autonomia de voo em minutos |
| `capacidadeCarga` | `Double` | Capacidade de carga em litros (água/retardante) |
| `tipoAeronave` | `String` | Tipo de aeronave (helicóptero, avião, drone) |

**Métodos:**
- getters e setters para atributos herdados e específicos


#### Classe: `main.VeiculoTerrestre`

Especialização de `main.Recurso` para veículos terrestres. Herda todos os atributos da classe base.

**Atributos específicos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `tipoVeiculo` | `String` | Tipo do veículo (caminhão, caminhonete, ATV) |
| `capacidadeAgua` | `Double` | Capacidade do tanque de água em litros |
| `tracao` | `String` | Tipo de tração (4x4, 4x2, especial) |

**Métodos:**
- getters e setters para atributos herdados e específicos


#### Classe: `main.Equipamento`

Especialização de `main.Recurso` para equipamentos e ferramentas. Herda todos os atributos da classe base.

**Atributos específicos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `nome` | `String` | Nome específico do equipamento |
| `quantidade` | `Integer` | Quantidade disponível do equipamento |

**Métodos:**
- getters e setters para atributos herdados e específicos


### 3.5. Infraestrutura

#### Classe: `Infraestrutura`

Representa infraestruturas físicas presentes nas regiões operacionais, como torres de observação, reservatórios de água, postos de apoio e aceiros.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da infraestrutura |
| `tipo` | `String` | Tipo da infraestrutura (torre, reservatório, posto, aceiro) |
| `status` | `String` | Status atual (operacional, em manutenção, inativa) |

**Métodos:**
- getters e setters para todos os atributos


## 4. Implementação

A implementação das classes foi realizada na pasta `/apps/dominio` seguindo as melhores práticas de desenvolvimento em Java. Cada classe possui seus atributos e métodos definidos de acordo com a modelagem apresentada no diagrama de classes.

### 4.1. Estrutura do Projeto

```
/apps/dominio
|-- src
|   |-- RegiaoOperacional.java
|   |-- main.NucleoOperacional.java
|   |-- main.FazendaOperacional.java
|   |-- main.UnidadeProdutiva.java
|   |-- Localizacao.java
|   |-- main.BaseOperacional.java
|   |-- main.Equipe.java
|   |-- main.OcorrenciaIncendio.java
|   |-- main.RotaAcesso.java
|   |-- main.Recurso.java
|   |-- main.RecursoAereo.java
|   |-- main.VeiculoTerrestre.java
|   |-- main.Equipamento.java
|   |-- Infraestrutura.java
|-- test
|   |-- RegiaoOperacionalTest.java
|   |-- NucleoOperacionalTest.java
|   |-- FazendaOperacionalTest.java
|   |-- UnidadeProdutivaTest.java
|   |-- LocalizacaoTest.java
|   |-- BaseOperacionalTest.java
|   |-- EquipeTest.java
|   |-- OcorrenciaIncendioTest.java
|   |-- RotaAcessoTest.java
|   |-- RecursoAereoTest.java
|   |-- VeiculoTerrestreTest.java
|   |-- EquipamentoTest.java
|   |-- InfraestruturaTest.java
```


## 5. Testes Unitários

Os testes unitários foram implementados para garantir o correto funcionamento das classes do domínio.

### 5.1. Estrutura dos Testes

Cada classe implementada possui uma classe correspondente de teste na pasta `/test/java/domain/`. Os testes verificam a criação correta dos objetos, o comportamento dos getters e setters, e a lógica dos métodos utilitários.

### 5.2. Exemplos de Testes

**Teste para `main.OcorrenciaIncendio`**

```java
@Test
public void createOcorrenciaIncendio_ValidInputs_CorrectValues() {
    RegiaoOperacional regiao = new RegiaoOperacional(
        "Região Centro-Oeste", "Abrange estados do Centro-Oeste");
    main.NucleoOperacional nucleo = new main.NucleoOperacional(
        "NC-001", "Núcleo Pantanal", regiao);
    main.FazendaOperacional fazenda = new main.FazendaOperacional(
        "Fazenda Esperança", nucleo);
    main.UnidadeProdutiva unidade = new main.UnidadeProdutiva(
        "UP-042", 350.0, fazenda);

    main.OcorrenciaIncendio ocorrencia = new main.OcorrenciaIncendio(
        "Alta", "Florestal", "Em Combate",
        LocalDateTime.of(2026, 2, 15, 14, 30),
        unidade);

    assertEquals("Alta", ocorrencia.getSeveridade());
    assertEquals("Florestal", ocorrencia.getTipoIncendio());
    assertEquals("Em Combate", ocorrencia.getStatus());
    assertNotNull(ocorrencia.getDataHoraDeteccao());
    assertEquals(unidade, ocorrencia.getUnidadeProdutiva());
}
```

**Teste para `main.BaseOperacional`**

```java
@Test
public void createBaseOperacional_ValidInputs_CorrectValues() {
    Localizacao localizacao = new Localizacao(
        -15.7801, -47.9292, "Brasília - DF");

    main.BaseOperacional base = new main.BaseOperacional(
        "Base Central Brasília", "Ativa", 12, localizacao);

    assertEquals("Base Central Brasília", base.getNome());
    assertEquals("Ativa", base.getStatus());
    assertEquals(12, base.getCapacidadeOperacional());
    assertEquals(localizacao, base.getLocalizacao());
}
```

**Teste para `Localizacao`**

```java
@Test
public void calcularDistancia_DoisPontos_RetornaValorCorreto() {
    Localizacao origem = new Localizacao(
        -23.5505, -46.6333, "São Paulo - SP");
    Localizacao destino = new Localizacao(
        -22.9068, -43.1729, "Rio de Janeiro - RJ");

    double distancia = origem.calcularDistancia(destino);
    int tempo = origem.calcularTempoDeslocamento(destino, 80.0);

    assertTrue(distancia > 350.0 && distancia < 450.0);
    assertTrue(tempo > 260);
}
```

**Teste para `main.RecursoAereo`**

```java
@Test
public void createRecursoAereo_ValidInputs_CorrectValues() {
    main.RecursoAereo aeronave = new main.RecursoAereo(
        "Aeronave", "Disponível", true, "Combate a incêndio",
        180, 4000.0, "Helicóptero");

    assertEquals("Aeronave", aeronave.getTipo());
    assertEquals("Disponível", aeronave.getStatus());
    assertTrue(aeronave.getDisponibilidade());
    assertEquals(180, aeronave.getAutonomiaVoo());
    assertEquals(4000.0, aeronave.getCapacidadeCarga(), 0.01);
    assertEquals("Helicóptero", aeronave.getTipoAeronave());
    assertInstanceOf(main.Recurso.class, aeronave);
}
```

**Teste para `main.RotaAcesso`**

```java
@Test
public void createRotaAcesso_ValidInputs_CorrectValues() {
    main.RotaAcesso rota = new main.RotaAcesso(
        45.7, 35, "Estrada de Terra", "Alta",
        "Transitável",
        LocalDateTime.of(2026, 1, 10, 8, 0));

    assertEquals(45.7, rota.getDistanciaKm(), 0.01);
    assertEquals(35, rota.getTempoEstimadoMinutos());
    assertEquals("Estrada de Terra", rota.getTipoAcesso());
    assertEquals("Alta", rota.getDificuldadeTerreno());
    assertEquals("Transitável", rota.getStatusRota());
    assertNotNull(rota.getDataUltimaAtualizacao());
}
```


## 6. Conclusão

Este documento apresentou a modelagem e implementação das classes do domínio do sistema de gestão territorial e operacional para combate a incêndios florestais. A implementação seguiu as especificações do diagrama de classes e incluiu testes unitários para validação das funcionalidades.

A separação clara entre hierarquia territorial, elementos operacionais, recursos e infraestrutura permite que cada módulo do sistema seja desenvolvido e mantido de forma independente, respeitando os princípios de alta coesão e baixo acoplamento da engenharia de software.

A utilização de herança para a hierarquia de recursos, de composição e agregação para os relacionamentos de `main.BaseOperacional`, e de classe associativa para `main.RotaAcesso` demonstra aplicação adequada de conceitos de orientação a objetos, facilitando futuras extensões do sistema.
