# Estrutura do Grafo e Algoritmo — Min-Cost Flow (SSP)

&emsp;A fundamentação matemática completa — variáveis, parâmetros, função objetivo, restrições e índices de custo e prioridade — está documentada em /artefatos/modelagem_matematica.md.


## 1. Estrutura de Dados do Grafo

&emsp;O problema é modelado como um **grafo bipartido direcionado** `G = (V, E)`, onde os nós à esquerda são rastreadores (oferta) e os nós à direita são UPs (Unidades Produtivas) com ocorrência ativa (demanda). Cada aresta representa uma rota potencial entre um rastreador e uma UP.

&emsp;Essa estrutura foi escolhida porque a decisão central do problema é sempre "de qual rastreador sai qual recurso, em qual quantidade, para qual UP", o que mapeia diretamente para um problema de fluxo em rede bipartida.

### 1.1 Classes utilizadas

As classes do domínio (`/apps/dominio`) são usadas diretamente na construção do grafo:

| Classe do domínio | Papel no grafo |
|---|---|
| `Rastreadores` | Nó de origem — carrega disponibilidade de recursos e coordenadas geográficas |
| `UnidadeProdutiva` | Nó de destino — carrega demanda por recurso e índice de prioridade $P_j$ |
| `RotaAcesso` | Aresta — carrega distância, tempo estimado, confiabilidade e status |
| `OcorrenciaIncendio` | Associa uma UP a um foco ativo; fornece severidade, tipo e coordenadas |

O algoritmo é executado uma vez para cada subtipo de `Recurso` disponível no rastreador (`RecursoAereo`, `VeiculoTerrestre`, `Equipamento`), pois cada tipo possui oferta e demanda independentes e não é substituível pelos demais. O recurso parametriza a execução mas não compõe os nós do grafo.

### 1.2 Arestas

Cada aresta `(i, j)` com `i` sendo os rastreadores e `j` as UPs carrega, por tipo de recurso `R`:

```java
class Aresta {
    long   rastreadorId;
    long   upId;
    double custoLogistico;   // C_ij normalizado [0,1] — ver modelagem matemática §1.5.3
    int    capacidade;       // Cap_ij^R
    int    fluxo;            // f_ij^R, preenchido pelo algoritmo
}
```

Arestas com `statusRota` diferente de `"Transitável"` são descartadas na construção.

&emsp;Para tratar o não-atendimento, são adicionadas **arestas de penalização** artificiais para cada UP e recurso, com custo proporcional à prioridade `P_j`. Isso permite ao algoritmo decidir matematicamente entre atender a UP ou incorrer na penalização — replicando exatamente a função objetivo definida na modelagem (§1.5.5).


## 2. Leitura dos Dados de Entrada

&emsp;Os dados de entrada serão fornecidos pelo parceiro Suzano. O formato e a estrutura dos arquivos serão definidos após alinhamento com a empresa, e esta seção será atualizada para refletir a implementação da leitura.

Os dados esperados, conforme levantamento de requisitos, são:
- Coordenadas e status dos rastreadores
- Coordenadas, severidade, valor da madeira e idade da área das UPs
- Atributos das rotas de acesso entre rastreadores e UPs (distância, tempo estimado, confiabilidade, status)
- Disponibilidade de recursos por rastreador e demanda por recurso em cada UP


## 3. Construção do Grafo

