# Modelagem e Implementação das Classes do Domínio

## 1. Introdução

Este documento apresenta a modelagem e a implementação das classes do domínio relacionadas ao sistema de gestão territorial e operacional para combate a incêndios florestais, desenvolvida com base nos requisitos levantados junto ao parceiro do projeto.

A modelagem foi realizada utilizando UML (Unified Modeling Language), por meio de um diagrama de classes que representa as principais entidades do domínio, seus atributos e relacionamentos. A implementação das classes é realizada em Java, seguindo boas práticas de orientação a objetos, acompanhada de testes unitários.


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

Esta categoria representa a estrutura hierárquica de divisão territorial do sistema, desde a base operacional, passando pelos núcleos e fazendas até as UPs (Unidades Produtivas).

#### Classe: `BaseOperacional`

Representa o nível mais alto da hierarquia territorial, agrupando os núcleos operacionais de uma região.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da base operacional |
| `nome` | `String` | Nome da base operacional |
| `descricao` | `String` | Descrição detalhada da base |
| `statusOperacional` | `String` | Status atual (completo, em manutenção) |

**Métodos:**



#### Classe: `NucleoOperacional`

Representa um núcleo operacional pertencente a uma base, funcionando como subdivisão administrativa da hierarquia territorial.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único do núcleo |
| `codigo` | `String` | Código de identificação alfanumérico |
| `nome` | `String` | Nome para identificação do núcleo |
| `status` | `String` | Status atual |

**Métodos:**


#### Classe: `FazendaOperacional`

Representa uma fazenda monitorada dentro de um núcleo operacional.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da fazenda |
| `nome` | `String` | Nome da fazenda operacional |
| `status` | `String` | Status atual (ativa, inativa, em alerta) |

**Métodos:**


#### Classe: `UnidadeProdutiva`

Representa uma unidade produtiva específica pertencente a uma fazenda, sendo o nível mais granular da hierarquia territorial.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da unidade |
| `codigo` | `String` | Código de identificação da unidade |
| `area` | `Double` | Área da unidade produtiva em hectares |
| `/ distanciaBaseProxima` | `Double` | Distância até o rastreador mais próximo, calculado a partir das rotas de acesso disponíveis dadas pela OcorrênciaIncêndio e Rastreadores|

**Métodos:**
- `calcularDistanciaBaseProxima()` — percorre as rotas de acesso e retorna a menor distância até um rastreador


### 3.2. Rotas

#### Classe: `RotaAcesso`

Representa rotas de acesso entre rastreadores e unidades produtivas, funcionando como classe que armazena informações sobre conectividade e acessibilidade do terreno.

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
- `verificarAcessibilidade()` — verifica se o `statusRota` permite o tráfego no momento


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
- `verificarCapacidade()` — verifica se o `capacidadeOperacional` ainda permite novas alocações
- `alocarEquipe()` — realiza o envio de equipes para as ocorrências de incêndio
- `alocarRecursos()` — realiza o envio de recursos para as ocorrências de incêndio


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
- `verificarDisponibilidade()` — verifica se o status da equipe permite alocação para uma ocorrência
- `atenderOcorrencia()` — direciona a equipe para atendimento de uma ocorrência de incêndio


#### Classe: `OcorrenciaIncendio`

Representa uma ocorrência de incêndio registrada no sistema.

**Atributos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `id` | `Long` | Identificador único da ocorrência |
| `severidade` | `String` | Nível de severidade (baixa, média, alta, crítica) |
| `tipoIncendio` | `String` | Tipo do incêndio (copa, florestal, subterrâneo) |
| `status` | `String` | Status (detectado, em combate, controlado, extinto) |
| `dataHoraDeteccao` | `LocalDateTime` | Data e hora de detecção da ocorrência |
| `latitude` | `Double` | Coordenada de latitude do incêndio |
| `longitude` | `Double` | Coordenada de longitude do incêndio |

