package infnet.java.DR3_TP2.exercicios;

public class AuditoriaSpy implements Auditoria {

    private boolean registrarConsultaChamado = false;

    @Override
    public void registrarConsulta(Consulta consulta) {
        registrarConsultaChamado = true;
    }

    public boolean isRegistrarConsultaChamado() {
        return registrarConsultaChamado;
    }
}
