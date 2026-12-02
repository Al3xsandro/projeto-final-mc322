package br.unicamp.ic.mc322.exception;

/**
 * Raiz das exceções do sistema de agendamento.
 * É lançada diretamente para erros do próprio agendamento
 * (dados incompletos, agendamento não encontrado).
 */
public class AgendamentoException extends RuntimeException {

    public AgendamentoException(String mensagem) {
        super(mensagem);
    }

    public AgendamentoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}