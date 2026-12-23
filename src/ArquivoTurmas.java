import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

public class ArquivoTurmas {
    private final Path caminhoArquivo = Path.of("turmas.csv");

    private String montarDiasSemana(Turma turma) {
        StringJoiner dias = new StringJoiner(",");

        for (DayOfWeek dia : EnumSet.copyOf(turma.getDiasSemana())) {
            dias.add(dia.name());
        }
        return dias.toString();
    }

    public String montarLinha(Turma turma) {
        return turma.getCodigo() + ";" +
                turma.getNome() + ";" +
                turma.getCapacidade() + ";" +
                turma.isAtiva() + ";" +
                turma.getTipo().name() + ";" +
                turma.getHorarioInicio() + ";" +
                turma.getHorarioFim() + ";" +
                montarDiasSemana(turma) + ";" +
                turma.getLocal();
    }

    public void salvarTurmas(List<Turma> turmas) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(caminhoArquivo)) {
            for (Turma turma : turmas) {
                escritor.write(montarLinha(turma));
                escritor.newLine();
            }
        }
    }

    private Set<DayOfWeek> lerDiasSemana(String texto) {
        Set<DayOfWeek> dias = EnumSet.noneOf(DayOfWeek.class);

        for (String dia : texto.split(",")) {
            dias.add(DayOfWeek.valueOf(dia.trim()));
        }

        return dias;
    }

    private Turma lerLinha(String linha) {
        String[] dados = linha.split(";", -1);

        if (dados.length != 8 && dados.length != 9) {
            throw new IllegalArgumentException("Registro de turma inválido!");
        }

        return new Turma(
                dados[0].trim(),
                dados[1].trim(),
                Integer.parseInt(dados[2].trim()),
                Boolean.parseBoolean(dados[3].trim()),
                TipoTurma.valueOf(dados[4].trim()),
                LocalTime.parse(dados[5].trim()),
                LocalTime.parse(dados[6].trim()),
                lerDiasSemana(dados[7]),
                dados.length == 9 ? dados[8].trim() : "Praia da Costa"
        );
    }

    public List<Turma> carregarTurmas() throws IOException {
        List<Turma> turmas = new ArrayList<>();

        if (Files.notExists(caminhoArquivo)) {
            return turmas;
        }

        try (BufferedReader leitor = Files.newBufferedReader(caminhoArquivo)) {
            String linha;

            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }

                Turma turma = lerLinha(linha);
                turmas.add(turma);
            }
        }

        return turmas;
    }
}
