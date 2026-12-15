package br.edu.ifpa.saudecerta.prontuario.adaptador.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpa.saudecerta.prontuario.aplicacao.ExameInfo;
import br.edu.ifpa.saudecerta.prontuario.aplicacao.ExameService;
import br.edu.ifpa.saudecerta.seguranca.api.UsuarioAtual;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

/** ADAPTADOR DE ENTRADA das solicitacoes de exame (RF09). Rotas sob /api/atendimentos: so PROFISSIONAL. */
@RestController
public class ExameController {

    public record NovaSolicitacao(@NotBlank(message = "Informe o tipo de exame") String tipoExame) {
    }

    public record NovoStatus(@NotBlank(message = "Informe o status") String status) {
    }

    private final ExameService exames;

    public ExameController(ExameService exames) {
        this.exames = exames;
    }

    @GetMapping("/api/atendimentos/{id}/exames")
    public List<ExameInfo> listar(@PathVariable Long id, @AuthenticationPrincipal Jwt token) {
        return exames.listar(id, UsuarioAtual.de(token));
    }

    @PostMapping("/api/atendimentos/{id}/exames")
    @ResponseStatus(HttpStatus.CREATED)
    public ExameInfo solicitar(@PathVariable Long id, @Valid @RequestBody NovaSolicitacao dados,
            @AuthenticationPrincipal Jwt token) {
        return exames.solicitar(id, dados.tipoExame(), UsuarioAtual.de(token));
    }

    @PatchMapping("/api/atendimentos/{id}/exames/{exameId}")
    public ExameInfo alterarStatus(@PathVariable Long id, @PathVariable Long exameId,
            @Valid @RequestBody NovoStatus dados, @AuthenticationPrincipal Jwt token) {
        return exames.alterarStatus(id, exameId, dados.status(), UsuarioAtual.de(token));
    }
}
