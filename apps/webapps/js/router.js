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

        // Ativar links internos de rota
        mainContent.querySelectorAll('[data-route-link]').forEach(link => {
            link.addEventListener('click', (event) => {
                event.preventDefault();
                const targetRoute = event.currentTarget.getAttribute('data-route-link');
                if (targetRoute) navigateTo(targetRoute);
            });
        });
    } catch (error) {
        mainContent.innerHTML = `<div style="padding: 20px; color: red;">Erro ao carregar página: ${error.message}</div>`;
    }
}

function setActiveNav(routeKey) {
    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.toggle('active', item.dataset.route === routeKey);
    });
}

function navigateTo(routeKey) {
    const resolved = routes[routeKey] ? routeKey : 'dashboard';
    setActiveNav(resolved);
    loadPage(resolved);
    window.location.hash = resolved === 'dashboard' ? '' : `#${resolved}`;
}

// Função para inicializar router e listeners
function initializeRouter() {
    document.querySelectorAll('.nav-item').forEach(item => {
        item.addEventListener('click', (e) => {
            const pageRoute = e.currentTarget.dataset.route;
            if (pageRoute) {
                navigateTo(pageRoute);
            }
        });
    });

    // Rota inicial (hash ou dashboard)
    const initial = (window.location.hash || '').replace('#', '') || 'dashboard';
    navigateTo(initial);
}

// Exportar função para ser chamada quando componentes estiverem carregados
window.initializeRouter = initializeRouter;
