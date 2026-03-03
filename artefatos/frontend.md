# Frontend - Prevenção de Incêndios Florestais

## 📁 Estrutura do Projeto

```
frontend/
├── index.html                 # Ponto de entrada único da aplicação
├── assets/
│   ├── css/
│   │   ├── main.css          # Estilos globais e variáveis CSS
│   │   ├── components.css    # Estilos dos componentes (sidebar, header)
│   │   └── pages.css         # Estilos específicos das páginas (widgets, charts)
│   └── images/
│       ├── logo-apagrafo.png
│       ├── Table-View.svg
│       └── Doughnut-Chart.svg
├── components/
│   ├── sidebar.html          # Componente de navegação lateral
│   └── header.html           # Componente do cabeçalho
├── pages/
│   ├── dashboard.html        # Página principal com dashboard widgets
│   ├── historico.html        # Histórico de ocorrências
│   ├── rastreadores.html     # Página de rastreadores
│   ├── ocorrencia.html       # Página de ocorrências
│   ├── unidade-produtiva.html # Página de unidades produtivas
│   └── sobre.html            # Página sobre a aplicação
└── js/
    └── router.js             # Sistema de roteamento (Single Page Application)
```

## 🚀 Como Funciona

A aplicação é uma Single Page Application (SPA) que usa JavaScript vanilla com um sistema de roteamento simples:

### Fluxo de Carregamento

1. **index.html** é carregado no navegador
2. Um script no index.html carrega dinamicamente os componentes:
   - `components/sidebar.html` → injetado em `#sidebar-container`
   - `components/header.html` → injetado em `#header-container`
3. Depois que os componentes são carregados, `router.js` é inicializado
4. O router carrega a página padrão (`dashboard.html`) em `#main-content`
5. Cliques nos itens de navegação (.nav-item) disparam a troca de página

### Sistema de Roteamento (router.js)

O arquivo `js/router.js` define:
- **Tabela de rotas**: Mapeia URL segments para arquivos de página
- **loadPage()**: Função assíncrona que carrega o HTML da página e injeta no DOM
- **Listeners**: Detecta cliques em `.nav-item` e carrega a página correspondente

```javascript
const routes = {
    '': 'dashboard',
    'dashboard': 'dashboard',
    'historico': 'historico',
    'rastreadores': 'rastreadores',
    'ocorrencia': 'ocorrencia',
    'unidade-produtiva': 'unidade-produtiva',
    'sobre': 'sobre'
};
```

## 🎨 Organização de CSS

### main.css
- Variáveis CSS (cores, tipografia, espaçamento)
- Estilos base do body/html
- Layout principal do app-container e main-wrapper

### components.css
- Sidebar (navegação lateral)
- Header (cabeçalho)
- Buttons (botões)
- Estilos de interação (hover, active)

### pages.css
- Dashboard widgets
- Mapas
- Charts (donut, bar)
- Tables
- Cores de status

## 🔄 Transição de Arquivos

### Arquivos Removidos (em processo)
- ❌ `dashboard.html` (antigo - na raiz)
- ❌ `hist-ocorrencias-operador.html`
- ❌ `dashboard-operador.html`

### Arquivos Preservados
- ✅ `dashboard.css` → Reorganizado em `assets/css/`
- ✅ `hist-ocorrencias.css` → Integrado em `assets/css/`

## 📱 Recursos

- **Menu Responsivo**: Sidebar com item ativo destacado
- **Componentes Reutilizáveis**: HTML sem duplicação
- **Roteamento Dinâmico**: Mudança de páginas sem recarregar
- **Widgets Dashboard**: Mapas, tabelas, gráficos donuts, gráficos de barras
- **Design Consistente**: Paleta de cores Apagrafo definida em variáveis CSS

## 🔧 Desenvolvimento

Para estender a aplicação:

1. **Adicionar nova página**: 
   - Criar `pages/nova-pagina.html`
   - Adicionar rota em `js/router.js`
   - Adicionar item de menu em `components/sidebar.html`

2. **Adicionar novo componente**:
   - Criar arquivo em `components/`
   - Carregar dinamicamente em `index.html`

3. **Estilos**:
   - Estilos globais → `assets/css/main.css`
   - Estilos de componentes → `assets/css/components.css`
   - Estilos de página → `assets/css/pages.css`

## 🎯 Status

✅ Refactoring completo da estrutura
✅ Migração de HTML duplicado para componentes
✅ Sistema de roteamento implementado
✅ CSS reorganizado e centralizado
⏳ Testes e refinamentos

---

**Versão**: 1.0.0  
**Data**: Fevereiro 2026
