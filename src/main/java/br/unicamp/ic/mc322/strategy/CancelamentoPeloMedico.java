package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.model.Agendamento;

/** O médico pode cancelar a qualquer momento. */
public class CancelamentoPeloMedico implements RegraCancelamento {

    @Override
    public void validar(Agendamento agendamento) {
    }
}