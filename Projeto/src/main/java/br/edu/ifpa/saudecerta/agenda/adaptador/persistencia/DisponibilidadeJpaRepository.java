package br.edu.ifpa.saudecerta.agenda.adaptador.persistencia;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DisponibilidadeJpaRepository extends JpaRepository<DisponibilidadeJpa, Long> {

    List<DisponibilidadeJpa> findByProfissionalIdOrderByDiaSemanaAscHoraInicioAsc(Long profissionalId);
}
