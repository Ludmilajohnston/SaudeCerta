package br.edu.ifpa.saudecerta.agenda.aplicacao;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.edu.ifpa.saudecerta.agenda.dominio.Disponibilidade;

/** Implementacao em memoria da porta, para testar o caso de uso sem banco. */
class DisponibilidadeRepositorioEmMemoria implements DisponibilidadeRepositorio {

    private final List<Disponibilidade> faixas = new ArrayList<>();
    private long proximoId = 1;

    @Override
    public Disponibilidade salvar(Disponibilidade d) {
        Disponibilidade salva = Disponibilidade.reconstituir(proximoId++, d.getProfissionalId(), d.getDiaSemana(),
                d.getHoraInicio(), d.getHoraFim());
        faixas.add(salva);
        return salva;
    }

    @Override
    public Optional<Disponibilidade> buscarPorId(Long id) {
        return faixas.stream().filter(f -> f.getId().equals(id)).findFirst();
    }

    @Override
    public List<Disponibilidade> doProfissional(Long profissionalId) {
        return faixas.stream().filter(f -> f.getProfissionalId().equals(profissionalId)).toList();
    }

    @Override
    public void remover(Long id) {
        faixas.removeIf(f -> f.getId().equals(id));
    }
}
