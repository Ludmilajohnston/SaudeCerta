package br.edu.ifpa.saudecerta.agenda.aplicacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.ifpa.saudecerta.auditoria.api.EventoDeAuditoria;
import br.edu.ifpa.saudecerta.cadastro.api.CadastroFachada;
import br.edu.ifpa.saudecerta.cadastro.api.PacienteResumo;
import br.edu.ifpa.saudecerta.cadastro.api.ProfissionalResumo;
import br.edu.ifpa.saudecerta.compartilhado.erro.AcessoNegadoException;
import br.edu.ifpa.saudecerta.compartilhado.erro.ConflitoException;
import br.edu.ifpa.saudecerta.compartilhado.erro.RegraDeNegocioException;
import br.edu.ifpa.saudecerta.seguranca.api.Perfil;
import br.edu.ifpa.saudecerta.seguranca.api.UsuarioLogado;

/** RF03: a agenda respeita a disponibilidade do profissional. Sem Spring e sem banco. */
class DisponibilidadeAgendaTest {

    private static final LocalDate TERCA = LocalDate.of(2026, 11, 24);

    private final Clock relogio = Clock.fixed(Instant.parse("2026-11-23T08:00:00Z"), ZoneOffset.UTC);
    private final UsuarioLogado admin = new UsuarioLogado("admin", "Admin", Perfil.ADMIN, null, null);
    private final UsuarioLogado recepcao = new UsuarioLogado("recepcao", "Recepcao", Perfil.RECEPCAO, null, null);
    private final UsuarioLogado outroProfissional = new UsuarioLogado("rafael", "Rafael", Perfil.PROFISSIONAL, 20L,
            null);

    private AgendaService service;
    private List<EventoDeAuditoria> eventos;

    @BeforeEach
    void preparar() {
        eventos = new ArrayList<>();
        CadastroFachada cadastro = mock(CadastroFachada.class);
        PacienteResumo paciente = new PacienteResumo(1L, "Paciente A", "00000000000", LocalDate.of(1990, 1, 1),
                null, true);
        ProfissionalResumo profissional = new ProfissionalResumo(10L, "Profissional A", "CRM-001",
                "Clinica Geral", true);
        when(cadastro.paciente(1L)).thenReturn(Optional.of(paciente));
        when(cadastro.profissional(10L)).thenReturn(Optional.of(profissional));
        when(cadastro.pacientes(anyCollection())).thenReturn(Map.of(1L, paciente));
        when(cadastro.profissionais(anyCollection())).thenReturn(Map.of(10L, profissional));

        service = new AgendaService(new ConsultaRepositorioEmMemoria(), cadastro, eventos::add, relogio,
                new DisponibilidadeRepositorioEmMemoria());
    }

    private void definirTercaATarde() {
        service.definirDisponibilidade(10L, DayOfWeek.TUESDAY, LocalTime.of(13, 0), LocalTime.of(17, 0), admin);
    }

    private void agendar(LocalDateTime inicio) {
        service.agendar(new NovaConsulta(1L, 10L, inicio, "teste"), recepcao);
    }

    @Test
    void semFaixasValeOHorarioDaClinica() {
        agendar(TERCA.atTime(9, 0));

        assertThat(service.horariosLivres(10L, TERCA)).hasSize(23);
    }

    @Test
    void recusaAgendamentoForaDaDisponibilidade() {
        definirTercaATarde();

        assertThatThrownBy(() -> agendar(TERCA.atTime(9, 0)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("disponibilidade");
    }

    @Test
    void aceitaAgendamentoDentroDaDisponibilidade() {
        definirTercaATarde();

        agendar(TERCA.atTime(14, 0));

        assertThat(eventos).extracting(EventoDeAuditoria::acao)
                .containsExactly("DISPONIBILIDADE_DEFINIDA", "CONSULTA_AGENDADA");
    }

    @Test
    void horariosLivresRespeitamAFaixa() {
        definirTercaATarde();

        assertThat(service.horariosLivres(10L, TERCA))
                .first().isEqualTo(LocalTime.of(13, 0));
        assertThat(service.horariosLivres(10L, TERCA))
                .hasSize(8)
                .last().isEqualTo(LocalTime.of(16, 30));
    }

    @Test
    void recusaFaixaSobreposta() {
        definirTercaATarde();

        assertThatThrownBy(() -> service.definirDisponibilidade(10L, DayOfWeek.TUESDAY, LocalTime.of(16, 0),
                LocalTime.of(18, 0), admin)).isInstanceOf(ConflitoException.class);
    }

    @Test
    void profissionalNaoAlteraAAgendaDeOutro() {
        assertThatThrownBy(() -> service.definirDisponibilidade(10L, DayOfWeek.TUESDAY, LocalTime.of(8, 0),
                LocalTime.of(12, 0), outroProfissional)).isInstanceOf(AcessoNegadoException.class);
    }
}
