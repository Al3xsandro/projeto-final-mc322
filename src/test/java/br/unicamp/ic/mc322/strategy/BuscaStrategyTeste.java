package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.model.Agenda;
import br.unicamp.ic.mc322.model.Especialidade;
import br.unicamp.ic.mc322.model.Exame;
import br.unicamp.ic.mc322.model.HorarioDisponivel;
import br.unicamp.ic.mc322.model.Medico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuscaStrategyTeste {

    private Medico medico;

    @BeforeEach
    void criarMedico() {
        medico = new Medico(null, "Carla Souza", null, null, null, null, "CRM-9", null);
        medico.getEspecialidades().add(new Especialidade(null, "Cardiologia", null));
        medico.getExamesOferecidos().add(new Exame(null, "Eletrocardiograma", null));
        Agenda agenda = new Agenda(medico);
        agenda.getHorariosDisponiveis().add(new HorarioDisponivel(
                null, DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), true));
        medico.setAgenda(agenda);
    }

    @Test
    void buscaPorNomeIgnoraMaiusculas() {
        assertTrue(new BuscaPorNome("carla").corresponde(medico));
        assertFalse(new BuscaPorNome("joão").corresponde(medico));
    }

    @Test
    void buscaPorEspecialidade() {
        assertTrue(new BuscaPorEspecialidade("cardio").corresponde(medico));
        assertFalse(new BuscaPorEspecialidade("pediatria").corresponde(medico));
    }

    @Test
    void buscaPorExame() {
        assertTrue(new BuscaPorExame("eletro").corresponde(medico));
        assertFalse(new BuscaPorExame("raio-x").corresponde(medico));
    }

    @Test
    void buscaPorDisponibilidade() {
        assertTrue(new BuscaPorDisponibilidade(DayOfWeek.TUESDAY).corresponde(medico));
        assertFalse(new BuscaPorDisponibilidade(DayOfWeek.FRIDAY).corresponde(medico));
    }

    @Test
    void termoVazioAceitaTodos() {
        assertTrue(new BuscaPorEspecialidade("  ").corresponde(medico));
    }
}