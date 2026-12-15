package br.edu.ifpa.saudecerta.prontuario.aplicacao;

import java.util.List;
import java.util.Optional;

import br.edu.ifpa.saudecerta.prontuario.dominio.SolicitacaoDeExame;

/** PORTA DE SAIDA das solicitacoes de exame. */
public interface SolicitacaoDeExameRepositorio {

    SolicitacaoDeExame salvar(SolicitacaoDeExame solicitacao);

    Optional<SolicitacaoDeExame> buscarPorId(Long id);

    List<SolicitacaoDeExame> doAtendimento(Long atendimentoId);

    /** Repositorio sem nenhum exame. Util em testes que nao tratam de exames. */
    static SolicitacaoDeExameRepositorio vazio() {
        return new SolicitacaoDeExameRepositorio() {
            @Override
            public SolicitacaoDeExame salvar(SolicitacaoDeExame solicitacao) {
                throw new UnsupportedOperationException("Repositório de exames vazio.");
            }

            @Override
            public Optional<SolicitacaoDeExame> buscarPorId(Long id) {
                return Optional.empty();
            }

            @Override
            public List<SolicitacaoDeExame> doAtendimento(Long atendimentoId) {
                return List.of();
            }
        };
    }
}
