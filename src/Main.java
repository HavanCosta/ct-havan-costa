import java.util.List;
import java.util.Scanner;
import java.io.IOException;

void main() {
    Scanner entrada = new Scanner(System.in);
    GerenciadorAlunos gerenciador = new GerenciadorAlunos();

    try {
        gerenciador.carregarAlunos();
        IO.println("Alunos carregados com sucesso!");
    } catch (IOException e) {
        IO.println("Erro ao carregar alunos: " + e.getMessage());
    }

    while (true) {
        IO.println("\n===== CT HAVAN COSTA =====");
        IO.println("1 - Cadastrar aluno");
        IO.println("2 - Listar alunos");
        IO.println("3 - Consultar faturamento");
        IO.println("4 - Buscar aluno por nome");
        IO.println("5 - Buscar aluno por mensalidade");
        IO.println("6 - Encontrar a maior mensalidade");
        IO.println("7 - Listar alunos que pagam a maior mensalidade");
        IO.println("8 - Editar aluno");
        IO.println("9 - Ativar/Desativar aluno");
        IO.println("10 - Relatórios financeiros");
        IO.println("11 - Sair");
        IO.println("Escolha uma opção:");

        int opcao;
        if (entrada.hasNextInt()) {
            opcao = entrada.nextInt();
            entrada.nextLine();
        } else {
            IO.println("Opção inválida! Digite um número de 1 a 8.");
            entrada.nextLine();
            continue;
        }

        switch (opcao) {
            case 1:
                IO.println("Digite o nome do aluno:");
                String nomeDigitado = entrada.nextLine().trim();
                if (nomeDigitado.isBlank()) {
                    IO.println("Nome inválido! Digite um nome.");
                    break;
                }

                if (gerenciador.buscarAlunoPorNome(nomeDigitado) != null) {
                    IO.println("Aluno já cadastrado!");
                    break;
                }
                IO.println("Nome disponível para cadastro!");

                IO.println("Digite a idade do aluno:");
                int idade = 0;

                while (true) {
                    if (entrada.hasNextInt()) {
                        idade = entrada.nextInt();

                        if (idade > 0) {
                            break;
                        }
                        IO.println("Idade inválida! Digite uma idade maior que zero:");
                    } else {
                        IO.println("Entrada inválida! Digite a idade usando números inteiros:");
                        entrada.next();
                    }
                }

                IO.println("Digite a mensalidade do aluno:");
                double mensalidade = 0;

                while (true) {
                    if (entrada.hasNextDouble()) {
                        mensalidade = entrada.nextDouble();

                        if (mensalidade >= 0) {
                            break;
                        }

                        IO.println("Mensalidade inválida! Digite um valor igual ou maior que zero:");
                    } else {
                        IO.println("Entrada inválida! Digite a mensalidade usando números:");
                        entrada.next();
                    }
                }

                entrada.nextLine();

                boolean ativo = mensalidade > 0;
                Aluno novoAluno = new Aluno(gerenciador.gerarProximoId(), nomeDigitado, idade, mensalidade, ativo);
                try {
                    gerenciador.cadastrarAluno(novoAluno);
                    gerenciador.salvarAlunos();

                    IO.println("Aluno cadastrado e salvo com sucesso!");
                }catch (IllegalArgumentException e) {
                    IO.println(e.getMessage());
                } catch (IOException e) {
                    IO.println("Erro ao salvar aluno: " + e.getMessage());
                }

                break;

            case 2:
                IO.println("\n===== ALUNOS CADASTRADOS =====");

                for (Aluno a : gerenciador.listarAlunos()) {
                    IO.println("ID: " + a.getID() + " - " + a.getNome() + " - " + a.getIdade() + " anos");
                }
                break;

            case 3:
                double total = gerenciador.calcularFaturamento();
                int quantidadeAtivos = gerenciador.contarAlunosAtivos();

                IO.println("\n===== FATURAMENTO =====");
                IO.println("Alunos ativos: " + quantidadeAtivos);
                IO.println("Faturamento mensal: " + formatarMoeda(total));
                break;

            case 4:
                IO.println("Digite o nome do aluno que deseja buscar:");
                String nomeBusca = entrada.nextLine().trim();

                Aluno alunoEncontrado = gerenciador.buscarAlunoPorNome(nomeBusca);

                if (alunoEncontrado != null) {
                    IO.println(alunoEncontrado.getNome() + " - " + alunoEncontrado.getIdade() + " anos");
                } else {
                    IO.println("Aluno não encontrado!");
                }
                break;

                case 5:
                IO.println("Digite a mensalidade que deseja buscar:");

                double valorMensalidade;

                while (true) {
                    if (entrada.hasNextDouble()) {
                        valorMensalidade = entrada.nextDouble();

                        if (valorMensalidade >= 0) {
                            break;
                        }

                        IO.println("Mensalidade inválida! Digite um valor igual ou maior que zero:");
                    } else {
                        IO.println("Entrada inválida! Digite um valor numérico:");
                        entrada.next();
                    }
                }
                entrada.nextLine();
                List<Aluno> encontrados = gerenciador.buscarAlunosPorMensalidade(valorMensalidade);

                if (encontrados.isEmpty()) {
                    IO.println("Valor não encontrado!");
                } else {
                    for (Aluno a : encontrados) {
                        IO.println(a.getNome() + " - " + formatarMoeda(a.getMensalidade()));
                    }
                }
                break;

            case 6:
                double maiorMensalidade = gerenciador.encontrarMaiorMensalidade();

                IO.println("Maior mensalidade: " + formatarMoeda(maiorMensalidade));
                break;

            case 7:
                IO.println("===== ALUNOS COM MAIOR MENSALIDADE =====");
                List<Aluno> alunosMaiorMensalidade = gerenciador.listarAlunosComMaiorMensalidade();

                if (alunosMaiorMensalidade.isEmpty()) {

                    IO.println("Nenhum aluno ativo encontrado.");
                } else {
                    for (Aluno a : alunosMaiorMensalidade) {
                        IO.println(a.getNome() + " - Mensalidade: " + formatarMoeda(a.getMensalidade()));
                    }
                }
                break;

            case 8:
                IO.println("===== EDITAR ALUNO =====");
                IO.println("Digite o nome do aluno que deseja editar:");

                String nomeEditar = entrada.nextLine().trim();

                Aluno alunoEdicao = gerenciador.buscarAlunoPorNome(nomeEditar);

                if (alunoEdicao == null) {
                    IO.println("Aluno não encontrado!");
                break;
                }

                IO.println("Aluno encontrado: " + alunoEdicao.getNome());
                IO.println("Idade atual: " + alunoEdicao.getIdade());
                IO.println("Mensalidade atual: " + formatarMoeda(alunoEdicao.getMensalidade()));

                IO.println("Digite a nova idade:");
                while (!entrada.hasNextInt()) {
                    IO.println("Digite uma idade válida usando números:");
                    entrada.nextLine();
                }
                int novaIdade = entrada.nextInt();
                entrada.nextLine();

                IO.println("Digite a nova mensalidade:");
                while (!entrada.hasNextDouble()) {
                    IO.println("Digite uma mensalidade válida usando números:");
                    entrada.nextLine();
                }
                double novaMensalidade = entrada.nextDouble();
                entrada.nextLine();

                try {
                    boolean editado = gerenciador.editarAluno(nomeEditar,novaIdade,novaMensalidade);

                    if (editado) {
                        gerenciador.salvarAlunos();
                        IO.println("Aluno atualizado e salvo com sucesso!");
                    }
                } catch (IllegalArgumentException e) {
                    IO.println("Erro na edição: " + e.getMessage());
                }catch (IOException e) {
                    IO.println("Erro ao salvar alterações: " + e.getMessage());
                }
                break;

            case 9:
                IO.println("===== ATIVAR / DESATIVAR ALUNO =====");
                IO.println("Digite o nome do aluno:");

                String nomeSituacao = entrada.nextLine().trim();

                Aluno alunoSituacao = gerenciador.buscarAlunoPorNome(nomeSituacao);

                if (alunoSituacao == null) {
                    IO.println("Aluno não encontrado!");
                    break;
                }

                IO.println("Aluno: " + alunoSituacao.getNome());
                IO.println("Situação atual: " + (alunoSituacao.isAtivo() ? "Ativo" : "Inativo"));

                IO.println("1 - Ativar aluno");
                IO.println("2 - Desativar aluno");

                int opcaoSituacao = entrada.nextInt();
                entrada.nextLine();

                try {
                    if (opcaoSituacao == 1) {
                        alunoSituacao.ativar();
                    } else if (opcaoSituacao == 2) {
                        alunoSituacao.desativar();
                    } else {
                        IO.println("Opção inválida!");
                        break;
                    }

                    gerenciador.salvarAlunos();
                    IO.println("Situação do aluno atualizada e salva com sucesso!");

                } catch (IllegalArgumentException e) {
                    IO.println("Não foi possível alterar: " + e.getMessage());
                } catch (IOException e) {
                    IO.println("Erro ao salvar alterações: " + e.getMessage());
                }
                break;

            case 10:
                IO.println(" ===== RELATÓRIO FINANCEIRO CT HAVAN COSTA =====");

                IO.println("Alunos ativos: " + gerenciador.contarAlunosAtivos());

                IO.println("Alunos inativos: " + gerenciador.contarAlunosInativos());

                IO.println("Alunos isentos: " + gerenciador.contarAlunosIsentos());

                IO.println("Faturamento mensal: " + formatarMoeda(gerenciador.calcularFaturamento()));

                IO.println("Média das mensalidades: " + formatarMoeda(gerenciador.calcularMediaMensalidades()));

                IO.println("==============================================");

                break;

            case 11:
                IO.println("Encerrando o sistema. Até mais!");
                return;
            default:
                IO.println("Essa opção ainda não foi implementada.");
        }
    }
}

String formatarMoeda(double valor) {
    return String.format(java.util.Locale.of("pt", "BR"), "R$ %.2f", valor);
}
