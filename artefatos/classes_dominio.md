# Modelagem e Implementação das Classes do Domínio

## 1. Introdução

Este documento apresenta a modelagem e a implementação das classes do domínio relacionadas ao **sistema de gestão territorial e operacional para combate a incêndios florestais**, desenvolvida com base nos requisitos levantados junto ao parceiro do projeto.

A modelagem foi realizada utilizando **UML (Unified Modeling Language)**, por meio de um diagrama de classes que representa as principais entidades do domínio, seus atributos e relacionamentos. A implementação das classes é realizada em Java, seguindo boas práticas de orientação a objetos, acompanhada de testes unitários.


## 2. Diagrama de Classes

### 2.1. Visão Geral

O diagrama de classes representa as entidades principais do domínio, seus atributos e os relacionamentos entre elas, permitindo a compreensão da estrutura do sistema proposto. A modelagem está organizada em quatro grandes grupos conceituais:

- **Hierarquia Territorial**: `BaseOperacional`, `NucleoOperacional`, `FazendaOperacional` e `UnidadeProdutiva`
- **Elementos Operacionais**: `Rastreadores`, `Equipe` e `OcorrenciaIncendio`
- **Recursos**: hierarquia de classes derivadas da classe abstrata `Recurso`
- **Elementos de Suporte**: `RotaAcesso`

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

Esta categoria representa a estrutura hierárquica de divisão territorial do sistema, desde a base operacional mais ampla até as unidades produtivas específicas.

#### Classe: `BaseOperacional`

Representa o nível mais alto da hierarquia territorial, agrupando os núcleos operacionais de uma região.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da base operacional |
| `nome` | `String` | Nome da base operacional |
| `descricao` | `String` | Descrição detalhada da base |
| `statusOperacional` | `String` | Status atual (ativa, inativa, em manutenção) |

**Métodos:**
- getters e setters para todos os atributos


#### Classe: `NucleoOperacional`

Representa um núcleo operacional pertencente a uma base, funcionando como subdivisão administrativa da hierarquia territorial.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único do núcleo |
| `codigo` | `String` | Código de identificação alfanumérico |
| `nome` | `String` | Nome do núcleo operacional |
| `status` | `String` | Status atual do núcleo |

**Métodos:**
- getters e setters para todos os atributos


#### Classe: `FazendaOperacional`

Representa uma fazenda monitorada dentro de um núcleo operacional.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da fazenda |
| `nome` | `String` | Nome da fazenda operacional |
| `status` | `String` | Status atual (ativa, inativa, em alerta) |

**Métodos:**
- getters e setters para todos os atributos


#### Classe: `UnidadeProdutiva`

Representa uma unidade produtiva específica pertencente a uma fazenda, sendo o nível mais granular da hierarquia territorial.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da unidade |
| `codigo` | `String` | Código de identificação da unidade |
| `area` | `Double` | Área da unidade produtiva em hectares |
| `/ distanciaBaseProxima` | `Double` | Atributo derivado: distância até o rastreador mais próximo |

**Métodos:**
- `calcularDistanciaBaseProxima()` — percorre as rotas de acesso e retorna a menor distância até um rastreador

> **Observação:** O atributo `distanciaBaseProxima` é derivado (notação `/` no diagrama UML), sendo calculado dinamicamente a partir das rotas de acesso disponíveis.


### 3.2. Rotas

#### Classe: `RotaAcesso`

Representa rotas de acesso entre rastreadores e unidades produtivas, funcionando como classe associativa que armazena informações sobre conectividade e acessibilidade do terreno.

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

#### Classe: `Rastreadores`

Representa um rastreador responsável pela coordenação de recursos e equipes, atuando como hub central para operações de combate a incêndios.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único do rastreador |
| `nome` | `String` | Nome do rastreador |
| `status` | `String` | Status atual (ativo, inativo, em alerta) |
| `capacidadeOperacional` | `Integer` | Capacidade máxima de operações simultâneas |
| `latitude` | `Double` | Coordenada de latitude do rastreador |
| `longitude` | `Double` | Coordenada de longitude do rastreador |

**Métodos:**
- getters e setters para todos os atributos


#### Classe: `Equipe`

Representa uma equipe de brigadistas alocada a um rastreador.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da equipe |
| `tipo` | `String` | Tipo da equipe (terrestre, especializada, resgate) |
| `quantidadeBrigadistas` | `Integer` | Número de brigadistas na equipe |
| `disponibilidade` | `String` | Status atual (disponível, em operação, em descanso) |

**Métodos:**
- getters e setters para todos os atributos


#### Classe: `OcorrenciaIncendio`

Representa uma ocorrência de incêndio registrada no sistema.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da ocorrência |
| `severidade` | `String` | Nível de severidade (baixa, média, alta, crítica) |
| `tipoIncendio` | `String` | Tipo do incêndio (florestal, copa, subterrâneo) |
| `status` | `String` | Status (detectado, em combate, controlado, extinto) |
| `dataHoraDeteccao` | `LocalDateTime` | Data e hora de detecção da ocorrência |
| `latitude` | `Double` | Coordenada de latitude do incêndio |
| `longitude` | `Double` | Coordenada de longitude do incêndio |
| unidadeProdutiva | UnidadeProdutiva | Unidade onde o incêndio ocorreu |

**Métodos:**
- getters e setters para todos os atributos


### 3.4. Recursos

#### Classe Abstrata: `Recurso`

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


#### Classe: `RecursoAereo`

Especialização de `Recurso` para recursos aéreos. Herda todos os atributos da classe base.