**Métodos:**
- `registrarOcorrencia()` — identifica e registra o incêndio com suas características iniciais
- `calcularTempoResposta()` — calcula o tempo decorrido desde o registro até o início do combate
- `verificarMelhorRecurso()` — seleciona o recurso mais adequado com base no `tipoIncendio` e `severidade`
- `verificarMelhorRota()` — identifica a rota mais viável para chegar até o incêndio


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
- `verificarDisponibilidade()` — verifica se o recurso está disponível para alocação


#### Classe: `RecursoAereo`

Especialização de `Recurso` para recursos aéreos. Herda todos os atributos da classe base.

**Atributos específicos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `autonomiaVoo` | `Integer` | Autonomia de voo em minutos |
| `capacidadeCarga` | `Double` | Capacidade de carga em litros (água/retardante) |
| `tipoAeronave` | `String` | Tipo de aeronave (helicóptero, avião, drone) |
| `quantidade` | `Integer` | Quantidade disponível de aeronaves |

**Métodos:**
- `verificarDisponibilidade()` — verifica disponibilidade considerando `autonomiaVoo` e `capacidadeCarga`


#### Classe: `VeiculoTerrestre`

Especialização de `Recurso` para veículos terrestres. Herda todos os atributos da classe base.

**Atributos específicos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `tipoVeiculo` | `String` | Tipo do veículo (caminhão, caminhonete, ATV) |
| `capacidadeAgua` | `Double` | Capacidade do tanque de água em litros |
| `tracao` | `String` | Tipo de tração (4x4, 4x2, especial) |
| `quantidade` | `Integer` | Quantidade disponível de veículos terrestres |

**Métodos:**
- `verificarDisponibilidade()` — verifica disponibilidade considerando `capacidadeAgua` e estado do veículo


#### Classe: `Equipamento`

Especialização de `Recurso` para equipamentos e ferramentas. Herda todos os atributos da classe base.

**Atributos específicos:**

| Atributo | Tipo | Descrição |
|---|---|---|
| `nome` | `String` | Nome específico do equipamento |
| `quantidade` | `Integer` | Quantidade disponível do equipamento |

**Métodos:**
- `verificarDisponibilidade()` — verifica disponibilidade com base no `status`
- `verificarQuantidade()` — verifica se a `quantidade` disponível é suficiente para atender a ocorrência


## 4. Implementação

A implementação das classes foi realizada na pasta `/apps/dominio` seguindo as melhores práticas de desenvolvimento em Java. Cada classe possui seus atributos e métodos definidos de acordo com a modelagem apresentada no diagrama de classes.

### 4.1. Estrutura do Projeto

```
/apps/dominio
|-- src
|   |-- BaseOperacional.java
|   |-- NucleoOperacional.java
|   |-- FazendaOperacional.java
|   |-- UnidadeProdutiva.java
|   |-- Rastreadores.java
|   |-- Equipe.java
|   |-- OcorrenciaIncendio.java
|   |-- RotaAcesso.java
|   |-- Recurso.java
|   |-- RecursoAereo.java
|   |-- VeiculoTerrestre.java
|   |-- Equipamento.java
|-- test
|   |-- BaseOperacionalTest.java
|   |-- NucleoOperacionalTest.java
|   |-- FazendaOperacionalTest.java
|   |-- UnidadeProdutivaTest.java
|   |-- RastreadoresTest.java
|   |-- EquipeTest.java
|   |-- OcorrenciaIncendioTest.java
|   |-- RotaAcessoTest.java
|   |-- RecursoAereoTest.java
|   |-- VeiculoTerrestreTest.java
|   |-- EquipamentoTest.java
```


## 5. Testes Unitários

Os testes unitários foram implementados para garantir o correto funcionamento das classes do domínio.

### 5.1. Estrutura dos Testes

Cada classe implementada possui uma classe correspondente de teste na pasta `/test/`. Os testes verificam a criação correta dos objetos, o comportamento dos getters e setters, e a lógica dos métodos de negócio.

### 5.2. Exemplos de Testes

**Teste para `OcorrenciaIncendio`**

