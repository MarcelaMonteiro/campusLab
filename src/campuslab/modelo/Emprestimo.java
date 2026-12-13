package campuslab.modelo;

import campuslab.excecao.RegraNegocioException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Emprestimo {

    private static final int PRAZO_DIAS = 7;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int id;
    private Solicitante solicitante;
    private Equipamento equipamento;
    private LocalDateTime dataSolicitacao;
    private LocalDate dataRetirada;
    private LocalDate prazoDevolucao;
    private LocalDate dataDevolucao;
    private StatusEmprestimo status;

    public Emprestimo(int id, Solicitante solicitante, Equipamento equipamento) {
        this.id = id;
        this.solicitante = solicitante;
        this.equipamento = equipamento;
        this.dataSolicitacao = LocalDateTime.now();
        this.status = StatusEmprestimo.AGUARDANDO_ANALISE;
    }

    public int getId() {
        return id;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public LocalDate getPrazoDevolucao() {
        return prazoDevolucao;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    public void registrarRetirada(LocalDate data) {
        if (status != StatusEmprestimo.AGUARDANDO_ANALISE) {
            throw new RegraNegocioException("A solicitação " + id + " não está aguardando análise (" + status + ").");
        }
        this.dataRetirada = data;
        this.prazoDevolucao = data.plusDays(PRAZO_DIAS);
        this.status = StatusEmprestimo.ATIVO;
    }

    public void rejeitar() {
        if (status != StatusEmprestimo.AGUARDANDO_ANALISE) {
            throw new RegraNegocioException("Só é possível rejeitar solicitações que aguardam análise.");
        }
        this.status = StatusEmprestimo.REJEITADO;
    }

    public void cancelar() {
        if (status != StatusEmprestimo.AGUARDANDO_ANALISE) {
            throw new RegraNegocioException("Só é possível cancelar solicitações que ainda aguardam análise.");
        }
        this.status = StatusEmprestimo.CANCELADO;
    }

    public void registrarDevolucao(LocalDate data) {
        if (status != StatusEmprestimo.ATIVO) {
            throw new RegraNegocioException("Não é possível registrar devolução: o empréstimo " + id + " está " + status + ".");
        }
        if (data.isBefore(dataRetirada)) {
            throw new RegraNegocioException("A data de devolução não pode ser antes da data de retirada.");
        }
        this.dataDevolucao = data;
        this.status = StatusEmprestimo.FINALIZADO;
    }

    public boolean estaEmAberto() {
        return status == StatusEmprestimo.AGUARDANDO_ANALISE || status == StatusEmprestimo.ATIVO;
    }

    public boolean estaAtrasado(LocalDate hoje) {
        return status == StatusEmprestimo.ATIVO && hoje.isAfter(prazoDevolucao);
    }

    @Override
    public String toString() {
        String texto = "#" + id + " | " + equipamento.getCodigoPatrimonio() + " " + equipamento.getNome()
                + " | " + solicitante.getNome() + " | " + status
                + " | pedido em " + dataSolicitacao.toLocalDate().format(FORMATO);
        if (dataRetirada != null) {
            texto += " | retirada " + dataRetirada.format(FORMATO) + " | devolver até " + prazoDevolucao.format(FORMATO);
        }
        if (dataDevolucao != null) {
            texto += " | devolvido em " + dataDevolucao.format(FORMATO);
        }
        if (estaAtrasado(LocalDate.now())) {
            texto += " | ATRASADO";
        }
        return texto;
    }
}