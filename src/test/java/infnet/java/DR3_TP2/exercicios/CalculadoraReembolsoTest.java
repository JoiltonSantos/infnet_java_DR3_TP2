package infnet.java.DR3_TP2.exercicios;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CalculadoraReembolsoTest {

    private final CalculadoraReembolso calculadora = new CalculadoraReembolso();

    // 1 — Reembolso Básico

    @Test
    void reembolsoBasico_200_70pct_retorna140() {
        double resultado = calculadora.calcularReembolso(200.0, 70.0);
        assertEquals(140.0, resultado);
    }

    // 2 — Casos de Borda

    @Test
    void casosDeBorda_valorZero_retornaZero() {
        double resultado = calculadora.calcularReembolso(0.0, 70.0);
        assertEquals(0.0, resultado);
    }

    @Test
    void casosDeBorda_percentualZero_retornaZero() {
        double resultado = calculadora.calcularReembolso(200.0, 0.0);
        assertEquals(0.0, resultado);
    }

    @Test
    void casosDeBorda_cobertura100pct_retornaValorIntegral() {
        double resultado = calculadora.calcularReembolso(200.0, 100.0);
        assertEquals(200.0, resultado);
    }

    // 3 — Teste Isolado em Classe Dedicada
    // (CalculadoraReembolso é instanciada acima; nenhum Spring context usado)

    @Test
    void calculadoraReembolso_estaIsolada_semDependenciaExterna() {
        CalculadoraReembolso calc = new CalculadoraReembolso();
        double resultado = calc.calcularReembolso(100.0, 50.0);
        assertEquals(50.0, resultado);
    }

    // 4 — Dummy para Paciente

    @Test
    void calcularComPacienteDummy() {
        Paciente dummy = new Paciente();
        Consulta consulta = new Consulta(200.0, dummy);

        PlanoSaude plano70 = () -> 70.0;
        Auditoria auditoriaNoOp = c -> {};
        AutorizadorReembolso autorizadorOk = c -> true;

        double resultado = calculadora.calcularReembolso(consulta, plano70, auditoriaNoOp, autorizadorOk);
        assertEqualsComMargem(140.0, resultado);
    }

    // 5 — Fake para Histórico de Consultas

    @Test
    void historicoFakeArmazenaERecupera() {
        HistoricoConsultasFake historico = new HistoricoConsultasFake();
        Consulta consulta = criarConsulta();

        historico.adicionarConsulta(consulta);

        assertEquals(1, historico.getConsultas().size());
        assertEquals(consulta, historico.getConsultas().get(0));
    }

    @Test
    void historicoFakeArmazenaMultiplasConsultas() {
        HistoricoConsultasFake historico = new HistoricoConsultasFake();

        historico.adicionarConsulta(criarConsulta());
        historico.adicionarConsulta(criarConsulta());
        historico.adicionarConsulta(criarConsulta());

        assertEquals(3, historico.getConsultas().size());
    }

    // 6 — Stub de Plano de Saúde

    @Test
    void calcularComStub50pct() {
        PlanoSaude stub50 = () -> 50.0;
        Consulta consulta = criarConsulta();
        Auditoria auditoriaNoOp = c -> {};
        AutorizadorReembolso autorizadorOk = c -> true;

        double resultado = calculadora.calcularReembolso(consulta, stub50, auditoriaNoOp, autorizadorOk);

        assertEqualsComMargem(100.0, resultado);
    }

    @Test
    void calcularComStub80pct() {
        PlanoSaude stub80 = () -> 80.0;
        Consulta consulta = criarConsulta();
        Auditoria auditoriaNoOp = c -> {};
        AutorizadorReembolso autorizadorOk = c -> true;

        double resultado = calculadora.calcularReembolso(consulta, stub80, auditoriaNoOp, autorizadorOk);

        assertEqualsComMargem(150.0, resultado); // 200*80%=160 → teto 150
    }

    // 7 — Spy para Auditoria

    @Test
    void auditoriaRegistraConsultaAposCalculo() {
        AuditoriaSpy spy = new AuditoriaSpy();
        Consulta consulta = criarConsulta();
        PlanoSaude plano70 = () -> 70.0;
        AutorizadorReembolso autorizadorOk = c -> true;

        calculadora.calcularReembolso(consulta, plano70, spy, autorizadorOk);

        assertTrue(spy.isRegistrarConsultaChamado());
    }

    // 8 — Mock para Autorização

    @Test
    void autorizacaoRecusada_lancaExcecao() {
        AutorizadorReembolso mockAutorizador = Mockito.mock(AutorizadorReembolso.class);
        Mockito.when(mockAutorizador.autorizar(Mockito.any())).thenReturn(false);

        Consulta consulta = criarConsulta();
        PlanoSaude plano70 = () -> 70.0;
        Auditoria auditoriaNoOp = c -> {};

        assertThrows(ReembolsoNaoAutorizadoException.class,
                () -> calculadora.calcularReembolso(consulta, plano70, auditoriaNoOp, mockAutorizador));
    }

    @Test
    void autorizacaoAprovada_naoLancaExcecao() {
        AutorizadorReembolso mockAutorizador = Mockito.mock(AutorizadorReembolso.class);
        Mockito.when(mockAutorizador.autorizar(Mockito.any())).thenReturn(true);

        Consulta consulta = criarConsulta();
        PlanoSaude plano70 = () -> 70.0;
        Auditoria auditoriaNoOp = c -> {};

        double resultado = calculadora.calcularReembolso(consulta, plano70, auditoriaNoOp, mockAutorizador);
        assertEqualsComMargem(140.0, resultado);
    }

    // 9 — Helper para Criação de Consultas
    // (criarConsulta() já é usado nos testes 4, 5, 6, 7, 8)

    @Test
    void helperCriarConsulta_geraConsultaComValorPadrao() {
        Consulta consulta = criarConsulta();
        assertEquals(200.0, consulta.getValor());
    }

    // 10 — Comparação com Margem de Erro
    // (assertEqualsComMargem() já é usado nos testes acima)

    @Test
    void comparacaoComMargem_aceitaDiferencaMenorQue001() {
        assertEqualsComMargem(140.0, 140.004);
    }

    // 11 — Regras de Teto

    @Test
    void tetoDeReembolso_300_70pct_retorna150() {
        Consulta consulta = new Consulta(300.0, new Paciente());
        PlanoSaude plano70 = () -> 70.0;
        Auditoria auditoriaNoOp = c -> {};
        AutorizadorReembolso autorizadorOk = c -> true;

        double resultado = calculadora.calcularReembolso(consulta, plano70, auditoriaNoOp, autorizadorOk);

        assertEqualsComMargem(150.0, resultado);
    }

    @Test
    void tetoDeReembolso_exatamente150_naoLimitado() {
        Consulta consulta = new Consulta(150.0, new Paciente());
        PlanoSaude plano100 = () -> 100.0;
        Auditoria auditoriaNoOp = c -> {};
        AutorizadorReembolso autorizadorOk = c -> true;

        double resultado = calculadora.calcularReembolso(consulta, plano100, auditoriaNoOp, autorizadorOk);

        assertEqualsComMargem(150.0, resultado);
    }

    @Test
    void tetoDeReembolso_abaixoDe150_naoLimitado() {
        Consulta consulta = criarConsulta();
        PlanoSaude plano50 = () -> 50.0;
        Auditoria auditoriaNoOp = c -> {};
        AutorizadorReembolso autorizadorOk = c -> true;

        double resultado = calculadora.calcularReembolso(consulta, plano50, auditoriaNoOp, autorizadorOk);

        assertEqualsComMargem(100.0, resultado);
    }

    // 12 — Integração com Vários Dublês

    @Test
    void integracaoCompleta_stubPlano_mockAutorizador_helperConsulta() {
        PlanoSaude stubPlano = () -> 70.0;

        AutorizadorReembolso mockAutorizador = Mockito.mock(AutorizadorReembolso.class);
        Mockito.when(mockAutorizador.autorizar(Mockito.any())).thenReturn(true);

        AuditoriaSpy spy = new AuditoriaSpy();

        Consulta consulta = criarConsulta();

        double resultado = calculadora.calcularReembolso(consulta, stubPlano, spy, mockAutorizador);

        assertEqualsComMargem(140.0, resultado);
        assertTrue(spy.isRegistrarConsultaChamado());
        Mockito.verify(mockAutorizador).autorizar(consulta);
    }

    @Test
    void integracaoCompleta_autorizacaoRecusada_naoRegistraAuditoria() {
        PlanoSaude stubPlano = () -> 70.0;

        AutorizadorReembolso mockAutorizador = Mockito.mock(AutorizadorReembolso.class);
        Mockito.when(mockAutorizador.autorizar(Mockito.any())).thenReturn(false);

        AuditoriaSpy spy = new AuditoriaSpy();

        Consulta consulta = criarConsulta();

        assertThrows(ReembolsoNaoAutorizadoException.class,
                () -> calculadora.calcularReembolso(consulta, stubPlano, spy, mockAutorizador));
        assertTrue(!spy.isRegistrarConsultaChamado());
    }

    // Helpers

    private Consulta criarConsulta() {
        return new Consulta(200.0, new Paciente());
    }

    private void assertEqualsComMargem(double esperado, double atual) {
        assertTrue(Math.abs(esperado - atual) <= 0.01,
                "Esperado: " + esperado + ", Atual: " + atual + " (margem: 0.01)");
    }
}
