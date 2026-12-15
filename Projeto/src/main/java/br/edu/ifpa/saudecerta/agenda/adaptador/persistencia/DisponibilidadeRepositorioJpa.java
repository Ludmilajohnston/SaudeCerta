package br.edu.ifpa.saudecerta.agenda.adaptador.persistencia;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import br.edu.ifpa.saudecerta.agenda.aplicacao.DisponibilidadeRepositorio;
import br.edu.ifpa.saudecerta.agenda.dominio.Disponibilidade;

/** ADAPTADOR DE SAIDA: implementa a porta de disponibilidade com Spring Data JPA. */
@Component
public class DisponibilidadeRepositorioJpa implements DisponibilidadeRepositorio {

    private final DisponibilidadeJpaRepository jpa;

    public DisponibilidadeRepositorioJpa(DisponibilidadeJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Disponibilidade salvar(Disponibilidade disponibilidade) {
        return jpa.save(DisponibilidadeJpa.de(disponibilidade)).paraDominio();
    }

    @Override
    public Optional<Disponibilidade> buscarPorId(Long id) {
        return jpa.findById(id).map(DisponibilidadeJpa::paraDominio);
    }

    @Override
    public List<Disponibilidade> doProfissional(Long profissionalId) {
        return jpa.findByProfissionalIdOrderByDiaSemanaAscHoraInicioAsc(profissionalId).stream()
                .map(DisponibilidadeJpa::paraDominio)
                .toList();
    }

    @Override
    public void remover(Long id) {
        jpa.deleteById(id);
    }
}
