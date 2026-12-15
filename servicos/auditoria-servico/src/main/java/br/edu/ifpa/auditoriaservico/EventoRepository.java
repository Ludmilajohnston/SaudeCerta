package br.edu.ifpa.auditoriaservico;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    List<Evento> findTop200ByOrderByIdDesc();

    List<Evento> findTop200ByPacienteIdOrderByIdDesc(Long pacienteId);
}
