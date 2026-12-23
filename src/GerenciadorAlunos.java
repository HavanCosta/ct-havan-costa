import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class GerenciadorAlunos {
    private final List<Aluno> alunos = new ArrayList<>();
    private final ArquivoAlunos arquivo = new ArquivoAlunos();
    private int proximoId = 1;

    public int gerarProximoId() {
        return proximoId++;
    }

    public void cadastrarAluno(Aluno aluno) {
        if (buscarAlunoPorNome(aluno.getNome()) != null) {
            throw new IllegalArgumentException("Aluno já cadastrado!");
        }
        alunos.add(aluno);
    }

    public boolean editarAluno(String nomeBusca, int novaIdade, double novaMensalidade) {
        Aluno aluno = buscarAlunoPorNome(nomeBusca);

        if (aluno == null) {
            return false;
        }

        aluno.setIdade(novaIdade);
        aluno.setMensalidade(novaMensalidade);

        return true;
    }

    public List<Aluno> listarAlunos() {
        return new ArrayList<>(alunos);
    }

    public Aluno buscarAlunoPorNome(String nomeBusca) {
        String nomeNormalizado = Normalizer.normalize(
                nomeBusca.trim(), Normalizer.Form.NFD
        ).replaceAll("\\p{M}", "");

        for (Aluno aluno : alunos) {
            String nomeAluno = Normalizer.normalize(
                    aluno.getNome().trim(), Normalizer.Form.NFD
            ).replaceAll("\\p{M}", "");

            if (nomeAluno.equalsIgnoreCase(nomeNormalizado)) {
                return aluno;
            }
        }
        return null;
    }

    public double calcularFaturamento() {
        double total = 0;
        for (Aluno aluno : alunos) {
            if (aluno.isAtivo()) {
                total += aluno.getMensalidade();
            }
        }
        return total;
    }

    public int contarAlunosAtivos() {
        int quantidade = 0;

        for (Aluno aluno : alunos) {
            if (aluno.isAtivo()) {
                quantidade++;
            }
        }

        return quantidade;
    }

    public int contarAlunosAtivosPorTurma(String codigoTurma) {
        return buscarAlunosAtivosPorTurma(codigoTurma).size();
    }

    public List<Aluno> buscarAlunosAtivosPorTurma(String codigoTurma) {
        List<Aluno> encontrados = new ArrayList<>();

        for (Aluno aluno : alunos) {
            if (aluno.isAtivo() && codigoTurma.equals(aluno.getCodigoTurma())) {
                encontrados.add(aluno);
            }
        }
        return encontrados;
    }

    public int contarAlunosInativos() {
        int total = 0;

        for (Aluno aluno : alunos) {
            if (!aluno.isAtivo()) {
                total++;
            }
        }
        return total;
    }

    public int contarAlunosIsentos() {
        int total = 0;

        for (Aluno aluno : alunos) {
            if (aluno.isIsento()) {
                total++;
            }
        }
        return total;
    }

    public double calcularMediaMensalidades() {
        double total = 0;
        int quantidade = 0;

        for (Aluno aluno : alunos) {
            if (aluno.isAtivo() && !aluno.isIsento()) {
                total += aluno.getMensalidade();
                quantidade++;
            }
        }
        if (quantidade == 0) {
            return 0;
        }
        return total / quantidade;
    }

    public double encontrarMaiorMensalidade() {
        double maiorValor = 0;
        for (Aluno aluno : alunos) {
            if (aluno.isAtivo() && aluno.getMensalidade() > maiorValor) {
                maiorValor = aluno.getMensalidade();
            }
        }
        return maiorValor;
    }

    public List<Aluno> listarAlunosComMaiorMensalidade() {
        double maiorValor = encontrarMaiorMensalidade();
        List<Aluno> resultado = new ArrayList<>();
        for (Aluno aluno : alunos) {
            if (aluno.isAtivo() && aluno.getMensalidade() == maiorValor) {
                resultado.add(aluno);
            }
        }
        return resultado;
    }

    public List<Aluno> buscarAlunosPorMensalidade(double valor) {
        List<Aluno> resultado = new ArrayList<>();
        for (Aluno aluno : alunos) {
            if (aluno.getMensalidade() == valor) {
                resultado.add(aluno);
            }
        }
        return resultado;
    }

    public void salvarAlunos() throws IOException {
        arquivo.salvarAlunos(alunos);
    }

    public void carregarAlunos() throws IOException {
        alunos.clear();

        alunos.addAll(arquivo.carregarAlunos());

        proximoId = 1;

        for (Aluno aluno : alunos) {
            proximoId = Math.max(proximoId, aluno.getID() + 1);
        }
    }
}

