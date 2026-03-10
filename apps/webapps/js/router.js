// Sistema de Rotas Simples
const routes = {

    'login': 'login',
    'cadastro': 'cadastro',
    '': 'dashboard',
    'dashboard': 'dashboard',
    'historico': 'historico',
    'rastreadores': 'rastreadores',
    'ocorrencia': 'ocorrencia',
    'unidade-produtiva': 'unidade-produtiva',
    'sobre': 'sobre'
};

// verifica tipo de usuário
function getUserType() {
    return localStorage.getItem("tipoUsuario") || "operador";
}

// rotas permitidas para gestor
const gestorAllowedRoutes = [
    "dashboard",
    "historico",
    "sobre"
];

// resolve qual página carregar dependendo do usuário
function resolvePage(pageName) {

    const userType = getUserType();

    if (userType === "gestor") {

        if (pageName === "dashboard") return "dashboard-gestor";
        if (pageName === "historico") return "historico-gestor";
        if (pageName === "sobre") return "sobre-gestor";

    }

    return pageName;
}

async function loadPage(pageRoute) {

    const userType = getUserType();

    // BLOQUEIO DE ROTAS PARA GESTOR
    if (userType === "gestor" && !gestorAllowedRoutes.includes(pageRoute)) {
        pageRoute = "dashboard";
    }

    const basePage = routes[pageRoute] || 'dashboard';
    const pageName = resolvePage(basePage);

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

        mainContent.innerHTML =
        `<div style="padding:20px;color:red;">
        Erro ao carregar página: ${error.message}
        </div>`;

    }
}

function setActiveNav(routeKey) {

    const userType = getUserType();

    document.querySelectorAll('.nav-item').forEach(item => {

        const route = item.dataset.route;

        // esconder itens proibidos do gestor
        if (userType === "gestor" && !gestorAllowedRoutes.includes(route)) {
            item.style.display = "none";
        }

        item.classList.toggle('active', route === routeKey);

    });

}

function navigateTo(routeKey) {

    const resolved = routes[routeKey] ? routeKey : 'dashboard';

    setActiveNav(resolved);

    loadPage(resolved);

    window.location.hash = resolved === 'dashboard'
        ? ''
        : `#${resolved}`;
}

function checkAuth() {

    const userType = localStorage.getItem("tipoUsuario");

    if (!userType) {

        window.location.hash = "login";
        return false;

    }

    return true;
}


// Função para inicializar router e listeners
function initializeRouter() {
    if (!checkAuth()) return;

    document.querySelectorAll('.nav-item').forEach(item => {

        item.addEventListener('click', (e) => {

            const pageRoute = e.currentTarget.dataset.route;

            if (pageRoute) navigateTo(pageRoute);

        });

    });

    // Rota inicial
    const initial =
        (window.location.hash || '').replace('#', '') || 'dashboard';

    navigateTo(initial);

}

// Exportar função
window.initializeRouter = initializeRouter;