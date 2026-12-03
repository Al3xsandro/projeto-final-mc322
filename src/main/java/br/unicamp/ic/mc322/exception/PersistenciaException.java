package br.unicamp.ic.mc322.exception;

/** Falha ao ler ou gravar os arquivos de dados. */
public class PersistenciaException extends AgendamentoException {

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}