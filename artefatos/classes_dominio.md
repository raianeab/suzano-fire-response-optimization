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


### **3.1. Hierarquia Territorial**

#### **Classe: `BaseOperacional`**

Representa o nível mais alto da hierarquia territorial, agrupando os núcleos operacionais de uma região.

##### **Atributos**

| Atributo | Tipo | Descrição |
| ----- | ----- | ----- |
| `id` | `Long` | Identificador único da base operacional |
| `nome` | `String` | Nome da base operacional |
| `descricao` | `String` | Descrição detalhada da base |
| `statusOperacional` | `String` | Status atual (ativa, inativa, em manutenção) |

##### **Métodos**

* getters e setters para todos os atributos


#### **Classe: `NucleoOperacional`**

Representa um núcleo operacional pertencente a uma base.

##### **Atributos**

| Atributo | Tipo | Descrição |
| ----- | ----- | ----- |
| `id` | `Long` | Identificador único do núcleo |
| `codigo` | `String` | Código identificador |
| `nome` | `String` | Nome do núcleo |
| `status` | `String` | Status atual |

##### **Métodos**

* getters e setters para todos os atributos


#### **Classe: `FazendaOperacional`**

Representa uma fazenda monitorada dentro de um núcleo operacional.

##### **Atributos**

| Atributo | Tipo | Descrição |
| ----- | ----- | ----- |
| `id` | `Long` | Identificador único |
| `nome` | `String` | Nome da fazenda |
| `status` | `String` | Status atual |

##### **Métodos**

* getters e setters para todos os atributos


#### **Classe: `UnidadeProdutiva`**

Representa uma unidade produtiva pertencente a uma fazenda.

##### **Atributos**

| Atributo | Tipo | Descrição |
| ----- | ----- | ----- |
| `id` | `Long` | Identificador único |
| `codigo` | `String` | Código da unidade |
| `area` | `Double` | Área em hectares |
| `/distanciaBaseProxima` | `Double` | Atributo derivado |

##### **Métodos**

* getters e setters

* `calcularDistanciaBaseProxima()`
   Percorre as rotas de acesso disponíveis e retorna a menor distância até um rastreador ativo.


### **3.2. Rotas**

#### **Classe: `RotaAcesso`**

Representa as rotas entre rastreadores e unidades produtivas.

##### **Atributos**

| Atributo | Tipo |
| ----- | ----- |
| `id` | `Long` |
| `distanciaKm` | `Double` |
| `tempoEstimadoMinutos` | `Integer` |
| `tipoAcesso` | `String` |
| `dificuldadeTerreno` | `String` |
| `statusRota` | `String` |
| `dataUltimaAtualizacao` | `LocalDateTime` |

##### **Métodos**

* getters e setters

* `verificarAcessibilidade()`
   Retorna `true` se a rota estiver transitável e dentro de um nível aceitável de dificuldade para operação.


### **3.3. Elementos Operacionais**

#### **Classe: `Rastreadores`**

Representa o centro coordenador de operações.

##### **Atributos**

| Atributo | Tipo |
| ----- | ----- |
| `id` | `Long` |
| `nome` | `String` |
| `status` | `String` |
| `capacidadeOperacional` | `Integer` |
| `latitude` | `Double` |
| `longitude` | `Double` |

##### **Métodos**

* getters e setters

* `alocarEquipe(Equipe equipe)`
   Associa uma equipe ao rastreador, caso haja capacidade disponível.

* `alocarRecursos(List<Recurso> recursos)`
   Aloca recursos ao rastreador para suporte às operações.

* `verificarCapacidade()`
   Verifica se o número atual de operações é inferior à capacidade operacional máxima.


#### **Classe: `Equipe`**

Representa uma equipe de brigadistas.

##### **Atributos**

| Atributo | Tipo |
| ----- | ----- |
| `id` | `Long` |
| `tipo` | `String` |
| `quantidadeBrigadistas` | `Integer` |
| `disponibilidade` | `String` |

##### **Métodos**

* getters e setters

* `verificarDisponibilidade()`
   Retorna `true` se a equipe estiver disponível para nova ocorrência.

* `atenderOcorrencia(OcorrenciaIncendio ocorrencia)`
   Associa a equipe a uma ocorrência e altera seu status para "em operação".


#### **Classe: `OcorrenciaIncendio`**

Representa um incêndio registrado no sistema.

##### **Atributos**

