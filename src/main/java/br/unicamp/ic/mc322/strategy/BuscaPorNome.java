package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.model.Medico;

/** Busca médicos pelo nome. */
public class BuscaPorNome extends BuscaPorTexto {

    public BuscaPorNome(String nome) {
        super(nome);
    }

    @Override
    protected boolean correspondeAoTermo(Medico medico) {
        return contemTermo(medico.getNome());
    }
}