package br.edu.ifpa.saudecerta.agenda.aplicacao;

import java.util.List;
import java.util.Optional;

import br.edu.ifpa.saudecerta.agenda.dominio.Disponibilidade;

/** PORTA DE SAIDA das faixas de disponibilidade dos profissionais (RF03). */
public interface DisponibilidadeRepositorio {

    Disponibilidade salvar(Disponibilidade disponibilidade);

    Optional<Disponibilidade> buscarPorId(Long id);

    List<Disponibilidade> doProfissional(Long profissionalId);

    void remover(Long id);

    /** Repositorio sem nenhuma faixa: vale o horario geral da clinica. Util em testes. */
    static DisponibilidadeRepositorio vazio() {
        return new DisponibilidadeRepositorio() {
            @Override
            public Disponibilidade salvar(Disponibilidade d) {
                throw new UnsupportedOperationException("Repositório de disponibilidade vazio.");
            }

            @Override
            public Optional<Disponibilidade> buscarPorId(Long id) {
                return Optional.empty();
            }

            @Override
            public List<Disponibilidade> doProfissional(Long profissionalId) {
                return List.of();
            }

            @Override
            public void remover(Long id) {
            }
        };
    }
}
