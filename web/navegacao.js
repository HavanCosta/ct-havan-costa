const links = document.querySelectorAll(".menu a");
const telas = document.querySelectorAll(".tela");

function mostrarTela() {
    const destino = window.location.hash.substring(1);
    const telaAtual = document.getElementById(destino);

    if (!telaAtual || !telaAtual.classList.contains("tela")) {
        window.location.hash = "inicio";
        return;
    }

    for (const tela of telas) {
        tela.hidden = tela.id !== destino;
    }

    for (const link of links) {
        link.classList.toggle("ativo", link.hash === "#" + destino);
    }
}

window.addEventListener("hashchange", mostrarTela);

mostrarTela();