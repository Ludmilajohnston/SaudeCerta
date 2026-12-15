package br.edu.ifpa.saudecerta.prontuario.aplicacao;

import java.time.LocalDateTime;

import br.edu.ifpa.saudecerta.prontuario.dominio.SolicitacaoDeExame;

public record ExameInfo(Long id, Long atendimentoId, String tipoExame, LocalDateTime solicitadoEm,
        String status) {

    public static ExameInfo de(SolicitacaoDeExame s) {
        return new ExameInfo(s.getId(), s.getAtendimentoId(), s.getTipoExame(), s.getSolicitadoEm(),
                s.getStatus().name());
    }
}
