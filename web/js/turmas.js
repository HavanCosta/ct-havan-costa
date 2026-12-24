async function listarTurmas() {
  try {
    const resposta = await fetch("/api/turmas/listar");

    if (!resposta.ok) {
      throw new Error("Erro ao consultar as turmas");
    }

    const texto = await resposta.text();

    const lista = document.getElementById("lista-turmas");
    const modelo = document.getElementById("modelo-turma");

    lista.replaceChildren();

    for (const linha of texto.split("\n")) {
      if (!linha.trim()) continue;

      const [
        codigo,
        nome,
        capacidade,
        ativa,
        tipo,
        inicio,
        fim,
        dias,
        local,
        matriculados,
      ] = linha.split(";");

      const cartao = modelo.content.cloneNode(true);

      cartao.querySelector(".cartao-turma").dataset.codigo = codigo;

      cartao.querySelector("h2").textContent = `${inicio} - ${fim}`;

      cartao.querySelector(".tipo-turma").textContent =
        tipo === "COLETIVA" ? "Coletiva" : "Personal";

      cartao.querySelector(".status-turma").textContent =
        ativa === "true" ? "Ativa" : "Inativa";

      cartao.querySelector(".dias-turma").textContent = formatarDias(dias);
      cartao.querySelector(".local-turma").textContent = local;

      const totalAlunos = Number(matriculados);
      const limite = Number(capacidade);
      const vagas = limite - totalAlunos;

      cartao.querySelector(".ocupacao-turma").textContent =
        `${totalAlunos} de ${limite} alunos`;

      const barra = cartao.querySelector(".barra-ocupacao");

      barra.max = limite;
      barra.value = totalAlunos;

      const ocupacao = (totalAlunos / limite) * 100;
      const porcentagem = Math.round(ocupacao);

      const percentual = cartao.querySelector(".porcentagem-turma");
      const aviso = cartao.querySelector(".vagas-turma");
      const artigo = cartao.querySelector(".cartao-turma");

      percentual.textContent = `${porcentagem}%`;

      if (vagas <= 0) {
        artigo.classList.add("lotada");
        aviso.textContent = "Turma lotada";
      } else {
        if (ocupacao >= 75) {
          artigo.classList.add("quase-lotada");
        }

        aviso.textContent =
          vagas === 1 ? "1 vaga disponível" : `${vagas} vagas disponíveis`;
      }

      const botaoVerAlunos = cartao.querySelector(".btn-ver-alunos");

      botaoVerAlunos.addEventListener("click", function () {
        document.getElementById("titulo-modal").textContent = nome;

        document.getElementById("informacoes-turma").textContent =
          `${formatarDias(dias)} • ${inicio} às ${fim}`;

        modalAlunos.showModal();
        mostrarAlunosDaTurma(codigo);
      });

      lista.appendChild(cartao);
    }
  } catch (erro) {
    console.error("Erro ao carregar as turmas:", erro);
  }
}

const modalAlunos = document.getElementById("modal-alunos");
const fecharModal = document.getElementById("fechar-modal");

fecharModal.addEventListener("click", function () {
  modalAlunos.close();
});

const nomesDias = {
  MONDAY: "segunda",
  TUESDAY: "terça",
  WEDNESDAY: "quarta",
  THURSDAY: "quinta",
  FRIDAY: "sexta",
  SATURDAY: "sábado",
  SUNDAY: "domingo",
};

function formatarDias(dias) {
  const listaDias = dias.split(",").map((dia) => nomesDias[dia.trim()]);

  const texto = new Intl.ListFormat("pt-BR").format(listaDias);

  return texto.charAt(0).toUpperCase() + texto.slice(1);
}

