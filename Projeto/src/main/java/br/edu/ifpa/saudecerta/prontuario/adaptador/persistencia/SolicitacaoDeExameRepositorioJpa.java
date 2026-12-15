package br.edu.ifpa.saudecerta.prontuario.adaptador.persistencia;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import br.edu.ifpa.saudecerta.prontuario.aplicacao.SolicitacaoDeExameRepositorio;
import br.edu.ifpa.saudecerta.prontuario.dominio.SolicitacaoDeExame;

/** ADAPTADOR DE SAIDA: implementa a porta usando Spring Data JPA. */
@Component
public class SolicitacaoDeExameRepositorioJpa implements SolicitacaoDeExameRepositorio {

    private final SolicitacaoDeExameJpaRepository jpa;

    public SolicitacaoDeExameRepositorioJpa(SolicitacaoDeExameJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public SolicitacaoDeExame salvar(SolicitacaoDeExame solicitacao) {
        return jpa.save(SolicitacaoDeExameJpa.de(solicitacao)).paraDominio();
    }

    @Override
    public Optional<SolicitacaoDeExame> buscarPorId(Long id) {
        return jpa.findById(id).map(SolicitacaoDeExameJpa::paraDominio);
    }

    @Override
    public List<SolicitacaoDeExame> doAtendimento(Long atendimentoId) {
        return jpa.findByAtendimentoIdOrderByIdAsc(atendimentoId).stream()
                .map(SolicitacaoDeExameJpa::paraDominio)
                .toList();
    }
}
