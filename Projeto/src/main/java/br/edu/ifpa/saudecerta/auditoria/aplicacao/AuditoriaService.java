package br.edu.ifpa.saudecerta.auditoria.aplicacao;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpa.saudecerta.auditoria.api.Auditoria;
import br.edu.ifpa.saudecerta.auditoria.api.EventoDeAuditoria;
import br.edu.ifpa.saudecerta.auditoria.config.AuditoriaAssincronaConfig;
import br.edu.ifpa.saudecerta.auditoria.modelo.RegistroDeAuditoria;
import br.edu.ifpa.saudecerta.auditoria.persistencia.RegistroDeAuditoriaRepository;

/**
 * Auditoria ASSINCRONA (ADR 0013), gravada no mesmo banco em transacao propria.
 *
 * REQUIRES_NEW: o registro e gravado em transacao propria. Se a operacao de
 * negocio falhar e sofrer rollback, a trilha permanece - tentativas tambem
 * interessam. Com @Async a gravacao roda fora da requisicao; no modo remoto
 * (ADR 0015) esta classe vira a reserva local do servico de auditoria.
 */
@Service
public class AuditoriaService implements Auditoria, LeituraDaTrilha {

    private final RegistroDeAuditoriaRepository registros;
    private final Clock relogio;

    public AuditoriaService(RegistroDeAuditoriaRepository registros, Clock relogio) {
        this.registros = registros;
        this.relogio = relogio;
    }

    @Override
    @Async(AuditoriaAssincronaConfig.EXECUTOR)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(EventoDeAuditoria evento) {
        registros.save(new RegistroDeAuditoria(LocalDateTime.now(relogio), limitar(evento.usuario(), 60),
                evento.perfil(), evento.acao(), evento.recurso(), evento.recursoId(), evento.pacienteId(),
                limitar(evento.detalhe(), 300)));
    }

    @Transactional(readOnly = true)
    public List<RegistroDeAuditoria> recentes(Long pacienteId) {
        return pacienteId == null
                ? registros.findTop200ByOrderByIdDesc()
                : registros.findTop200ByPacienteIdOrderByIdDesc(pacienteId);
    }

    private static String limitar(String texto, int tamanho) {
        return texto == null || texto.length() <= tamanho ? texto : texto.substring(0, tamanho);
    }
}
