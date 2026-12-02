package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.model.Especialidade;
import br.unicamp.ic.mc322.model.Medico;

/** Busca médicos por especialidade. */
public class BuscaPorEspecialidade extends BuscaPorTexto {

    public BuscaPorEspecialidade(String especialidade) {
        super(especialidade);
    }

    @Override
    protected boolean correspondeAoTermo(Medico medico) {
        for (Especialidade especialidade : medico.getEspecialidades()) {
            if (contemTermo(especialidade.getNome())) {
                return true;
            }
        }
        return false;
    }
}