package campuslab.servico;

import campuslab.excecao.RegraNegocioException;
import campuslab.modelo.Emprestimo;
import campuslab.modelo.Equipamento;
import campuslab.modelo.Solicitante;
import campuslab.modelo.StatusEmprestimo;
import campuslab.modelo.Usuario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Laboratorio {

    private Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private Map<String, Equipamento> equipamentos = new LinkedHashMap<>();
    private List<Emprestimo> emprestimos = new ArrayList<>();
    private int proximoIdEmprestimo = 1;

    public void cadastrarUsuario(Usuario usuario) {
        if (usuarios.containsKey(usuario.getMatricula())) {
            throw new RegraNegocioException("Já existe um usuário com a matrícula " + usuario.getMatricula() + ".");
        }
        usuarios.put(usuario.getMatricula(), usuario);
    }

    public Usuario buscarUsuario(String matricula) {
        Usuario usuario = usuarios.get(matricula.trim().toUpperCase());
        if (usuario == null) {
            throw new RegraNegocioException("Nenhum usuário encontrado com a matrícula " + matricula + ".");
        }
        return usuario;
    }

    public void alterarSituacaoUsuario(String matricula, boolean ativo, Usuario responsavel) {
        verificarResponsavel(responsavel);
        Usuario usuario = buscarUsuario(matricula);
        if (ativo) {
            usuario.ativar();
        } else {
            usuario.desativar();
        }
    }

    public void cadastrarEquipamento(Equipamento equipamento) {
        if (equipamentos.containsKey(equipamento.getCodigoPatrimonio())) {
            throw new RegraNegocioException("Já existe um equipamento com o patrimônio " + equipamento.getCodigoPatrimonio() + ".");
        }
        equipamentos.put(equipamento.getCodigoPatrimonio(), equipamento);
    }

    public List<Equipamento> listarEquipamentos() {
        return new ArrayList<>(equipamentos.values());
    }

    public List<Equipamento> listarDisponiveis() {
        List<Equipamento> disponiveis = new ArrayList<>();
        for (Equipamento equipamento : equipamentos.values()) {
            if (equipamento.estaDisponivel()) {
                disponiveis.add(equipamento);
            }
        }
        return disponiveis;
    }

    public void enviarParaManutencao(String codigoPatrimonio, Usuario responsavel) {
        verificarResponsavel(responsavel);
        buscarEquipamento(codigoPatrimonio).enviarParaManutencao();
    }

    public void finalizarManutencao(String codigoPatrimonio, Usuario responsavel) {
        verificarResponsavel(responsavel);
        buscarEquipamento(codigoPatrimonio).retornarDaManutencao();
    }

    public Emprestimo solicitarEmprestimo(String matricula, String codigoPatrimonio) {
        Usuario usuario = buscarUsuario(matricula);
        if (!(usuario instanceof Solicitante solicitante)) {
            throw new RegraNegocioException("Apenas solicitantes podem pedir empréstimos.");
        }
        if (!solicitante.isAtivo()) {
            throw new RegraNegocioException("Seu cadastro está inativo, então não é possível fazer solicitações.");
        }
        if (contarEmprestimosEmAberto(solicitante) >= Solicitante.LIMITE_EMPRESTIMOS) {
            throw new RegraNegocioException("Você já tem " + Solicitante.LIMITE_EMPRESTIMOS + " empréstimos em andamento.");
        }
        if (possuiAtraso(solicitante)) {
            throw new RegraNegocioException("Você tem um empréstimo atrasado. Devolva o equipamento antes de pedir outro.");
        }
        Equipamento equipamento = buscarEquipamento(codigoPatrimonio);
        if (!equipamento.estaDisponivel()) {
            throw new RegraNegocioException("O equipamento " + equipamento.getCodigoPatrimonio() + " não está disponível (" + equipamento.getStatus() + ").");
        }
        Emprestimo emprestimo = new Emprestimo(proximoIdEmprestimo, solicitante, equipamento);
        proximoIdEmprestimo++;
        emprestimos.add(emprestimo);
        equipamento.reservar();
        return emprestimo;
    }

    public void cancelarSolicitacao(int idEmprestimo, String matricula) {
        Emprestimo emprestimo = buscarEmprestimo(idEmprestimo);
        if (!emprestimo.getSolicitante().getMatricula().equalsIgnoreCase(matricula.trim())) {
            throw new RegraNegocioException("Você só pode cancelar as suas próprias solicitações.");
        }
        emprestimo.cancelar();
        emprestimo.getEquipamento().liberar();
    }

    public List<Emprestimo> listarSolicitacoesPendentes(Usuario responsavel) {
        verificarResponsavel(responsavel);
        List<Emprestimo> pendentes = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getStatus() == StatusEmprestimo.AGUARDANDO_ANALISE) {
                pendentes.add(emprestimo);
            }
        }
        return pendentes;
    }

    public void aprovarERegistrarRetirada(int idEmprestimo, LocalDate data, Usuario responsavel) {
        verificarResponsavel(responsavel);
        Emprestimo emprestimo = buscarEmprestimo(idEmprestimo);
        emprestimo.registrarRetirada(data);
        emprestimo.getEquipamento().emprestar();
    }

    public void rejeitarSolicitacao(int idEmprestimo, Usuario responsavel) {
        verificarResponsavel(responsavel);
        Emprestimo emprestimo = buscarEmprestimo(idEmprestimo);
        emprestimo.rejeitar();
        emprestimo.getEquipamento().liberar();
    }

    public void registrarDevolucao(int idEmprestimo, LocalDate data, Usuario responsavel) {
        verificarResponsavel(responsavel);
        Emprestimo emprestimo = buscarEmprestimo(idEmprestimo);
        emprestimo.registrarDevolucao(data);
        emprestimo.getEquipamento().liberar();
    }

    public List<Emprestimo> consultarHistorico(String matricula) {
        List<Emprestimo> historico = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getSolicitante().getMatricula().equalsIgnoreCase(matricula.trim())) {
                historico.add(emprestimo);
            }
        }
        return historico;
    }

    public List<Emprestimo> listarTodosEmprestimos(Usuario responsavel) {
        verificarResponsavel(responsavel);
        return new ArrayList<>(emprestimos);
    }

    private int contarEmprestimosEmAberto(Solicitante solicitante) {
        int total = 0;
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getSolicitante() == solicitante && emprestimo.estaEmAberto()) {
                total++;
            }
        }
        return total;
    }

    private boolean possuiAtraso(Solicitante solicitante) {
        LocalDate hoje = LocalDate.now();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getSolicitante() == solicitante && emprestimo.estaAtrasado(hoje)) {
                return true;
            }
        }
        return false;
    }

    private Equipamento buscarEquipamento(String codigoPatrimonio) {
        Equipamento equipamento = equipamentos.get(codigoPatrimonio.trim().toUpperCase());
        if (equipamento == null) {
            throw new RegraNegocioException("Nenhum equipamento encontrado com o patrimônio " + codigoPatrimonio + ".");
        }
        return equipamento;
    }

    private Emprestimo buscarEmprestimo(int id) {
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getId() == id) {
                return emprestimo;
            }
        }
        throw new RegraNegocioException("Nenhuma solicitação encontrada com o número " + id + ".");
    }

    private void verificarResponsavel(Usuario usuario) {
        if (usuario == null || !usuario.podeAdministrarLaboratorio()) {
            throw new RegraNegocioException("Esta operação é permitida apenas para responsáveis pelo laboratório.");
        }
    }
}