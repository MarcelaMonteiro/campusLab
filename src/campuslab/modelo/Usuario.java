package campuslab.modelo;

import campuslab.excecao.RegraNegocioException;

public abstract class Usuario {

    private String nome;
    private String matricula;
    private String email;
    private boolean ativo;

    public Usuario(String nome, String matricula, String email) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("O nome é obrigatório.");
        }
        if (matricula == null || matricula.isBlank()) {
            throw new RegraNegocioException("A matrícula é obrigatória.");
        }
        if (email == null || !email.contains("@")) {
            throw new RegraNegocioException("Informe um e-mail válido.");
        }
        this.nome = nome.trim();
        this.matricula = matricula.trim().toUpperCase();
        this.email = email.trim();
        this.ativo = true;
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getEmail() {
        return email;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void desativar() {
        this.ativo = false;
    }

    public abstract String getTipo();

    public abstract boolean podeAdministrarLaboratorio();

    @Override
    public String toString() {
        String situacao = ativo ? "ativo" : "inativo";
        return getTipo() + " | " + nome + " | matrícula " + matricula + " | " + email + " | " + situacao;
    }
}