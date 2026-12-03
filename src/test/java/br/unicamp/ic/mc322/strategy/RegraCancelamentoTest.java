package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.exception.CancelamentoForaDoPrazoException;
import br.unicamp.ic.mc322.model.Agendamento;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegraCancelamentoTest {

    private static Agendamento agendamentoDaquiA(int horas) {
        Agendamento agendamento = new Agendamento();
        agendamento.setDataHora(LocalDateTime.now().plusHours(horas));
        return agendamento;
    }

    @Test
    void pacienteCancelaComMaisDe24Horas() {
        assertDoesNotThrow(() -> new CancelamentoPeloPaciente().validar(agendamentoDaquiA(48)));
    }

    @Test
    void pacienteNaoCancelaComMenosDe24Horas() {
        assertThrows(CancelamentoForaDoPrazoException.class,
                () -> new CancelamentoPeloPaciente().validar(agendamentoDaquiA(2)));
    }

    @Test
    void medicoCancelaAQualquerMomento() {
        assertDoesNotThrow(() -> new CancelamentoPeloMedico().validar(agendamentoDaquiA(2)));
    }
}