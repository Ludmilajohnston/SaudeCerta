package br.edu.ifpa.saudecerta.prontuario.aplicacao;

import java.time.LocalDateTime;
import java.util.List;

public record AtendimentoInfo(
        Long id,
        Long consultaId,
        Long pacienteId,
        Long profissionalId,
        String profissional,
        String especialidade,
        LocalDateTime inicio,
        LocalDateTime fim,
        String queixaPrincipal,
        String evolucao,
        String conduta,
        String status,
        List<PrescricaoInfo> prescricoes,
        List<ExameInfo> exames) {
}
