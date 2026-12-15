package br.edu.ifpa.saudecerta.prontuario.aplicacao;

import java.util.List;
import java.util.Optional;

import br.edu.ifpa.saudecerta.prontuario.dominio.SolicitacaoDeExame;

/** PORTA DE SAIDA das solicitacoes de exame. */
public interface SolicitacaoDeExameRepositorio {

    SolicitacaoDeExame salvar(SolicitacaoDeExame solicitacao);

    Optional<SolicitacaoDeExame> buscarPorId(Long id);

    List<SolicitacaoDeExame> doAtendimento(Long atendimentoId);
}
