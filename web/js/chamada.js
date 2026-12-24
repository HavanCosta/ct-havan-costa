const hoje = new Date();
const dataTreino = hoje.toLocaleDateString("pt-BR");
const caixas = document.querySelectorAll("input[data-aluno-id]");

for (const caixa of caixas) {
    const idAluno = caixa.dataset.alunoId;
    const chave = `presenca:${dataTreino}:06h:${idAluno}`;

    caixa.checked = localStorage.getItem(chave) === "presente";

    caixa.addEventListener("change", function () {
     if (caixa.checked) {
        localStorage.setItem(chave, "presente");
     }   else {
        localStorage.removeItem(chave);
     }
    });
}

function contarPresencas(idAluno,inicio) {
    let total = 0;
    const dia = new Date(inicio);

    while (dia <= hoje) {
        const data = dia.toLocaleDateString("pt-BR");
        const chave = `presenca:${data}:06h:${idAluno}`;

        if (localStorage.getItem(chave) === "presente") {
            total++;
        }

        dia.setDate(dia.getDate() + 1);
    }

    return total;
}

const inicioMes = new Date(hoje.getFullYear(), hoje.getMonth(), 1);
const inicioSemana = new Date(hoje);
const diasDesdeSegunda = (hoje.getDay() + 6) % 7;
inicioSemana.setDate(hoje.getDate() - diasDesdeSegunda);

for (const caixa of caixas) {
    const resumo = document.createElement("small");
    caixa.closest("label").after(resumo);

    function atualizarResumo() {
        const id = caixa.dataset.alunoId;
        const semana = contarPresencas(id, inicioSemana);
        const mes = contarPresencas(id, inicioMes);

        resumo.textContent = `. Semana: ${semana} | Mês: ${mes}`;
    }

    atualizarResumo();
    caixa.addEventListener("change", atualizarResumo);
}


