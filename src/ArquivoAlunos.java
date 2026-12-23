import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.text.Normalizer;

public class ArquivoAlunos {
    private final Path caminhoArquivo = Path.of("alunos.csv");

    public void salvarAlunos(List<Aluno> alunos) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(caminhoArquivo)) {
            for (Aluno aluno : alunos) {
                escritor.write(
                        aluno.getID() + ";" +
                                aluno.getNome() + ";" +
                                aluno.getIdade() + ";" +
                                aluno.getMensalidade() + ";" +
                                aluno.isAtivo() + ";" +
                                (aluno.getCodigoTurma() == null ? "" : aluno.getCodigoTurma())
                );
                escritor.newLine();
            }
        }
    }

    public List<Aluno> carregarAlunos() throws IOException {
        List<Aluno> alunosCarregados = new ArrayList<>();
        int proximoId = 1;
        if (!Files.exists(caminhoArquivo)) {
            return alunosCarregados;
        }

        try (BufferedReader leitor = Files.newBufferedReader(caminhoArquivo)){
                String linha;

                while ((linha = leitor.readLine()) != null) {
                    String[] dados = linha.split(";", -1);

                    if (dados.length < 4 || dados.length > 6) {
                        IO.println("Registro ignorado: quantidade de campos inválida.");
                        continue;
                    }

                    try {
                        int id;
                        String nome;
                        int idade;
                        double mensalidade;
                        String situacao;

                        if (dados.length == 4) {
                            id = proximoId++;
                            nome = dados[0].trim();
                            idade = Integer.parseInt(dados[1].trim());
                            mensalidade = Double.parseDouble(dados[2].trim());
                            situacao = dados[3].trim();
                        } else {
                            id = Integer.parseInt(dados[0].trim());
                            nome = dados[1].trim();
                            idade = Integer.parseInt(dados[2].trim());
                            mensalidade = Double.parseDouble(dados[3].trim());
                            situacao = dados[4].trim();

                            proximoId = Math.max(proximoId, id + 1);
                        }

                        if (!situacao.equalsIgnoreCase("true") && !situacao.equalsIgnoreCase("false")){
                            IO.println("Registro ignorado: situação inválida.");
                            continue;
                        }

                        boolean ativo = Boolean.parseBoolean(situacao);

                        String nomeNormalizado = Normalizer.normalize(nome.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");

                        boolean duplicado = false;

                        for (Aluno existente : alunosCarregados) {
                            String nomeExistente = Normalizer.normalize(existente.getNome().trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
                            if (nomeExistente.equalsIgnoreCase(nomeNormalizado)) {
                                duplicado = true;
                                break;
                            }
                        }

                        if (duplicado) {
                            IO.println("Registro ignorado: aluno já cadastrado - " + nome);
                            continue;
                        }

                        Aluno aluno = new Aluno(id, nome, idade, mensalidade, ativo);
                        if (dados.length == 6 && !dados[5].isBlank()) {
                            aluno.setCodigoTurma(dados[5].trim());
                        }
                        alunosCarregados.add(aluno);

                        } catch (IllegalArgumentException e) {
                        IO.println("Registro ignorado: dados inválidos na linha.");
                    }
                }
        return alunosCarregados;
        }
    }
}
