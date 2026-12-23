import com.sun.net.httpserver.SimpleFileServer;

import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class ServidorCT {
    private static Map<String, String> lerFormulario(String dados) {
        Map<String, String> campos = new HashMap<>();

        for (String campo : dados.split("&")) {
            String[] partes = campo.split("=", 2);

            if (partes.length == 2) {
                String chave = URLDecoder.decode(
                        partes[0], StandardCharsets.UTF_8);

                String valor = URLDecoder.decode(
                        partes[1], StandardCharsets.UTF_8);

                campos.put(chave, valor);

            }
        }
        return campos;
    }

    public static void main(String[] args) {
        var endereco = new InetSocketAddress("127.0.0.1", 8080);
        var pastaweb = Path.of("web").toAbsolutePath();

        var servidor = SimpleFileServer.createFileServer(
                endereco, pastaweb, SimpleFileServer.OutputLevel.INFO
        );
        servidor.createContext("/api/alunos/total", troca -> {
            var gerenciador = new GerenciadorAlunos();
            gerenciador.carregarAlunos();

            int total = gerenciador.listarAlunos().size();
            byte[] resposta = Integer.toString(total).getBytes(java.nio.charset.StandardCharsets.UTF_8);

            troca.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            troca.sendResponseHeaders(200, resposta.length);

            try (var saida = troca.getResponseBody()) {
                saida.write(resposta);
            }
        });

        servidor.createContext("/api/alunos/cadastrar", troca -> {
            if (!troca.getRequestMethod().equals("POST")) {
                troca.sendResponseHeaders(405, -1);
                troca.close();
                return;
            }
            String dados = new String(troca.getRequestBody().readAllBytes(),
                    java.nio.charset.StandardCharsets.UTF_8);

            IO.println("Dados recebidos: " + dados);

            Map<String, String> campos = new HashMap<>();

            for (String campo : dados.split("&")) {
                String[] partes = campo.split("=", 2);

                if (partes.length == 2) {
                    String chave = URLDecoder.decode(partes[0], StandardCharsets.UTF_8);
                    String valor = URLDecoder.decode(partes[1], StandardCharsets.UTF_8);

                    campos.put(chave, valor);
                }
            }

            try {
                String nome = campos.getOrDefault("nome", "").trim();
                int idade = Integer.parseInt(campos.getOrDefault("idade", ""));
                double mensalidade = Double.parseDouble(campos.getOrDefault("mensalidade", ""));
                String turma = campos.getOrDefault("turma", "");

                if (turma.isBlank() || !Double.isFinite(mensalidade)
                        || nome.matches("(?s).*[;\\r\\n].*") || turma.matches("(?s).*[;\\r\\n].*")) {
                    throw new IllegalArgumentException("Dados inválidos.");
                }

                GerenciadorAlunos gerenciador = new GerenciadorAlunos();
                gerenciador.carregarAlunos();

                Aluno aluno = new Aluno(
                        gerenciador.gerarProximoId(), nome, idade, mensalidade, mensalidade > 0);

                aluno.setCodigoTurma(turma);

                gerenciador.cadastrarAluno(aluno);
                gerenciador.salvarAlunos();

                IO.println("Aluno cadastrado com sucesso!");
                troca.sendResponseHeaders(201, -1);
            } catch (IllegalArgumentException e) {
                IO.println(e.getMessage());
                troca.sendResponseHeaders(400, -1);
            } catch (java.io.IOException e) {
                IO.println("Erro ao acessar o arquivo.");
                troca.sendResponseHeaders(500, -1);
            } finally {
                troca.close();
            }
        });

        servidor.createContext("/api/alunos/listar", troca -> {
            GerenciadorAlunos gerenciador = new GerenciadorAlunos();
            gerenciador.carregarAlunos();

            StringBuilder lista = new StringBuilder();

            for (Aluno aluno : gerenciador.listarAlunos()) {
                lista.append(aluno.getID()).append(";")
                        .append(aluno.getNome()).append(";")
                        .append(aluno.getMensalidade()).append(";")
                        .append(aluno.isAtivo()).append(";")
                        .append(aluno.getCodigoTurma() == null ? "" : aluno.getCodigoTurma())
                        .append("\n");
            }

            byte[] resposta = lista.toString().getBytes(StandardCharsets.UTF_8);

            troca.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            troca.sendResponseHeaders(200, resposta.length);

            try (var saida = troca.getResponseBody()) {
                saida.write(resposta);
            }
        });

        servidor.createContext("/api/financeiro/receita-prevista", troca -> {
            var gerenciador = new GerenciadorAlunos();
            gerenciador.carregarAlunos();

            double receita = gerenciador.calcularFaturamento();

            byte[] resposta = Double.toString(receita)
                    .getBytes(StandardCharsets.UTF_8);

            troca.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            troca.sendResponseHeaders(200, resposta.length);

            try (var saida = troca.getResponseBody()) {
                saida.write(resposta);
            }
        });

        servidor.createContext("/api/turmas/hoje", troca -> {
            var arquivo = new ArquivoTurmas();
            var gerenciador = new GerenciadorTurmas();

            for (Turma turma : arquivo.carregarTurmas()) {
                gerenciador.cadastrarTurma(turma);
            }

            var hoje = LocalDate.now().getDayOfWeek();

            int total = gerenciador.buscarTurmasPorDia(hoje).size();

            byte[] resposta = Integer.toString(total)
                    .getBytes(StandardCharsets.UTF_8);

            troca.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            troca.sendResponseHeaders(200, resposta.length);

            try (var saida = troca.getResponseBody()) {
                saida.write(resposta);
            }
        });

        servidor.createContext("/api/turmas/listar", troca -> {
            var arquivo = new ArquivoTurmas();

            var gerenciadorAlunos = new GerenciadorAlunos();
            gerenciadorAlunos.carregarAlunos();

            StringBuilder lista = new StringBuilder();

            for (Turma turma : arquivo.carregarTurmas()) {
                int matriculados = gerenciadorAlunos
                        .contarAlunosAtivosPorTurma(turma.getCodigo());

                lista.append(arquivo.montarLinha(turma))
                        .append(";")
                        .append(matriculados)
                        .append("\n");
            }

            byte[] resposta = lista.toString()
                    .getBytes(StandardCharsets.UTF_8);

            troca.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            troca.sendResponseHeaders(200, resposta.length);

            try (var saida = troca.getResponseBody()) {
                saida.write(resposta);
            }
        });

        servidor.createContext("/api/turmas/alunos/", troca -> {
            var gerenciador = new GerenciadorAlunos();
            gerenciador.carregarAlunos();

            String caminho = troca.getRequestURI().getPath();
            String codigoTurma = caminho.substring("/api/turmas/alunos/".length());

            if (codigoTurma.isBlank()) {
                troca.sendResponseHeaders(400, -1);
                troca.close();
                return;
            }

            StringBuilder lista = new StringBuilder();

            for (Aluno aluno : gerenciador.buscarAlunosAtivosPorTurma(codigoTurma)) {
                lista.append(aluno.getID()).append(";")
                        .append(aluno.getNome()).append("\n");
            }

            byte[] resposta = lista.toString().getBytes(StandardCharsets.UTF_8);

            troca.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            troca.sendResponseHeaders(200, resposta.length);

            try (var saida = troca.getResponseBody()) {
                saida.write(resposta);
            }
        });

        servidor.createContext("/api/turmas/cadastrar", troca -> {
            if (!troca.getRequestMethod().equals("POST")) {
                troca.sendResponseHeaders(405, -1);
                troca.close();
                return;
            }

            try {
                String dados = new String(
                        troca.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8
                );

                Map<String, String> campos = lerFormulario(dados);

                String nome = campos.getOrDefault("nome", "").trim();
                String local = campos.getOrDefault("local", "").trim();

                int capacidade = Integer.parseInt(
                        campos.getOrDefault("capacidade", "")
                );

                TipoTurma tipo = TipoTurma.valueOf(
                        campos.getOrDefault("tipo", "")
                );

                LocalTime inicio = LocalTime.parse(
                        campos.getOrDefault("inicio", "")
                );

                LocalTime fim = LocalTime.parse(
                        campos.getOrDefault("fim", "")
                );

                boolean ativa = Boolean.parseBoolean(
                        campos.getOrDefault("ativa", "true")
                );

                Set<DayOfWeek> dias = EnumSet.noneOf(DayOfWeek.class);

                for (String dia : campos.getOrDefault("dias", "").split(",")) {
                    dias.add(DayOfWeek.valueOf(dia.trim()));
                }

                String codigo = UUID.randomUUID().toString();

                Turma turma = new Turma(
                        codigo, nome, capacidade, ativa, tipo,
                        inicio, fim, dias, local
                );

                if (nome.matches("(?s).*[;\\r\\n].*")
                        || local.matches("(?s).*[;\\r\\n].*")) {
                    throw new IllegalArgumentException("Nome ou local inválido!");
                }

                ArquivoTurmas arquivo = new ArquivoTurmas();
                GerenciadorTurmas gerenciador = new GerenciadorTurmas();

                for (Turma existente : arquivo.carregarTurmas()) {
                    gerenciador.cadastrarTurma(existente);
                }

                gerenciador.cadastrarTurma(turma);

                arquivo.salvarTurmas(gerenciador.listarTurmas());

                IO.println("Turma cadastrada com sucesso!");

                troca.sendResponseHeaders(201, -1);

            } catch (IllegalArgumentException | java.time.DateTimeException e) {
                IO.println("Dados inválidos: " + e.getMessage());
                troca.sendResponseHeaders(400, -1);

            } catch (java.io.IOException e) {
                IO.println("Erro ao acessar o arquivo de turmas.");
                troca.sendResponseHeaders(500, -1);

            } finally {
                troca.close();
            }
        });

        servidor.start();
        System.out.println("App do CT: http://127.0.0.1:8080/");
    }
}
