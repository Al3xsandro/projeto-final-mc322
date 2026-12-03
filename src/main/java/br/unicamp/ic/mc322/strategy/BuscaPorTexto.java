package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.model.Medico;

import java.util.Locale;

/**
 * Base das buscas por texto (nome, especialidade, exame). Usa Template Method:
 * o fluxo fica aqui e cada subclasse só diz onde procurar o termo.
 */
public abstract class BuscaPorTexto implements BuscaStrategy {

    private final String termo;

    protected BuscaPorTexto(String termo) {
        this.termo = normalizar(termo);
    }

    /** Se o termo estiver vazio, aceita todos os médicos. */
    @Override
    public final boolean corresponde(Medico medico) {
        return termo.isEmpty() || correspondeAoTermo(medico);
    }

    protected abstract boolean correspondeAoTermo(Medico medico);

    /** Ignora maiúsculas e espaços nas pontas. */
    protected boolean contemTermo(String texto) {
        return normalizar(texto).contains(termo);
    }

    private static String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }
}