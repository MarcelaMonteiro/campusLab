package campuslab.modelo;

public class ResponsavelLaboratorio extends Usuario {

    public ResponsavelLaboratorio(String nome, String matricula, String email) {
        super(nome, matricula, email);
    }

    @Override
    public String getTipo() {
        return "Responsável";
    }

    @Override
    public boolean podeAdministrarLaboratorio() {
        return true;
    }
}