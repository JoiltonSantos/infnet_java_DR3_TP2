package infnet.java.DR3_TP2.exercicios;

public class CalculadoraReembolso {

    private static final double TETO_REEMBOLSO = 150.0;

    public double calcularReembolso(double valor, double percentual) {
        return valor * percentual / 100;
    }

    public double calcularReembolso(Consulta consulta, PlanoSaude plano,
                                    Auditoria auditoria, AutorizadorReembolso autorizador) {
        if (!autorizador.autorizar(consulta)) {
            throw new ReembolsoNaoAutorizadoException("Reembolso não autorizado para a consulta.");
        }
        auditoria.registrarConsulta(consulta);
        double reembolso = consulta.getValor() * plano.getPercentualCobertura() / 100;
        return Math.min(reembolso, TETO_REEMBOLSO);
    }
}
