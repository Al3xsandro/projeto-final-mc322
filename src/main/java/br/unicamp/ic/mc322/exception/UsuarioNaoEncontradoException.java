package br.unicamp.ic.mc322.exception;

public class UsuarioNaoEncontradoException extends AgendamentoException {

    public UsuarioNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    public UsuarioNaoEncontradoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
