package br.edu.ifpa.saudecerta.agenda.dominio;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

import br.edu.ifpa.saudecerta.compartilhado.erro.RegraDeNegocioException;

/**
 * Faixa de atendimento de um profissional em um dia da semana (RF03).
 * Ex.: Ana atende as tercas das 13:00 as 17:00. Dominio puro: sem Spring e sem JPA.
 */
public class Disponibilidade {

    private final Long id;
    private final Long profissionalId;
    private final DayOfWeek diaSemana;
    private final LocalTime horaInicio;
    private final LocalTime horaFim;

    private Disponibilidade(Long id, Long profissionalId, DayOfWeek diaSemana, LocalTime horaInicio,
            LocalTime horaFim) {
        this.id = id;
        this.profissionalId = profissionalId;
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }

    public static Disponibilidade criar(Long profissionalId, DayOfWeek diaSemana, LocalTime horaInicio,
            LocalTime horaFim) {
        if (profissionalId == null) {
            throw new RegraDeNegocioException("Informe o profissional.");
        }
        if (diaSemana == null || horaInicio == null || horaFim == null) {
            throw new RegraDeNegocioException("Informe o dia da semana, a hora de início e a hora de fim.");
        }
        if (diaSemana == DayOfWeek.SUNDAY) {
            throw new RegraDeNegocioException("A clínica não funciona aos domingos.");
        }
        if (!horaFim.isAfter(horaInicio)) {
            throw new RegraDeNegocioException("A hora de fim deve ser depois da hora de início.");
        }
        if (quebrado(horaInicio) || quebrado(horaFim)) {
            throw new RegraDeNegocioException("Use horários cheios ou meia hora (ex.: 08:00, 13:30).");
        }
        if (horaInicio.isBefore(Consulta.ABERTURA) || horaFim.isAfter(Consulta.FECHAMENTO)) {
            throw new RegraDeNegocioException("A faixa deve ficar dentro do funcionamento da clínica (07:00 às 19:00).");
        }
        return new Disponibilidade(null, profissionalId, diaSemana, horaInicio, horaFim);
    }

    /** Usado pelo adaptador de persistencia para recriar o objeto salvo. */
    public static Disponibilidade reconstituir(Long id, Long profissionalId, DayOfWeek diaSemana,
            LocalTime horaInicio, LocalTime horaFim) {
        return new Disponibilidade(id, profissionalId, diaSemana, horaInicio, horaFim);
    }

    /** A consulta que comeca em "inicio" cabe inteira nesta faixa? */
    public boolean cobre(LocalDateTime inicio) {
        LocalTime hora = inicio.toLocalTime();
        LocalTime fimDaConsulta = hora.plusMinutes(Consulta.DURACAO_MINUTOS);
        return inicio.getDayOfWeek() == diaSemana
                && !hora.isBefore(horaInicio)
                && !fimDaConsulta.isAfter(horaFim)
                && fimDaConsulta.isAfter(hora);
    }

    /** Duas faixas do mesmo dia que se cruzam. */
    public boolean sobrepoe(Disponibilidade outra) {
        return diaSemana == outra.diaSemana
                && horaInicio.isBefore(outra.horaFim)
                && outra.horaInicio.isBefore(horaFim);
    }

    private static boolean quebrado(LocalTime hora) {
        return hora.getSecond() != 0 || hora.getNano() != 0
                || hora.getMinute() % Consulta.DURACAO_MINUTOS != 0;
    }

    public Long getId() { return id; }
    public Long getProfissionalId() { return profissionalId; }
    public DayOfWeek getDiaSemana() { return diaSemana; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFim() { return horaFim; }
}
