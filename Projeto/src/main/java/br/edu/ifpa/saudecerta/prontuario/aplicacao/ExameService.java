package br.edu.ifpa.saudecerta.prontuario.aplicacao;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpa.saudecerta.auditoria.api.Auditoria;
import br.edu.ifpa.saudecerta.auditoria.api.EventoDeAuditoria;
import br.edu.ifpa.saudecerta.compartilhado.erro.RecursoNaoEncontradoException;
import br.edu.ifpa.saudecerta.compartilhado.erro.RegraDeNegocioException;
import br.edu.ifpa.saudecerta.prontuario.dominio.Atendimento;
import br.edu.ifpa.saudecerta.prontuario.dominio.SolicitacaoDeExame;
import br.edu.ifpa.saudecerta.prontuario.dominio.StatusExame;
import br.edu.ifpa.saudecerta.seguranca.api.UsuarioLogado;

/** Casos de uso da solicitacao de exames (RF09, RN04). Toda operacao e auditada. */
@Service
@Transactional
public class ExameService {

    private final AtendimentoRepositorio atendimentos;
    private final SolicitacaoDeExameRepositorio exames;
    private final Auditoria auditoria;
    private final Clock relogio;

    public ExameService(AtendimentoRepositorio atendimentos, SolicitacaoDeExameRepositorio exames,
            Auditoria auditoria, Clock relogio) {
        this.atendimentos = atendimentos;
        this.exames = exames;
        this.auditoria = auditoria;
        this.relogio = relogio;
    }

    public ExameInfo solicitar(Long atendimentoId, String tipoExame, UsuarioLogado quem) {
        Atendimento atendimento = obterAtendimento(atendimentoId);
        atendimento.exigirResponsavel(quem.profissionalId());
        if (!atendimento.aberto()) {
            throw new RegraDeNegocioException("Atendimento finalizado não permite solicitar exames.");
        }
        SolicitacaoDeExame salva = exames.salvar(
                SolicitacaoDeExame.solicitar(atendimentoId, tipoExame, LocalDateTime.now(relogio)));
        auditar(quem, "EXAME_SOLICITADO", atendimento, "Exame solicitado: " + salva.getTipoExame());
        return ExameInfo.de(salva);
    }

    public List<ExameInfo> listar(Long atendimentoId, UsuarioLogado quem) {
        Atendimento atendimento = obterAtendimento(atendimentoId);
        List<ExameInfo> resultado = exames.doAtendimento(atendimentoId).stream().map(ExameInfo::de).toList();
        auditar(quem, "EXAME_LIDO", atendimento, "Leitura das solicitações de exame");
        return resultado;
    }

    public ExameInfo alterarStatus(Long atendimentoId, Long exameId, String status, UsuarioLogado quem) {
        Atendimento atendimento = obterAtendimento(atendimentoId);
        atendimento.exigirResponsavel(quem.profissionalId());
        SolicitacaoDeExame exame = exames.buscarPorId(exameId)
                .filter(e -> e.getAtendimentoId().equals(atendimentoId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Exame " + exameId + " não encontrado."));
        exame.alterarStatus(converter(status));
        SolicitacaoDeExame salva = exames.salvar(exame);
        auditar(quem, "EXAME_ATUALIZADO", atendimento,
                "Exame " + salva.getTipoExame() + " marcado como " + salva.getStatus());
        return ExameInfo.de(salva);
    }

    private static StatusExame converter(String status) {
        try {
            return StatusExame.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (RuntimeException e) {
            throw new RegraDeNegocioException("Status inválido. Use REALIZADO ou CANCELADO.");
        }
    }

    private Atendimento obterAtendimento(Long id) {
        return atendimentos.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atendimento " + id + " não encontrado."));
    }

    private void auditar(UsuarioLogado quem, String acao, Atendimento atendimento, String detalhe) {
        auditoria.registrar(new EventoDeAuditoria(quem.login(), quem.perfil().name(), acao, "Atendimento",
                atendimento.getId(), atendimento.getPacienteId(), detalhe));
    }
}