| Atributo | Tipo |
| ----- | ----- |
| `id` | `Long` |
| `severidade` | `String` |
| `tipoIncendio` | `String` |
| `status` | `String` |
| `dataHoraDeteccao` | `LocalDateTime` |
| `latitude` | `Double` |
| `longitude` | `Double` |
| `unidadeProdutiva` | `UnidadeProdutiva` |

##### **Métodos**

* getters e setters

* `registrarOcorrencia()`
   Inicializa a ocorrência com status "detectado" e registra data/hora.

* `calcularTempoResposta(LocalDateTime horaChegada)`
   Calcula o tempo entre detecção e início do atendimento.

* `verificarMelhorRecurso(List<Recurso> recursos)`
   Retorna o recurso disponível mais adequado com base na severidade.

* `verificarMelhorRota(List<RotaAcesso> rotas)`
   Retorna a rota acessível com menor tempo estimado.


### **3.4. Recursos**

#### **Classe Abstrata: `Recurso`**

Classe base para todos os recursos operacionais.

##### **Atributos**

| Atributo | Tipo |
| ----- | ----- |
| `id` | `Long` |
| `tipo` | `String` |
| `status` | `String` |
| `disponibilidade` | `Boolean` |
| `necessidade` | `String` |

##### **Métodos**

* getters e setters

* `verificarDisponibilidade()`
   Retorna `true` se o recurso estiver disponível e operacional.


#### **Classe: `RecursoAereo`**

Especialização de `Recurso`.

##### **Atributos Específicos**

| Atributo | Tipo |
| ----- | ----- |
| `autonomiaVoo` | `Integer` |
| `capacidadeCarga` | `Double` |
| `tipoAeronave` | `String` |
| `quantidade` | `Integer` |

##### **Métodos**

* getters e setters

* herda `verificarDisponibilidade()`


#### **Classe: `VeiculoTerrestre`**

Especialização de `Recurso`.

##### **Atributos Específicos**

| Atributo | Tipo |
| ----- | ----- |
| `tipoVeiculo` | `String` |
| `capacidadeAgua` | `Double` |
| `tracao` | `String` |
| `quantidade` | `Integer` |

##### **Métodos**

* getters e setters

* herda `verificarDisponibilidade()`


#### **Classe: `Equipamento`**

Especialização de `Recurso`.

##### **Atributos Específicos**

| Atributo | Tipo |
| ----- | ----- |
| `nome` | `String` |
| `quantidade` | `Integer` |

##### **Métodos**

* getters e setters

* herda `verificarDisponibilidade()`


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

        //Testando os sets
        rota.setDistanciaKm(32.7);
        rota.setTempoEstimadoMinutos(23);
        rota.setTipoAcesso("Rodovia");
        rota.setDificuldadeTerreno("Baixa");
        rota.setStatusRota("Interditada");
        rota.setDataUltimaAtualizacao(dataAtualizacao);

        assertEquals(32.7, rota.getDistanciaKm(), 0.01);
        assertEquals(23, rota.getTempoEstimadoMinutos());
        assertEquals("Rodovia", rota.getTipoAcesso());
        assertEquals("Baixa", rota.getDificuldadeTerreno());
        assertEquals("Interditada", rota.getStatusRota());
        assertEquals(dataAtualizacao, rota.getDataUltimaAtualizacao());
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

        //Testando os sets
        rastreador.setNome("Rastreador-002");
        rastreador.setStatus("Inativo");
        rastreador.setCapacidadeOperacional(200);
        rastreador.setLatitude(32.5445);
        rastreador.setLongitude(-32.2135);

        assertEquals("Rastreador-002", rastreador.getNome());
        assertEquals("Inativo", rastreador.getStatus());
        assertEquals(200, rastreador.getCapacidadeOperacional());
        assertEquals(32.5445, rastreador.getLatitude(), 0.0001);
        assertEquals(-32.2135, rastreador.getLongitude(), 0.0001);

    }
```

**Teste para `RecursoAereo`**




## 6. Conclusão

Este documento apresentou a modelagem e implementação das classes do domínio do sistema de gestão territorial e operacional para combate a incêndios florestais. A implementação seguiu as especificações do diagrama de classes e incluiu testes unitários para validação das funcionalidades.

A separação clara entre hierarquia territorial, elementos operacionais e recursos permite que cada módulo do sistema seja desenvolvido e mantido de forma independente, respeitando os princípios de alta coesão e baixo acoplamento da engenharia de software.

