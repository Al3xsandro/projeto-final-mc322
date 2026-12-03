package br.unicamp.ic.mc322.exception;

/** Cancelamento pedido que o paciente pede com menos de 24 horas de antecedência. */
public class CancelamentoForaDoPrazoException extends AgendamentoException {

    public CancelamentoForaDoPrazoException(String mensagem) {
        super(mensagem);
    }
}