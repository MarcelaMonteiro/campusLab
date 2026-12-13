import campuslab.excecao.RegraNegocioException;
import campuslab.modelo.Emprestimo;
import campuslab.modelo.Equipamento;
import campuslab.modelo.ResponsavelLaboratorio;
import campuslab.modelo.Solicitante;
import campuslab.modelo.Usuario;
import campuslab.servico.Laboratorio;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Scanner scanner = new Scanner(System.in);
    private static final Laboratorio lab = new Laboratorio();

    public static void main(String[] args) {
        carregarDadosIniciais();
        System.out.println("=== CampusLab ===");

        while (true) {
            System.out.println();
            System.out.print("Digite sua matrícula para entrar (ou 0 para sair): ");
            String matricula = scanner.nextLine().trim();
            if (matricula.equals("0")) {
                System.out.println("Até logo!");
                break;
            }
            try {
                Usuario usuario = lab.buscarUsuario(matricula);
                System.out.println("Olá, " + usuario.getNome() + " (" + usuario.getTipo() + ")");
                if (usuario.podeAdministrarLaboratorio()) {
                    menuResponsavel(usuario);
                } else {
                    menuSolicitante(usuario);
                }
            } catch (RegraNegocioException e) {
                System.out.println("Não foi possível entrar: " + e.getMessage());
            }
        }
    }

    private static void menuSolicitante(Usuario usuario) {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println();
            System.out.println("1 - Consultar equipamentos");
            System.out.println("2 - Ver apenas equipamentos disponíveis");
            System.out.println("3 - Solicitar empréstimo");
            System.out.println("4 - Cancelar solicitação");
            System.out.println("5 - Minhas solicitações e histórico");
            System.out.println("0 - Sair");
            opcao = lerInteiro("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1 -> mostrarLista(lab.listarEquipamentos(), "Nenhum equipamento cadastrado.");
                    case 2 -> mostrarLista(lab.listarDisponiveis(), "Nenhum equipamento disponível no momento.");
                    case 3 -> {
                        String codigo = lerTexto("Código de patrimônio: ");
                        Emprestimo emprestimo = lab.solicitarEmprestimo(usuario.getMatricula(), codigo);
                        System.out.println("Solicitação registrada! Número: " + emprestimo.getId() + ". Aguarde a análise do laboratório.");
                    }
                    case 4 -> {
                        int id = lerInteiro("Número da solicitação: ");
                        lab.cancelarSolicitacao(id, usuario.getMatricula());
                        System.out.println("Solicitação cancelada.");
                    }
                    case 5 -> mostrarLista(lab.consultarHistorico(usuario.getMatricula()), "Você ainda não tem solicitações.");
                    case 0 -> System.out.println("Saindo...");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (RegraNegocioException e) {
                System.out.println("Não foi possível concluir: " + e.getMessage());
            }
        }
    }

    private static void menuResponsavel(Usuario responsavel) {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println();
            System.out.println("1 - Consultar equipamentos");
            System.out.println("2 - Cadastrar equipamento");
            System.out.println("3 - Ver solicitações pendentes");
            System.out.println("4 - Aprovar solicitação e registrar retirada");
            System.out.println("5 - Rejeitar solicitação");
            System.out.println("6 - Registrar devolução");
            System.out.println("7 - Enviar equipamento para manutenção");
            System.out.println("8 - Finalizar manutenção");
            System.out.println("9 - Ver todas as movimentações");
            System.out.println("10 - Cadastrar usuário");
            System.out.println("11 - Ativar ou inativar usuário");
            System.out.println("0 - Sair");
            opcao = lerInteiro("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1 -> mostrarLista(lab.listarEquipamentos(), "Nenhum equipamento cadastrado.");
                    case 2 -> {
                        String codigo = lerTexto("Código de patrimônio: ");
                        String nome = lerTexto("Nome: ");
                        String descricao = lerTexto("Descrição: ");
                        String categoria = lerTexto("Categoria: ");
                        lab.cadastrarEquipamento(new Equipamento(codigo, nome, descricao, categoria));
                        System.out.println("Equipamento cadastrado como disponível.");
                    }
                    case 3 -> mostrarLista(lab.listarSolicitacoesPendentes(responsavel), "Nenhuma solicitação aguardando análise.");
                    case 4 -> {
                        int id = lerInteiro("Número da solicitação: ");
                        lab.aprovarERegistrarRetirada(id, LocalDate.now(), responsavel);
                        System.out.println("Retirada registrada. Devolução até "
                                + LocalDate.now().plusDays(7).format(FORMATO) + ".");
                    }
                    case 5 -> {
                        int id = lerInteiro("Número da solicitação: ");
                        lab.rejeitarSolicitacao(id, responsavel);
                        System.out.println("Solicitação rejeitada. O equipamento voltou a ficar disponível.");
                    }
                    case 6 -> {
                        int id = lerInteiro("Número do empréstimo: ");
                        LocalDate data = lerData("Data da devolução (dd/mm/aaaa, Enter para hoje): ");
                        lab.registrarDevolucao(id, data, responsavel);
                        System.out.println("Devolução registrada. O equipamento está disponível de novo.");
                    }
                    case 7 -> {
                        lab.enviarParaManutencao(lerTexto("Código de patrimônio: "), responsavel);
                        System.out.println("Equipamento enviado para manutenção.");
                    }
                    case 8 -> {
                        lab.finalizarManutencao(lerTexto("Código de patrimônio: "), responsavel);
                        System.out.println("Manutenção finalizada. O equipamento está disponível.");
                    }
                    case 9 -> mostrarLista(lab.listarTodosEmprestimos(responsavel), "Nenhuma movimentação registrada.");
                    case 10 -> cadastrarUsuario();
                    case 11 -> {
                        String matricula = lerTexto("Matrícula do usuário: ");
                        int escolha = lerInteiro("1 - Ativar | 2 - Inativar: ");
                        lab.alterarSituacaoUsuario(matricula, escolha == 1, responsavel);
                        System.out.println("Situação atualizada: " + lab.buscarUsuario(matricula));
                    }
                    case 0 -> System.out.println("Saindo...");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (RegraNegocioException e) {
                System.out.println("Não foi possível concluir: " + e.getMessage());
            }
        }
    }

    private static void cadastrarUsuario() {
        int tipo = lerInteiro("Tipo (1 - Solicitante | 2 - Responsável): ");
        String nome = lerTexto("Nome completo: ");
        String matricula = lerTexto("Matrícula: ");
        String email = lerTexto("E-mail: ");

        Usuario novo;
        if (tipo == 2) {
            novo = new ResponsavelLaboratorio(nome, matricula, email);
        } else {
            novo = new Solicitante(nome, matricula, email);
        }
        lab.cadastrarUsuario(novo);
        System.out.println("Usuário cadastrado: " + novo);
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Digite apenas números.");
            }
        }
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    private static LocalDate lerData(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(entrada, FORMATO);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dd/mm/aaaa.");
            }
        }
    }

    private static void mostrarLista(List<?> itens, String mensagemVazia) {
        if (itens.isEmpty()) {
            System.out.println(mensagemVazia);
            return;
        }
        for (Object item : itens) {
            System.out.println(item);
        }
    }

    private static void carregarDadosIniciais() {
        ResponsavelLaboratorio responsavel = new ResponsavelLaboratorio("Marcela Monteiro", "R001", "marcela@campus.edu");
        lab.cadastrarUsuario(responsavel);
        lab.cadastrarUsuario(new Solicitante("Ana Lima", "A001", "ana@campus.edu"));
        lab.cadastrarUsuario(new Solicitante("Bruno Costa", "A002", "bruno@campus.edu"));
        Solicitante diego = new Solicitante("Diego Alves", "A003", "diego@campus.edu");
        diego.desativar();
        lab.cadastrarUsuario(diego);

        lab.cadastrarEquipamento(new Equipamento("NB-001", "Notebook Dell", "Notebook 14 polegadas", "Notebook"));
        lab.cadastrarEquipamento(new Equipamento("NB-002", "Notebook Dell", "Notebook 14 polegadas", "Notebook"));
        lab.cadastrarEquipamento(new Equipamento("PJ-001", "Projetor Epson", "Projetor Full HD", "Projetor"));
        lab.cadastrarEquipamento(new Equipamento("CM-001", "Câmera Canon", "Câmera fotográfica DSLR", "Câmera"));
        lab.cadastrarEquipamento(new Equipamento("MC-001", "Microfone Rode", "Microfone de lapela", "Microfone"));

        Emprestimo atrasado = lab.solicitarEmprestimo("A002", "CM-001");
        lab.aprovarERegistrarRetirada(atrasado.getId(), LocalDate.now().minusDays(10), responsavel);

        lab.enviarParaManutencao("MC-001", responsavel);
    }
}