import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

public class TesteTurma {
    public static void main(String[] args) throws IOException {

        Turma turma = new Turma(
                "seg-qua-06h",
                "Futevôlei coletivo",
                8,
                true,
                TipoTurma.COLETIVA,
                LocalTime.of(6, 0),
                LocalTime.of(7, 0),
                Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)
        );

        IO.println(turma.temAulaNoDia(DayOfWeek.MONDAY));
        IO.println(turma.temAulaNoDia(DayOfWeek.TUESDAY));
        IO.println(turma.temAulaNoDia(DayOfWeek.WEDNESDAY));

        DayOfWeek hoje = LocalDate.now().getDayOfWeek();

        IO.println("Hoje é: " + hoje);
        IO.println("Tem aula hoje? " + turma.temAulaNoDia(hoje));

        GerenciadorTurmas gerenciador = new GerenciadorTurmas();

        gerenciador.cadastrarTurma(turma);

        Turma turma2 = new Turma(
                "ter-qui-07h",
                "Futevôlei coletivo",
                8,
                true,
                TipoTurma.COLETIVA,
                LocalTime.of(7, 0),
                LocalTime.of(8, 0),
                Set.of(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY)
        );

        gerenciador.cadastrarTurma(turma2);

        IO.println("Total de turmas: " + gerenciador.listarTurmas().size());

        IO.println("Turmas de hoje: " +
                gerenciador.buscarTurmasPorDia(hoje).size());

        IO.println("Turmas de sexta: " +
                gerenciador.buscarTurmasPorDia(DayOfWeek.FRIDAY).size());

        ArquivoTurmas arquivo = new ArquivoTurmas();

        arquivo.salvarTurmas(gerenciador.listarTurmas());

        IO.println("Turmas salvas com sucesso!");
    }

}