package infnet.java.DR3_TP2.exercicios;

import java.util.ArrayList;
import java.util.List;

public class HistoricoConsultasFake implements HistoricoConsultas {

    private final List<Consulta> consultas = new ArrayList<>();

    @Override
    public void adicionarConsulta(Consulta consulta) {
        consultas.add(consulta);
    }

    @Override
    public List<Consulta> getConsultas() {
        return consultas;
    }
}
