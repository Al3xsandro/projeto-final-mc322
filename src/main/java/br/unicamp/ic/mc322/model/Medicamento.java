package br.unicamp.ic.mc322.model;

public class Medicamento {

    private String nome;
    private String instrucoes;
    private boolean disponivelSus;

    public Medicamento() {
    }

    public Medicamento(String nome, String instrucoes, boolean disponivelSus) {
        this.nome = nome;
        this.instrucoes = instrucoes;
        this.disponivelSus = disponivelSus;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getInstrucoes() {
        return instrucoes;
    }

    public void setInstrucoes(String instrucoes) {
        this.instrucoes = instrucoes;
    }

    public boolean estaDisponivelNoSus() {
        return disponivelSus;
    }

    public void setDisponivelSus(boolean disponivelSus) {
        this.disponivelSus = disponivelSus;
    }
}