async function mostrarAlunosDaTurma(codigo) {
  const lista = document.getElementById("alunos-da-turma");
  const conteudo = document.createElement("div");

  lista.replaceChildren(conteudo);
  conteudo.textContent = "Carregando alunos...";

  try {
    const resposta = await fetch(
      `/api/turmas/alunos/${encodeURIComponent(codigo)}`,
    );

    if (!resposta.ok) {
      throw new Error("Erro ao consultar alunos");
    }

    const texto = await resposta.text();

    if (!texto.trim()) {
      conteudo.textContent = "Nenhum aluno matriculado.";
      return;
    }

    conteudo.replaceChildren();

    for (const linha of texto.split("\n")) {
      if (!linha.trim()) continue;

      const [id, nome] = linha.split(";");

      const aluno = document.createElement("div");
      aluno.className = "aluno-modal";
      aluno.dataset.alunoId = id;

      const avatar = document.createElement("div");
      avatar.className = "avatar-aluno";

      const partesNome = nome.trim().split(/\s+/);

      const iniciais =
        partesNome.length > 1
          ? partesNome[0][0] + partesNome[partesNome.length - 1][0]
          : partesNome[0][0];

      avatar.textContent = iniciais.toUpperCase();

      const nomeAluno = document.createElement("span");
      nomeAluno.textContent = nome;

      aluno.appendChild(avatar);
      aluno.appendChild(nomeAluno);

      conteudo.appendChild(aluno);
    }

    const quantidade = conteudo.children.length;

    const resumo = document.createElement("p");
    resumo.className = "resumo-matriculados";

    resumo.textContent =
      quantidade === 1
        ? "1 aluno matriculado"
        : `${quantidade} alunos matriculados`;

    conteudo.prepend(resumo);
  } catch (erro) {
    conteudo.textContent = "Erro ao carregar os alunos.";
    console.error(erro);
  }
}

const modalNovaTurma = document.getElementById("modal-nova-turma");
const botaolNovaTurma = document.getElementById("btn-nova-turma");
const fecharNovaTurma = document.getElementById("fechar-nova-turma");

botaolNovaTurma.addEventListener("click", function () {
  modalNovaTurma.showModal();
});

fecharNovaTurma.addEventListener("click", function () {
  modalNovaTurma.close();
});

const formularioTurma = document.getElementById("form-nova-turma");
const cancelarTurma = document.getElementById("cancelar-turma");

cancelarTurma.addEventListener("click", function () {
  formularioTurma.reset();
  modalNovaTurma.close();
});

const inicioTurma = document.getElementById("inicio-turma");
const fimTurma = document.getElementById("fim-turma");

inicioTurma.addEventListener("change", function () {
  if (!inicioTurma.value) return;

  const [hora, minuto] = inicioTurma.value.split(":");

  const horaFinal = Number(hora) + 1;

  if (horaFinal >= 24) {
    fimTurma.value = "";
    return;
  }

  fimTurma.value = `${String(horaFinal).padStart(2, "0")}:${minuto}`;
});

function validarHorarios() {
  if (
    inicioTurma.value &&
    fimTurma.value &&
    fimTurma.value <= inicioTurma.value
  ) {
    fimTurma.setCustomValidity(
      "O horário de término deve ser posterior ao início.",
    );
  } else {
    fimTurma.setCustomValidity("");
  }
}

inicioTurma.addEventListener("change", validarHorarios);
fimTurma.addEventListener("change", validarHorarios);

const diasTurma = document.querySelectorAll(
  '#form-nova-turma input[name="dias"]',
);

function validarDias() {
  const selecionado = document.querySelector(
    '#form-nova-turma input[name="dias"]:checked',
  );

  if (!selecionado) {
    diasTurma[0].setCustomValidity("Selecione pelo menos um dia da semana.");
  } else {
    diasTurma[0].setCustomValidity("");
  }
}

for (const dia of diasTurma) {
  dia.addEventListener("change", validarDias);
}

validarDias();

listarTurmas();

const salvarTurma = document.getElementById("salvar-turma");

formularioTurma.addEventListener("submit", async function (evento) {
  evento.preventDefault();

  validarDias();
  validarHorarios();

  if (!formularioTurma.reportValidity()) return;

  const dados = new FormData(formularioTurma);

  dados.set("dias", dados.getAll("dias").join(","));

  salvarTurma.disabled = true;

  try {
    const resposta = await fetch("/api/turmas/cadastrar", {
      method: "POST",
      body: new URLSearchParams(dados),
    });

    if (!resposta.ok) {
      alert("Não foi possível cadastrar a turma.");
      return;
    }

    formularioTurma.reset();
    validarDias();
    validarHorarios();

    modalNovaTurma.close();

    await listarTurmas();
    await mostrarTurmasHoje();

    alert("Turma cadastrada com sucesso!");
  } catch (erro) {
    console.error("Erro ao cadastrar turma:", erro);
    alert("Erro ao comunicar com o servidor.");
  } finally {
    salvarTurma.disabled = false;
  }
});