```java
@Test
public void createOcorrenciaIncendio_ValidInputs_CorrectValues() {
    BaseOperacional base = new BaseOperacional(
        "BA", "Abrange sul da Bahia");
    NucleoOperacional nucleo = new NucleoOperacional(
        "C1", "Núcleo Central 1", base);
    FazendaOperacional fazenda = new FazendaOperacional(
        "Fazenda Leste C1", nucleo);
    UnidadeProdutiva unidade = new UnidadeProdutiva(
        "C1JH01", 350.0, fazenda);

    OcorrenciaIncendio ocorrencia = new OcorrenciaIncendio(
        "Alta", "Subterrâneo", "Em Combate",
        LocalDateTime.of(2026, 2, 15, 14, 30),
        -23.5750, -46.3050, unidade);

    assertEquals("Alta", ocorrencia.getSeveridade());
    assertEquals("Subterrâneo", ocorrencia.getTipoIncendio());
    assertEquals("Em Combate", ocorrencia.getStatus());
    assertNotNull(ocorrencia.getDataHoraDeteccao());
    assertEquals(-23.5750, ocorrencia.getLatitude(), 0.0001);
    assertEquals(-46.3050, ocorrencia.getLongitude(), 0.0001);
    assertEquals(unidade, ocorrencia.getUnidadeProdutiva());
}
```

**Teste para `Rastreadores`**

```java
@Test
public void createRastreadores_ValidInputs_CorrectValues() {
    Rastreadores rastreador = new Rastreadores(
        "Rastreador Núcleo C1 São Paulo", "Ativo", 12,
        -23.5750, -46.3050);

    assertEquals("Rastreador Núcleo C1 São Paulo", rastreador.getNome());
    assertEquals("Ativo", rastreador.getStatus());
    assertEquals(12, rastreador.getCapacidadeOperacional());
    assertEquals(-23.5750, rastreador.getLatitude(), 0.0001);
    assertEquals(-46.3050, rastreador.getLongitude(), 0.0001);
}
```

**Teste para `RecursoAereo`**

```java
@Test
public void createRecursoAereo_ValidInputs_CorrectValues() {
    RecursoAereo aeronave = new RecursoAereo(
        "Aeronave", "Disponível", true, "Combate a incêndio",
        180, 4000.0, "Helicóptero", 12);

    assertEquals("Aeronave", aeronave.getTipo());
    assertEquals("Disponível", aeronave.getStatus());
    assertTrue(aeronave.getDisponibilidade());
    assertEquals(180, aeronave.getAutonomiaVoo());
    assertEquals(4000.0, aeronave.getCapacidadeCarga(), 0.01);
    assertEquals("Helicóptero", aeronave.getTipoAeronave());
    assertEquals(12, aeronave.getQuantidade())
    assertInstanceOf(Recurso.class, aeronave);
}
```

**Teste para `RotaAcesso`**

```java
@Test
public void createRotaAcesso_ValidInputs_CorrectValues() {
    RotaAcesso rota = new RotaAcesso(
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

**Teste para `Equipe`**

```java
@Test
public void createEquipe_ValidInputs_CorrectValues() {
    Equipe equipe = new Equipe(
        "Terrestre", 8, "Disponível");

    assertEquals("Terrestre", equipe.getTipo());
    assertEquals(8, equipe.getQuantidadeBrigadistas());
    assertEquals("Disponível", equipe.getDisponibilidade());
    assertTrue(equipe.verificarDisponibilidade());
}
```


## 6. Conclusão

Este documento apresentou a modelagem e implementação das classes do domínio do sistema de gestão territorial e operacional para combate a incêndios florestais. A implementação seguiu as especificações do diagrama de classes e incluiu testes unitários para validação das funcionalidades.

A separação clara entre hierarquia territorial, elementos operacionais, recursos e rotas permite que cada módulo do sistema seja desenvolvido e mantido de forma independente, respeitando os princípios de alta coesão e baixo acoplamento da engenharia de software.
