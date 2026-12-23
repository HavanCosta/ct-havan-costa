async function mostrarTotalAlunos() {
    const campo = document.getElementById("total-alunos");
    try {
        const resposta = await fetch("/api/alunos/total");
        if (!resposta.ok) {
            throw new Error("Falha ao consultar o cadastro");
        }

        campo.textContent = await resposta.text();
    } catch {
        campo.textContent = "Indisponível";
    }
}

mostrarTotalAlunos();

const formulario = document.getElementById("form-cadastro");

formulario.addEventListener("submit", async function (evento) {
    evento.preventDefault();

    const dados = new FormData(formulario);

    const nome = dados.get("nome");
    const idade = dados.get("idade");
    const mensalidade = dados.get("mensalidade");
    const turma = dados.get("turma");

    const resposta = await fetch("/api/alunos/cadastrar", {
        method: "POST",
        body: new URLSearchParams(dados)
    });

    if (resposta.ok) {
        formulario.reset();
        await mostrarTotalAlunos();
        await listarAlunos();
        alert("Aluno cadastrado com sucesso!");        
    } else {
        alert("Não foi possível cadastrar o aluno.");
    }
});

async function listarAlunos() {
    const tabela = document.getElementById("lista-alunos");
    const turmas = document.getElementById("turma-aluno");

    try {
        const resposta = await fetch("/api/alunos/listar");
        if (!resposta.ok) {
            throw new Error("Erro ao consultar os alunos");
        }

        const texto = await resposta.text();
        tabela.replaceChildren();

        for (const linha of texto.split("\n")) {
            if (!linha.trim()) continue;

            const [id, nome, mensalidade, ativo, turma] = linha.split(";");
            const opcao = Array.from(turmas.options).find(item => item.value === turma);

            const registro = tabela.insertRow();
            registro.dataset.alunoId = id;
            registro.insertCell().textContent = nome;
            registro.insertCell().textContent = Number(mensalidade).toLocaleString("pt-BR", {
                style: "currency",
                currency: "BRL"
            });
            registro.insertCell().textContent = turma ? (opcao?.textContent ?? turma) : "Sem turma";
            registro.insertCell().textContent = ativo === "true" ? "Ativo" : "Inativo";
        }
    } catch {
        tabela.replaceChildren();
        const aviso = tabela.insertRow().insertCell();
        aviso.colSpan = 4;
        aviso.textContent = "Não foi possível carregar os alunos.";
    }
}

listarAlunos();