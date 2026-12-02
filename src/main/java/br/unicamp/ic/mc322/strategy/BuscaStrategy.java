package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.model.Medico;

/**
 * Critério de busca de médicos (Strategy). 
 * O BuscaService só conhece esta interface, então um critério novo 
 * não exige mudar o serviço.
 */
public interface BuscaStrategy {

    boolean corresponde(Medico medico);
}