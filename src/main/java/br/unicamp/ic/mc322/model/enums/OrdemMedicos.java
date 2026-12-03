package br.unicamp.ic.mc322.model.enums;

public enum OrdemMedicos {
    NOME("Nome (A-Z)"),
    MAIS_ATENDIMENTOS("Mais atendimentos realizados");

    private final String rotulo;

    OrdemMedicos(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}