```java
public Grafo construirGrafo(List<Rastreadores> rastreadores,
                             List<OcorrenciaIncendio> ocorrencias,
                             List<RotaAcesso> rotas,
                             String tipoRecurso) {
    Grafo g = new Grafo();

    // Nós de origem
    for (Rastreadores r : rastreadores) {
        if ("Ativo".equals(r.getStatus()))
            g.adicionarNoOrigem(r.getId(), r.getDisponibilidade(tipoRecurso));
    }

    // Nós de destino com prioridade calculada
    for (OcorrenciaIncendio oc : ocorrencias) {
        double prioridade = calcularPrioridade(oc); // ver modelagem matemática §1.5.4
        g.adicionarNoDestino(oc.getUpId(), oc.getDemanda(tipoRecurso), prioridade);
    }

    // Arestas de rota
    for (RotaAcesso rota : rotas) {
        if (rota.verificarAcessibilidade()) {
            double custo = calcularCustoLogistico(rota); // ver §1.5.3
            g.adicionarAresta(rota.getRastreadorId(), rota.getUpId(),
                              custo, rota.getCapacidade(tipoRecurso));
        }
    }

    // Arestas de penalização por déficit
    for (No destino : g.getNosDestino())
        g.adicionarArestaPenalizacao(destino.getId(),
                                     lambda * destino.getPrioridade(),
                                     destino.getDemanda());
    return g;
}
```


## 4. Algoritmo — Successive Shortest Paths (SSP)

### 4.1 Por que SSP

&emsp;O SSP é um algoritmo clássico da literatura para resolução de problemas de **Fluxo de Custo Mínimo** (Ahuja, Magnanti e Orlin, 1993), que é exatamente a classe do problema modelado. Vantagens diretas para este caso:

- Estrutura compatível com o grafo bipartido construído;
- Pelo Teorema da Integralidade de Fluxo, produz soluções naturalmente inteiras quando capacidades e demandas são inteiras — sem necessidade de variáveis binárias;
- Complexidade polinomial, viável para execução em tempo real.

### 4.2 Implementação

```java
public ResultadoAlocacao executarSSP(Grafo g) {
    ResultadoAlocacao resultado = new ResultadoAlocacao();
    atualizarPotenciais(g); // potenciais de Johnson para permitir Dijkstra com custos negativos

    while (g.temDemandaInsatisfeita()) {
        List<Aresta> caminho = dijkstra.menorCaminho(g); // caminho de menor custo no grafo residual
        if (caminho == null) break;

        int gargalo = calcularGargalo(caminho);
        enviarFluxo(caminho, gargalo, g, resultado);
        atualizarPotenciais(g);
    }

    resultado.calcularDeficits(g);
    return resultado;
}
```

**Ajustes ao algoritmo clássico:**

- **Potenciais de Johnson**: o grafo residual pode conter arestas com custo negativo (arestas reversas). Os potenciais de Johnson transformam os custos para não-negativos sem alterar os caminhos mínimos, permitindo o uso de Dijkstra com heap — mantendo a complexidade total em $O(V \cdot E \cdot \log V)$ no lugar de $O(V^2 \cdot E)$ com Bellman-Ford.
- **Arestas de penalização**: o SSP clássico exige que toda demanda seja atendida. As arestas artificiais de penalização (seção 3) permitem que o algoritmo trate déficits como fluxo com custo alto, replicando a função objetivo com o parâmetro $\lambda$ (ver modelagem matemática §1.5.5).

### 4.3 Estrutura de arquivos

```
/apps/grafo_alg1/src/
|-- Grafo.java               # Estrutura do grafo bipartido e grafo residual
|-- No.java                  # Vértice com oferta/demanda e prioridade
|-- Aresta.java              # Aresta com custo, capacidade e fluxo
|-- SSP.java                 # Implementação do Successive Shortest Paths (inclui Dijkstra com potenciais de Johnson)
|-- ConstrutorGrafo.java     # Leitura dos dados e construção do grafo (inclui cálculo de distância via Haversine e normalização min-max)
|-- ResultadoAlocacao.java   # Estrutura de saída com fluxos e déficits por recurso
```


## 5. Testes e Resultados

&emsp;Esta seção será preenchida após a implementação do algoritmo e o recebimento dos dados do parceiro Suzano. Os resultados do SSP serão comparados com os do Network Simplex (algoritmo 2) para avaliação de precisão e consistência.


## 6. Referências

AHUJA, R. K.; MAGNANTI, T. L.; ORLIN, J. B. *Network Flows: Theory, Algorithms, and Applications*. Prentice Hall, 1993.

CORMEN, T. H. et al. *Introduction to Algorithms*. 3rd ed. MIT Press, 2009.