package br.unicamp.ic.mc322.exception;

public class HorarioIndisponivelException extends AgendamentoException {

    public HorarioIndisponivelException(String mensagem) {
        super(mensagem);
    }

    public HorarioIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