**Atributos específicos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `autonomiaVoo` | `Integer` | Autonomia de voo em minutos |
| `capacidadeCarga` | `Double` | Capacidade de carga em litros (água/retardante) |
| `tipoAeronave` | `String` | Tipo de aeronave (helicóptero, avião, drone) |
| `quantidade` | `Integer` | Quantidade disponível deste recurso aéreo |

**Métodos:**
- getters e setters para atributos herdados e específicos


#### Classe: `VeiculoTerrestre`

Especialização de `Recurso` para veículos terrestres. Herda todos os atributos da classe base.

**Atributos específicos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `tipoVeiculo` | `String` | Tipo do veículo (caminhão, caminhonete, ATV) |
| `capacidadeAgua` | `Double` | Capacidade do tanque de água em litros |
| `tracao` | `String` | Tipo de tração (4x4, 4x2, especial) |
| `quantidade` | `Integer` | Quantidade disponível deste veículo |

**Métodos:**
- getters e setters para atributos herdados e específicos


#### Classe: `Equipamento`

Especialização de `Recurso` para equipamentos e ferramentas. Herda todos os atributos da classe base.

**Atributos específicos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `nome` | `String` | Nome específico do equipamento |
| `quantidade` | `Integer` | Quantidade disponível do equipamento |

**Métodos:**
- getters e setters para atributos herdados e específicos


## 4. Implementação

A implementação das classes foi realizada seguindo as melhores práticas de desenvolvimento em Java. Cada classe possui seus atributos e métodos definidos de acordo com a modelagem apresentada no diagrama de classes.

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

Os testes unitários foram implementados para garantir o correto funcionamento das classes do domínio.

### 5.1. Estrutura dos Testes

Cada classe implementada possui uma classe correspondente de teste. Os testes verificam a criação correta dos objetos, o comportamento dos getters e setters, e a lógica dos métodos de negócio.

### 5.2. Exemplos de Testes

**Teste para `RotaAcesso`**

```java
@Test
public void createRotaAcesso_ValidInputs_CorrectValues() {
    LocalDateTime dataAtualizacao = LocalDateTime.of(2026, 1, 10, 8, 0);

    // Criando entidade
    RotaAcesso rota = new RotaAcesso(
        45.7, 35, "Estrada de Terra", "Alta", "Transitável", dataAtualizacao
    );

    assertEquals(45.7, rota.getDistanciaKm(), 0.01);
    assertEquals(35, rota.getTempoEstimadoMinutos());
    assertEquals("Estrada de Terra", rota.getTipoAcesso());
    assertEquals("Alta", rota.getDificuldadeTerreno());
    assertEquals("Transitável", rota.getStatusRota());
    assertEquals(dataAtualizacao, rota.getDataUltimaAtualizacao());
    assertNull(rota.getId());
}
```

**Teste para `Rastreadores`**

```java
@Test
public void createRastreadores_ValidInputs_CorrectValues() {
    // Criando entidade
    Rastreadores rastreador = new Rastreadores(
        "Rastreador-001", "Ativo", 100, -21.7945, -48.1759
    );

    assertEquals("Rastreador-001", rastreador.getNome());
    assertEquals("Ativo", rastreador.getStatus());
    assertEquals(100, rastreador.getCapacidadeOperacional());
    assertEquals(-21.7945, rastreador.getLatitude(), 0.0001);
    assertEquals(-48.1759, rastreador.getLongitude(), 0.0001);
    assertNull(rastreador.getId());
}
```

**Teste para `RecursoAereo`**

```java
@Test
public void createRecursoAereo_ValidInputs_CorrectValues() {
    // Criando entidade
    RecursoAereo aeronave = new RecursoAereo(
        "Aeronave", "Disponível", true, "Alta",
        180, 4000.0, "Helicóptero", 12
    );

    // Atributos herdados de Recurso
    assertEquals("Aeronave", aeronave.getTipo());
    assertEquals("Disponível", aeronave.getStatus());
    assertTrue(aeronave.getDisponibilidade());
    assertEquals("Alta", aeronave.getNecessidade());

    // Atributos específicos de RecursoAereo
    assertEquals(180, aeronave.getAutonomiaVoo());
    assertEquals(4000.0, aeronave.getCapacidadeCarga(), 0.01);
    assertEquals("Helicóptero", aeronave.getTipoAeronave());
    assertEquals(12, aeronave.getQuantidade());

    // Verifica herança
    assertTrue(aeronave instanceof Recurso);
    assertNull(aeronave.getId());
}
```

**Teste para `Equipe`**

```java
@Test
public void createEquipe_ValidInputs_CorrectValues() {
    // Criando entidade
    Equipe equipe = new Equipe(
        "Brigada Florestal", 12, "Disponível"
    );

    assertEquals("Brigada Florestal", equipe.getTipo());
    assertEquals(12, equipe.getQuantidadeBrigadistas());
    assertEquals("Disponível", equipe.getDisponibilidade());
    assertNull(equipe.getId());
}
```

**Teste para `OcorrenciaIncendio`**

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
}
```


## 6. Conclusão

Este documento apresentou a modelagem e implementação das classes do domínio do sistema de gestão territorial e operacional para combate a incêndios florestais. A implementação seguiu as especificações do diagrama de classes e incluiu testes unitários para validação das funcionalidades.

A separação clara entre hierarquia territorial, elementos operacionais e recursos permite que cada módulo do sistema seja desenvolvido e mantido de forma independente, respeitando os princípios de alta coesão e baixo acoplamento da engenharia de software.

