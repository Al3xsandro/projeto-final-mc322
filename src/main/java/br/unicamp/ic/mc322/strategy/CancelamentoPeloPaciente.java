package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.exception.CancelamentoForaDoPrazoException;
import br.unicamp.ic.mc322.model.Agendamento;

import java.time.LocalDateTime;

/** O paciente só consegue cancelar com pelo menos 24 horas de antecedência. */
public class CancelamentoPeloPaciente implements RegraCancelamento {

    private static final int PRAZO_MINIMO_HORAS = 24;

    @Override
    public void validar(Agendamento agendamento) {
        LocalDateTime limite = LocalDateTime.now().plusHours(PRAZO_MINIMO_HORAS);
        if (agendamento.getDataHora() != null && agendamento.getDataHora().isBefore(limite)) {
            throw new CancelamentoForaDoPrazoException("O cancelamento só é permitido com "
                    + PRAZO_MINIMO_HORAS + " horas de antecedência. Entre em contato com o médico.");
        }
    }
}