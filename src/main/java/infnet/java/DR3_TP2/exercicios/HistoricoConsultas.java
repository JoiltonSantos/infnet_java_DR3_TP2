package infnet.java.DR3_TP2.exercicios;

import java.util.List;

public interface HistoricoConsultas {

    void adicionarConsulta(Consulta consulta);

    List<Consulta> getConsultas();
}
