package br.unicamp.ic.mc322.strategy;

import br.unicamp.ic.mc322.model.HorarioDisponivel;
import br.unicamp.ic.mc322.model.Medico;

import java.time.DayOfWeek;

/** Busca médicos que atendem no dia da semana escolhido. */
public class BuscaPorDisponibilidade implements BuscaStrategy {

    private final DayOfWeek dia;

    public BuscaPorDisponibilidade(DayOfWeek dia) {
        this.dia = dia;
    }

    @Override
    public boolean corresponde(Medico medico) {
        // A tela envia null quando nenhum dia foi escolhido.
        if (dia == null) {
            return false;
        }
        for (HorarioDisponivel horario : medico.getAgenda().getHorariosDisponiveis()) {
            if (horario.getDiaDaSemana() == dia && horario.estaDisponivel()) {
                return true;
            }
        }
        return false;
    }
}