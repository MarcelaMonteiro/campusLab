package campuslab.modelo;

public class Solicitante extends Usuario {

    public static final int LIMITE_EMPRESTIMOS = 2;

    public Solicitante(String nome, String matricula, String email) {
        super(nome, matricula, email);
    }

    @Override
    public String getTipo() {
        return "Solicitante";
    }

    @Override
    public boolean podeAdministrarLaboratorio() {
        return false;
    }
}