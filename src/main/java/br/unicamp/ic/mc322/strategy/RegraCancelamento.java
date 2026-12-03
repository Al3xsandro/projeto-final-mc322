package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.model.Agendamento;

/** Regra de cancelamento: paciente e médico têm regras diferentes. */
public interface RegraCancelamento {

    void validar(Agendamento agendamento);
}