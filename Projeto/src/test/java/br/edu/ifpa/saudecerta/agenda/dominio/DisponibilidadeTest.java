package br.edu.ifpa.saudecerta.agenda.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.edu.ifpa.saudecerta.compartilhado.erro.RegraDeNegocioException;

/** RF03: regras da faixa de disponibilidade, testadas sem Spring e sem banco. */
class DisponibilidadeTest {

    private static final Disponibilidade TERCA_TARDE = Disponibilidade.criar(10L, DayOfWeek.TUESDAY,
            LocalTime.of(13, 0), LocalTime.of(17, 0));

    @Test
    @DisplayName("cobre consulta que cabe inteira na faixa")
    void cobreDentroDaFaixa() {
        assertThat(TERCA_TARDE.cobre(LocalDateTime.of(2026, 11, 24, 13, 0))).isTrue();
        assertThat(TERCA_TARDE.cobre(LocalDateTime.of(2026, 11, 24, 16, 30))).isTrue();
    }

    @Test
    @DisplayName("nao cobre fora do horario nem em outro dia")
    void naoCobreFora() {
        assertThat(TERCA_TARDE.cobre(LocalDateTime.of(2026, 11, 24, 9, 0))).isFalse();
        assertThat(TERCA_TARDE.cobre(LocalDateTime.of(2026, 11, 24, 17, 0))).isFalse();
        assertThat(TERCA_TARDE.cobre(LocalDateTime.of(2026, 11, 25, 14, 0))).isFalse();
    }

    @Test
    @DisplayName("recusa fim antes do inicio")
    void recusaFimAntesDoInicio() {
        assertThatThrownBy(() -> Disponibilidade.criar(10L, DayOfWeek.MONDAY, LocalTime.of(12, 0),
                LocalTime.of(8, 0))).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("recusa horario quebrado, domingo e fora do funcionamento")
    void recusaFaixasInvalidas() {
        assertThatThrownBy(() -> Disponibilidade.criar(10L, DayOfWeek.MONDAY, LocalTime.of(8, 15),
                LocalTime.of(12, 0))).isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(() -> Disponibilidade.criar(10L, DayOfWeek.SUNDAY, LocalTime.of(8, 0),
                LocalTime.of(12, 0))).isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(() -> Disponibilidade.criar(10L, DayOfWeek.MONDAY, LocalTime.of(6, 0),
                LocalTime.of(12, 0))).isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("detecta faixas sobrepostas no mesmo dia")
    void detectaSobreposicao() {
        Disponibilidade cruza = Disponibilidade.criar(10L, DayOfWeek.TUESDAY, LocalTime.of(16, 0),
                LocalTime.of(18, 0));
        Disponibilidade encosta = Disponibilidade.criar(10L, DayOfWeek.TUESDAY, LocalTime.of(17, 0),
                LocalTime.of(18, 0));

        assertThat(TERCA_TARDE.sobrepoe(cruza)).isTrue();
        assertThat(TERCA_TARDE.sobrepoe(encosta)).isFalse();
    }
}
