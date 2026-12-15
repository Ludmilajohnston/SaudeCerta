package br.edu.ifpa.auditoriaservico;

import jakarta.validation.constraints.NotBlank;

/** Contrato de entrada: os mesmos campos do EventoDeAuditoria do monolito. */
public record NovoEvento(String usuario, String perfil, @NotBlank(message = "Informe a acao") String acao,
        String recurso, Long recursoId, Long pacienteId, String detalhe) {
}
