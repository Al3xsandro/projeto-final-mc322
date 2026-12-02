package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.model.Exame;
import br.unicamp.ic.mc322.model.Medico;

/** Busca médicos pelos exames que oferecem. */
public class BuscaPorExame extends BuscaPorTexto {

    public BuscaPorExame(String exame) {
        super(exame);
    }

    @Override
    protected boolean correspondeAoTermo(Medico medico) {
        for (Exame exame : medico.getExamesOferecidos()) {
            if (contemTermo(exame.getNome())) {
                return true;
            }
        }
        return false;
    }
}