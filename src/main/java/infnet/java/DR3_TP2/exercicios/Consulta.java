package infnet.java.DR3_TP2.exercicios;

public class Consulta {

    private final double valor;
    private final Paciente paciente;

    public Consulta(double valor, Paciente paciente) {
        this.valor = valor;
        this.paciente = paciente;
    }

    public double getValor() {
        return valor;
    }

    public Paciente getPaciente() {
        return paciente;
    }
}
