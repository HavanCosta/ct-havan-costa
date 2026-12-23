import java.io.IOException;
import java.util.List;

public class TesteLeituraTurmas {
    public static void main(String[] args) throws IOException {

        ArquivoTurmas arquivo = new ArquivoTurmas();

        List<Turma> turmas = arquivo.carregarTurmas();

        IO.println("Turmas recuperadas: " + turmas.size());

        for (Turma turma : turmas) {
            IO.println(turma.getCodigo() + " - " +
                    turma.getNome() + " - " +
                    turma.getHorarioInicio() + " às " +
                    turma.getHorarioFim());
        }
    }
}