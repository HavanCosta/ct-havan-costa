const dataAtual = document.getElementById("data-atual");

const opcoesData = {
    weekday: "long",
    day: "numeric",
    month: "long"
};

const dataFormatada = new Date().toLocaleDateString("pt-BR", opcoesData);

dataAtual.textContent = dataFormatada.charAt(0).toUpperCase() + dataFormatada.slice(1);

async function mostrarReceitaPrevista() {
    const campo = document.getElementById("receita-prevista");

    try {
        const resposta = await fetch("/api/financeiro/receita-prevista");

        if (!resposta.ok) {
            throw new Error("Erro ao consultar a receita");
        }

        const receita = Number(await resposta.text());

        campo.textContent = receita.toLocaleString("pt-BR", {
            style: "currency",
            currency: "BRL"
        });

    } catch {
        campo.textContent = "Indisponível";
    }
}

mostrarReceitaPrevista();

async function mostrarTurmasHoje() {
    const campo = document.getElementById("total-turmas");

    try {
        const resposta = await fetch("/api/turmas/hoje");

        if (!resposta.ok) {
            throw new Error("Erro ao consultar as turmas");
        }

        campo.textContent = await resposta.text();

    } catch {
        campo.textContent = "Indisponível";
    }
}

mostrarTurmasHoje();