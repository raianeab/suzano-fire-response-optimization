/**
 * Realiza o cadastro de um novo usuário no banco de dados.
 * A função captura os dados do formulário, envia para o Supabase
 * e trata possíveis erros da operação.
 *
 * @async
 * @function cadastrar
 * @param {Event} event - Evento de submissão do formulário.
 * @returns {Promise<void>} Não retorna valor. Apenas executa o cadastro.
 * @throws {Error} Exibe erro no console caso a inserção no banco falhe.
 */
async function cadastrar(event) {

    // Impede o comportamento padrão do formulário (recarregar a página)
    event.preventDefault();

    // Captura os valores digitados pelo usuário no formulário
    const nome = document.getElementById("nome").value;
    const email = document.getElementById("email").value;
    const senha = document.getElementById("senha").value;
    const tipo = document.getElementById("tipoUsuario").value;

    // Envia os dados para a tabela "usuarios" no Supabase
    const { data, error } = await supabaseClient
        .from("usuarios")
        .insert([
            {
                nome: nome,
                email: email,
                senha: senha,
                tipo_usuario: tipo
            }
        ]);

    // Verifica se ocorreu erro durante a inserção
    if (error) {
        alert("Erro ao cadastrar");
        console.error(error);
        return;
    }

    // Caso o cadastro seja realizado com sucesso
    alert("Cadastro realizado!");

    // Redireciona o usuário para a tela de login
    navigateTo("login");
}


/**
 * Realiza o login do usuário no sistema.
 * A função verifica se o email e senha existem na tabela de usuários
 * e armazena o tipo de usuário no localStorage.
 *
 * @async
 * @function login
 * @param {Event} event - Evento de submissão do formulário.
 * @returns {Promise<void>} Não retorna valor. Apenas executa o processo de login.
 */
async function login(event) {

    // Impede o comportamento padrão do formulário
    event.preventDefault();

    // Captura os dados informados pelo usuário
    const email = document.getElementById("email").value;
    const senha = document.getElementById("senha").value;

    // Busca no banco um usuário com o email e senha informados
    const { data, error } = await supabaseClient
        .from("usuarios")
        .select("*")
        .eq("email", email)
        .eq("senha", senha)
        .single();

    // Caso não encontre usuário ou ocorra erro
    if (error || !data) {
        alert("Usuário ou senha inválidos");
        return;
    }

    // Armazena o tipo de usuário no armazenamento local do navegador
    localStorage.setItem("tipoUsuario", data.tipo_usuario);

    // Recarrega a página para atualizar a interface do sistema
    window.location.reload();
}


/**
 * Realiza o logout do usuário removendo seus dados do armazenamento local.
 * Após remover as informações, a página é recarregada para atualizar o estado da aplicação.
 *
 * @function sair
 * @returns {void} Não retorna valor.
 */
function sair() {

    // Remove o tipo de usuário salvo no localStorage
    localStorage.removeItem("tipoUsuario");

    // Recarrega a página para refletir o logout
    location.reload();

}
