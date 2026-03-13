async function cadastrar(event){

    event.preventDefault();

    const nome = document.getElementById("nome").value;
    const email = document.getElementById("email").value;
    const senha = document.getElementById("senha").value;
    const tipo = document.getElementById("tipoUsuario").value;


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

    if(error){
        alert("Erro ao cadastrar");
        console.log(error);
        return;
    }

    alert("Cadastro realizado!");
    navigateTo("login");
}
async function login(event){

    event.preventDefault();

    const email = document.getElementById("email").value;
    const senha = document.getElementById("senha").value;

    const { data, error } = await supabaseClient
        .from("usuarios")
        .select("*")
        .eq("email", email)
        .eq("senha", senha)
        .single();

    if(error || !data){
        alert("Usuário ou senha inválidos");
        return;
    }

    // salva tipo
    localStorage.setItem("tipoUsuario", data.tipo_usuario);

    // reinicia aplicação
    window.location.reload();

}

function sair(){

    localStorage.removeItem("tipoUsuario");

    location.reload();

}

