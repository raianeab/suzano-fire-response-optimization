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

function getUserType(){
    return localStorage.getItem("tipoUsuario");
}

const gestorAllowedRoutes = [
    "dashboard",
    "historico",
    "sobre"
];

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

        const response = await fetch(`./pages/${pageName}.html`);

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

function navigateTo(routeKey){

    const resolved = routes[routeKey] ? routeKey : 'login';

    setActiveNav(resolved);

    loadPage(resolved);

    window.location.hash = resolved === 'dashboard'
        ? ''
        : `#${resolved}`;

}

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