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

/**
 * Retorna o tipo do usuário autenticado armazenado no localStorage.
 *
 * @returns {string|null} Tipo do usuário ("gestor", "operador") ou null se não autenticado.
 */
function getUserType(){
    return localStorage.getItem("tipoUsuario");
}

const gestorAllowedRoutes = [
    "dashboard",
    "historico",
    "sobre"
];

/**
 * Resolve o nome do arquivo de página HTML com base no tipo de usuário.
 * Gestores e operadores possuem versões diferentes de certas páginas.
 *
 * @param {string} pageName - Nome lógico da página (ex: "dashboard", "historico").
 * @returns {string} Nome do arquivo HTML correspondente ao usuário e página.
 */
function resolvePage(pageName){

    const userType = getUserType();

    if(userType === "gestor"){

        if(pageName === "dashboard") return "dashboard-gestor";
        if(pageName === "historico") return "historico-gestor";
        if(pageName === "sobre") return "sobre-gestor";

    }

    if(userType === "operador"){

        if(pageName === "dashboard") return "dashboard-operador";
        if(pageName === "historico") return "historico-operador";
        if(pageName === "rastreadores") return "rastreadores-operador";
        if(pageName === "ocorrencia") return "ocorrencia-operador";
        if(pageName === "sobre") return "sobre-operador";

    }

    return pageName;
}

/**
 * Verifica se o usuário está autenticado para acessar a rota solicitada.
 * Redireciona para login caso não esteja autenticado.
 *
 * @param {string} route - Chave da rota a ser verificada.
 * @returns {boolean} true se o acesso for permitido, false caso contrário.
 */
function checkAuth(route){

    const userType = getUserType();

    if(route === "login" || route === "cadastro"){
        return true;
    }

    if(!userType){

        navigateTo("login");
        return false;

    }

    return true;
}

/**
 * Carrega o conteúdo HTML de uma página e o injeta no elemento principal.
 * Verifica autenticação, aplica restrições de acesso por tipo de usuário,
 * executa scripts embutidos na página carregada e registra navegação interna.
 *
 * @param {string} pageRoute - Chave da rota a ser carregada.
 * @returns {Promise<void>}
 */
async function loadPage(pageRoute){

    if(!checkAuth(pageRoute)) return;

    const userType = getUserType();

    if(userType === "gestor" && !gestorAllowedRoutes.includes(pageRoute)){
        pageRoute = "dashboard";
    }

    const basePage = routes[pageRoute] || 'login';
    const pageName = resolvePage(basePage);

    const mainContent = document.getElementById('main-content');

    try{

        const response = await fetch(`./pages/${pageName}.html?v=${Date.now()}`);

        if(!response.ok) throw new Error('Página não encontrada');

        const content = await response.text();

        mainContent.innerHTML = content;

        const scripts = mainContent.querySelectorAll('script');

        scripts.forEach(script=>{
            eval(script.textContent);
        });

        mainContent.querySelectorAll('[data-route-link]').forEach(link=>{

            link.addEventListener('click', event=>{

                event.preventDefault();

                const targetRoute = event.currentTarget.getAttribute('data-route-link');

                if(targetRoute) navigateTo(targetRoute);

            });

        });

    }catch(error){

        mainContent.innerHTML =
        `<div style="padding:20px;color:red;">
        Erro ao carregar página: ${error.message}
        </div>`;

    }

}

/**
 * Atualiza o estado visual da navegação, marcando o item ativo
 * e ocultando rotas não acessíveis ao tipo de usuário atual.
 *
 * @param {string} routeKey - Chave da rota atualmente ativa.
 */
function setActiveNav(routeKey){

    const userType = getUserType();

    document.querySelectorAll('.nav-item').forEach(item=>{

        const route = item.dataset.route;

        if(userType === "gestor" && !gestorAllowedRoutes.includes(route)){
            item.style.display = "none";
        }

        item.classList.toggle('active', route === routeKey);

    });

}

/**
 * Navega para a rota especificada: atualiza o nav ativo, carrega a página
 * e atualiza o hash da URL sem recarregar a aplicação.
 *
 * @param {string} routeKey - Chave da rota de destino (deve existir no mapa {@code routes}).
 */
function navigateTo(routeKey){

    const resolved = routes[routeKey] ? routeKey : 'login';

    setActiveNav(resolved);

    loadPage(resolved);

    window.location.hash = resolved === 'dashboard'
        ? ''
        : `#${resolved}`;

}

/**
 * Inicializa o roteador: registra os listeners de clique na navegação,
 * determina a rota inicial com base no estado de autenticação e hash da URL,
 * e carrega a primeira página.
 */
function initializeRouter(){

    document.querySelectorAll('.nav-item').forEach(item=>{

        item.addEventListener('click', e=>{

            const pageRoute = e.currentTarget.dataset.route;

            if(pageRoute) navigateTo(pageRoute);

        });

    });

    const userType = getUserType();

    let initialRoute;

    if(!userType){
        initialRoute = "login";
    }else{
        initialRoute = (window.location.hash || '').replace('#','') || 'dashboard';
    }

    navigateTo(initialRoute);

}

window.initializeRouter = initializeRouter;