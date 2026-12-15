package br.edu.ifpa.saudecerta.prontuario.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.edu.ifpa.saudecerta.compartilhado.erro.RegraDeNegocioException;

/** RF09 e RN04: regras da solicitacao de exame, testadas sem Spring e sem banco. */
class SolicitacaoDeExameTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 12, 15, 10, 0);

    @Test
    @DisplayName("nasce SOLICITADO e vinculado ao atendimento")
    void nasceSolicitado() {
        SolicitacaoDeExame exame = SolicitacaoDeExame.solicitar(1L, "  Hemograma completo ", AGORA);

        assertThat(exame.getStatus()).isEqualTo(StatusExame.SOLICITADO);
        assertThat(exame.getAtendimentoId()).isEqualTo(1L);
        assertThat(exame.getTipoExame()).isEqualTo("Hemograma completo");
    }

    @Test
    @DisplayName("RN04: nao existe sem atendimento")
    void exigeAtendimento() {
        assertThatThrownBy(() -> SolicitacaoDeExame.solicitar(null, "Hemograma", AGORA))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("recusa tipo de exame em branco")
    void recusaTipoEmBranco() {
        assertThatThrownBy(() -> SolicitacaoDeExame.solicitar(1L, "   ", AGORA))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("pode ser marcado como REALIZADO")
    void marcaRealizado() {
        SolicitacaoDeExame exame = SolicitacaoDeExame.solicitar(1L, "Glicemia", AGORA);

        exame.alterarStatus(StatusExame.REALIZADO);

        assertThat(exame.getStatus()).isEqualTo(StatusExame.REALIZADO);
    }

    @Test
    @DisplayName("exame cancelado ou realizado nao muda mais")
    void naoAlteraDepoisDeConcluido() {
        SolicitacaoDeExame exame = SolicitacaoDeExame.solicitar(1L, "Glicemia", AGORA);
        exame.alterarStatus(StatusExame.CANCELADO);

        assertThatThrownBy(() -> exame.alterarStatus(StatusExame.REALIZADO))
                .isInstanceOf(RegraDeNegocioException.class);
    }
}
