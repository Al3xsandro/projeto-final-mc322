package br.unicamp.ic.mc322.service;

import br.unicamp.ic.mc322.model.Medico;

// Médico junto com o total de atendimentos realizados
public record MedicoResumo(Medico medico, int atendimentosRealizados) {
}