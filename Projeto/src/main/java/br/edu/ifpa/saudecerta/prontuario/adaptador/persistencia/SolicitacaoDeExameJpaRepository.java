package br.edu.ifpa.saudecerta.prontuario.adaptador.persistencia;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitacaoDeExameJpaRepository extends JpaRepository<SolicitacaoDeExameJpa, Long> {

    List<SolicitacaoDeExameJpa> findByAtendimentoIdOrderByIdAsc(Long atendimentoId);
}
