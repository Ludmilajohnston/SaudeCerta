package br.edu.ifpa.saudecerta.agenda.adaptador.persistencia;

import java.time.DayOfWeek;
import java.time.LocalTime;

import br.edu.ifpa.saudecerta.agenda.dominio.Disponibilidade;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "disponibilidade")
public class DisponibilidadeJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long profissionalId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private DayOfWeek diaSemana;

    @Column(nullable = false)
    private LocalTime horaInicio;

    @Column(nullable = false)
    private LocalTime horaFim;

    protected DisponibilidadeJpa() {
    }

    static DisponibilidadeJpa de(Disponibilidade d) {
        DisponibilidadeJpa jpa = new DisponibilidadeJpa();
        jpa.id = d.getId();
        jpa.profissionalId = d.getProfissionalId();
        jpa.diaSemana = d.getDiaSemana();
        jpa.horaInicio = d.getHoraInicio();
        jpa.horaFim = d.getHoraFim();
        return jpa;
    }

    Disponibilidade paraDominio() {
        return Disponibilidade.reconstituir(id, profissionalId, diaSemana, horaInicio, horaFim);
    }
}
