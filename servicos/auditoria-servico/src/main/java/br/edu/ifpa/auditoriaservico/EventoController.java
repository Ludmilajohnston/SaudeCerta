package br.edu.ifpa.auditoriaservico;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

/**
 * API do servico de auditoria.
 * So aceita chamadas com a chave compartilhada no cabecalho X-Chave-Servico.
 */
@RestController
public class EventoController {

    public static final String CABECALHO_CHAVE = "X-Chave-Servico";

    private final EventoRepository eventos;
    private final String chave;

    public EventoController(EventoRepository eventos, @Value("${auditoria.chave}") String chave) {
        this.eventos = eventos;
        this.chave = chave;
    }

    @PostMapping("/eventos")
    @ResponseStatus(HttpStatus.CREATED)
    public Evento registrar(@RequestHeader(value = CABECALHO_CHAVE, required = false) String chaveInformada,
            @Valid @RequestBody NovoEvento evento) {
        exigirChave(chaveInformada);
        return eventos.save(new Evento(LocalDateTime.now(), evento));
    }

    /** Ultimos 200 eventos; com pacienteId, apenas os que tocam aquele paciente. */
    @GetMapping("/eventos")
    public List<Evento> listar(@RequestHeader(value = CABECALHO_CHAVE, required = false) String chaveInformada,
            @RequestParam(required = false) Long pacienteId) {
        exigirChave(chaveInformada);
        return pacienteId == null
                ? eventos.findTop200ByOrderByIdDesc()
                : eventos.findTop200ByPacienteIdOrderByIdDesc(pacienteId);
    }

    private void exigirChave(String chaveInformada) {
        if (!chave.equals(chaveInformada)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Chave de servico invalida.");
        }
    }
}
