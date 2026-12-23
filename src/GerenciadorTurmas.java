import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

public class GerenciadorTurmas {
    private final List<Turma> turmas = new ArrayList<>();

    public void cadastrarTurma(Turma turma) {
        turmas.add(turma);
    }

    public List<Turma> listarTurmas() {
        return new ArrayList<>(turmas);
    }

    public List<Turma> buscarTurmasPorDia(DayOfWeek dia) {
        List<Turma> encontradas = new ArrayList<>();

        for (Turma turma : turmas) {
            if (turma.temAulaNoDia(dia)) {
                encontradas.add(turma);
            }
        }
        return encontradas;
    }
}
