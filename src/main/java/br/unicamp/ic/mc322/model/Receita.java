package br.unicamp.ic.mc322.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Receita {

    private String id;
    private String agendamentoId;
    private LocalDate dataEmissao;
    private List<Medicamento> medicamentos;

    public Receita() {
        this.medicamentos = new ArrayList<>();
    }

    public Receita(String id, String agendamentoId, LocalDate dataEmissao, List<Medicamento> medicamentos) {
        this.id = id;
        this.agendamentoId = agendamentoId;
        this.dataEmissao = dataEmissao;
        this.medicamentos = medicamentos;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAgendamentoId() {
        return agendamentoId;
    }

    public void setAgendamentoId(String agendamentoId) {
        this.agendamentoId = agendamentoId;
    }

    public LocalDate getDataEmissao() {
        return dataEmissao;
    }

    public void setDataEmissao(LocalDate dataEmissao) {
        this.dataEmissao = dataEmissao;
    }

    public List<Medicamento> getMedicamentos() {
        return medicamentos;
    }

    public void setMedicamentos(List<Medicamento> medicamentos) {
        this.medicamentos = medicamentos;
    }
}