package campuslab.modelo;

import campuslab.excecao.RegraNegocioException;

public class Equipamento {

    private String codigoPatrimonio;
    private String nome;
    private String descricao;
    private String categoria;
    private StatusEquipamento status;

    public Equipamento(String codigoPatrimonio, String nome, String descricao, String categoria) {
        if (codigoPatrimonio == null || codigoPatrimonio.isBlank()) {
            throw new RegraNegocioException("O código de patrimônio é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("O nome do equipamento é obrigatório.");
        }
        this.codigoPatrimonio = codigoPatrimonio.trim().toUpperCase();
        this.nome = nome.trim();
        this.descricao = descricao == null ? "" : descricao.trim();
        this.categoria = categoria == null ? "" : categoria.trim();
        this.status = StatusEquipamento.DISPONIVEL;
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public StatusEquipamento getStatus() {
        return status;
    }

    public boolean estaDisponivel() {
        return status == StatusEquipamento.DISPONIVEL;
    }

    public void reservar() {
        if (status != StatusEquipamento.DISPONIVEL) {
            throw new RegraNegocioException("O equipamento " + codigoPatrimonio + " não está disponível (" + status + ").");
        }
        status = StatusEquipamento.RESERVADO;
    }

    public void emprestar() {
        if (status != StatusEquipamento.RESERVADO) {
            throw new RegraNegocioException("Só é possível emprestar um equipamento que está reservado.");
        }
        status = StatusEquipamento.EMPRESTADO;
    }

    public void liberar() {
        if (status != StatusEquipamento.RESERVADO && status != StatusEquipamento.EMPRESTADO) {
            throw new RegraNegocioException("O equipamento " + codigoPatrimonio + " não está reservado nem emprestado.");
        }
        status = StatusEquipamento.DISPONIVEL;
    }

    public void enviarParaManutencao() {
        if (status != StatusEquipamento.DISPONIVEL) {
            throw new RegraNegocioException("Só equipamentos disponíveis podem ir para manutenção. Situação atual: " + status + ".");
        }
        status = StatusEquipamento.EM_MANUTENCAO;
    }

    public void retornarDaManutencao() {
        if (status != StatusEquipamento.EM_MANUTENCAO) {
            throw new RegraNegocioException("O equipamento " + codigoPatrimonio + " não está em manutenção.");
        }
        status = StatusEquipamento.DISPONIVEL;
    }

    @Override
    public String toString() {
        return codigoPatrimonio + " | " + nome + " | " + categoria + " | " + status;
    }
}