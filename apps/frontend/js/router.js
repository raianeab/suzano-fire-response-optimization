// Sistema de Rotas Simples
const routes = {
    '': 'dashboard',
    'dashboard': 'dashboard',
    'historico': 'historico',
    'rastreadores': 'rastreadores',
    'ocorrencia': 'ocorrencia',
    'unidade-produtiva': 'unidade-produtiva',
    'sobre': 'sobre'
};

async function loadPage(pageRoute) {
    const pageName = routes[pageRoute] || 'dashboard';
    const mainContent = document.getElementById('main-content');
    
    try {
        const response = await fetch(`./pages/${pageName}.html`);
        if (!response.ok) throw new Error('Página não encontrada');
        const content = await response.text();
        mainContent.innerHTML = content;
        
        // Executar scripts da página se houver
        const scripts = mainContent.querySelectorAll('script');
        scripts.forEach(script => {
            eval(script.textContent);
        });
    } catch (error) {
        mainContent.innerHTML = `<div style="padding: 20px; color: red;">Erro ao carregar página: ${error.message}</div>`;
    }
}

// Função para inicializar router e listeners
function initializeRouter() {
    // Carregar dashboard por padrão
    loadPage('dashboard');
    
    // Listener para clicks no menu
    document.querySelectorAll('.nav-item').forEach(item => {
        item.addEventListener('click', (e) => {
            const pageRoute = e.target.dataset.route;
            if (pageRoute) {
                // Remover active de todos
                document.querySelectorAll('.nav-item').forEach(i => i.classList.remove('active'));
                // Adicionar active ao clicado
                e.target.classList.add('active');
                // Carregar página
                loadPage(pageRoute);
            }
        });
    });
}

// Exportar função para ser chamada quando componentes estiverem carregados
window.initializeRouter = initializeRouter;
