package br.edu.ifpa.saudecerta.prontuario.dominio;

import java.time.LocalDateTime;

import br.edu.ifpa.saudecerta.compartilhado.erro.RegraDeNegocioException;

/**
 * Solicitacao de exame (RF09). So existe vinculada a um atendimento (RN04).
 * Dominio puro: sem Spring e sem JPA.
 */
public class SolicitacaoDeExame {

    private final Long id;
    private final Long atendimentoId;
    private final String tipoExame;
    private final LocalDateTime solicitadoEm;
    private StatusExame status;

    private SolicitacaoDeExame(Long id, Long atendimentoId, String tipoExame, LocalDateTime solicitadoEm,
            StatusExame status) {
        this.id = id;
        this.atendimentoId = atendimentoId;
        this.tipoExame = tipoExame;
        this.solicitadoEm = solicitadoEm;
        this.status = status;
    }

    public static SolicitacaoDeExame solicitar(Long atendimentoId, String tipoExame, LocalDateTime agora) {
        if (atendimentoId == null) {
            throw new RegraDeNegocioException("A solicitação de exame precisa estar vinculada a um atendimento.");
        }
        if (tipoExame == null || tipoExame.isBlank()) {
            throw new RegraDeNegocioException("Informe o tipo de exame.");
        }
        if (tipoExame.trim().length() > 200) {
            throw new RegraDeNegocioException("O tipo de exame deve ter no máximo 200 caracteres.");
        }
        return new SolicitacaoDeExame(null, atendimentoId, tipoExame.trim(), agora, StatusExame.SOLICITADO);
    }

    /** Usado pelo adaptador de persistencia para recriar o objeto salvo. */
    public static SolicitacaoDeExame reconstituir(Long id, Long atendimentoId, String tipoExame,
            LocalDateTime solicitadoEm, StatusExame status) {
        return new SolicitacaoDeExame(id, atendimentoId, tipoExame, solicitadoEm, status);
    }

    public void alterarStatus(StatusExame novo) {
        if (novo == null || novo == StatusExame.SOLICITADO) {
            throw new RegraDeNegocioException("Informe REALIZADO ou CANCELADO.");
        }
        if (status != StatusExame.SOLICITADO) {
            throw new RegraDeNegocioException("Só é possível alterar um exame que ainda está SOLICITADO.");
        }
        status = novo;
    }

    public Long getId() { return id; }
    public Long getAtendimentoId() { return atendimentoId; }
    public String getTipoExame() { return tipoExame; }
    public LocalDateTime getSolicitadoEm() { return solicitadoEm; }
    public StatusExame getStatus() { return status; }
}
