package br.edu.ifpa.saudecerta.agenda.aplicacao;

import java.time.DayOfWeek;
import java.time.LocalTime;

import br.edu.ifpa.saudecerta.agenda.dominio.Disponibilidade;

public record DisponibilidadeInfo(Long id, Long profissionalId, DayOfWeek diaSemana, LocalTime horaInicio,
        LocalTime horaFim) {

    public static DisponibilidadeInfo de(Disponibilidade d) {
        return new DisponibilidadeInfo(d.getId(), d.getProfissionalId(), d.getDiaSemana(), d.getHoraInicio(),
                d.getHoraFim());
    }
}
