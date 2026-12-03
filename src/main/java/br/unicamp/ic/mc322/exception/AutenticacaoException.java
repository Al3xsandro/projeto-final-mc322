package br.unicamp.ic.mc322.exception;

public class AutenticacaoException extends AgendamentoException {

    public AutenticacaoException(String mensagem) {
        super(mensagem);
    }

    public AutenticacaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
