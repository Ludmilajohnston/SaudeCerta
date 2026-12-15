package br.edu.ifpa.saudecerta.agenda.adaptador.web;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpa.saudecerta.agenda.aplicacao.AgendaService;
import br.edu.ifpa.saudecerta.agenda.aplicacao.DisponibilidadeInfo;
import br.edu.ifpa.saudecerta.seguranca.api.UsuarioAtual;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * ADAPTADOR DE ENTRADA da disponibilidade dos profissionais (RF03).
 * Leitura: admin, recepcao e profissional. Alteracao: admin ou o proprio profissional.
 */
@RestController
public class DisponibilidadeController {

    public record NovaFaixa(
            @NotNull(message = "Informe o dia da semana (ex.: MONDAY)") DayOfWeek diaSemana,
            @NotNull(message = "Informe a hora de início") LocalTime horaInicio,
            @NotNull(message = "Informe a hora de fim") LocalTime horaFim) {
    }

    private final AgendaService agenda;

    public DisponibilidadeController(AgendaService agenda) {
        this.agenda = agenda;
    }

    @GetMapping("/api/profissionais/{id}/disponibilidade")
    public List<DisponibilidadeInfo> listar(@PathVariable Long id) {
        return agenda.disponibilidadeDo(id);
    }

    @PostMapping("/api/profissionais/{id}/disponibilidade")
    @ResponseStatus(HttpStatus.CREATED)
    public DisponibilidadeInfo definir(@PathVariable Long id, @Valid @RequestBody NovaFaixa faixa,
            @AuthenticationPrincipal Jwt token) {
        return agenda.definirDisponibilidade(id, faixa.diaSemana(), faixa.horaInicio(), faixa.horaFim(),
                UsuarioAtual.de(token));
    }

    @DeleteMapping("/api/profissionais/{id}/disponibilidade/{faixaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id, @PathVariable Long faixaId, @AuthenticationPrincipal Jwt token) {
        agenda.removerDisponibilidade(id, faixaId, UsuarioAtual.de(token));
    }
}
