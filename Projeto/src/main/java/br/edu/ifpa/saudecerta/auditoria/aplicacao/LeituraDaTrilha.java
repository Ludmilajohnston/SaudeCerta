package br.edu.ifpa.saudecerta.auditoria.aplicacao;

import java.util.List;

import br.edu.ifpa.saudecerta.auditoria.modelo.RegistroDeAuditoria;

/**
 * Leitura da trilha de auditoria. Implementada localmente (AuditoriaService) ou
 * pelo cliente do servico de auditoria (AuditoriaRemota, PF-1).
 */
public interface LeituraDaTrilha {

    /** Ultimos 200 registros; com pacienteId, apenas os que tocam aquele paciente. */
    List<RegistroDeAuditoria> recentes(Long pacienteId);
}
