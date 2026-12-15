package br.edu.ifpa.saudecerta.auditoria.remoto;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import br.edu.ifpa.saudecerta.auditoria.api.Auditoria;
import br.edu.ifpa.saudecerta.auditoria.api.EventoDeAuditoria;
import br.edu.ifpa.saudecerta.auditoria.aplicacao.AuditoriaService;
import br.edu.ifpa.saudecerta.auditoria.aplicacao.LeituraDaTrilha;
import br.edu.ifpa.saudecerta.auditoria.config.AuditoriaAssincronaConfig;
import br.edu.ifpa.saudecerta.auditoria.modelo.RegistroDeAuditoria;

/**
 * PF-1 (ADR 0015): cliente HTTP do servico de auditoria. Implementa a MESMA porta
 * Auditoria usada pelos outros modulos, que nao mudaram nada.
 *
 * Ativo so com saudecerta.auditoria.modo=remoto. Se o servico estiver fora do ar:
 * timeout curto, uma nova tentativa e, por fim, gravacao no banco local (reserva).
 * Tudo isso roda fora da thread da requisicao (@Async).
 */
@Component
@Primary
@ConditionalOnProperty(name = "saudecerta.auditoria.modo", havingValue = "remoto")
public class AuditoriaRemota implements Auditoria, LeituraDaTrilha {

    public static final String CABECALHO_CHAVE = "X-Chave-Servico";
    static final int TENTATIVAS = 2;

    private static final Logger log = LoggerFactory.getLogger(AuditoriaRemota.class);

    private final RestClient http;
    private final AuditoriaService local;

    @Autowired
    public AuditoriaRemota(RestClient.Builder builder, AuditoriaService local,
            @Value("${saudecerta.auditoria.url:http://localhost:8081}") String url,
            @Value("${saudecerta.auditoria.chave:troque-esta-chave}") String chave,
            @Value("${saudecerta.auditoria.timeout-ms:2000}") int timeoutMs) {
        this(builder.baseUrl(url).defaultHeader(CABECALHO_CHAVE, chave).requestFactory(fabrica(timeoutMs)).build(),
                local);
    }

    /** Usado nos testes, com um RestClient falso. */
    AuditoriaRemota(RestClient http, AuditoriaService local) {
        this.http = http;
        this.local = local;
    }

    private static SimpleClientHttpRequestFactory fabrica(int timeoutMs) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(timeoutMs);
        fabrica.setReadTimeout(timeoutMs);
        return fabrica;
    }

    @Override
    @Async(AuditoriaAssincronaConfig.EXECUTOR)
    public void registrar(EventoDeAuditoria evento) {
        for (int tentativa = 1; tentativa <= TENTATIVAS; tentativa++) {
            try {
                http.post().uri("/eventos").contentType(MediaType.APPLICATION_JSON).body(evento)
                        .retrieve().toBodilessEntity();
                return;
            } catch (RestClientException e) {
                log.warn("Servico de auditoria indisponivel (tentativa {}/{}): {}", tentativa, TENTATIVAS,
                        e.getMessage());
            }
        }
        log.warn("Evento {} gravado no banco local como reserva.", evento.acao());
        local.registrar(evento);
    }

    @Override
    public List<RegistroDeAuditoria> recentes(Long pacienteId) {
        try {
            RegistroRemoto[] registros = http.get()
                    .uri(u -> u.path("/eventos").queryParamIfPresent("pacienteId", Optional.ofNullable(pacienteId))
                            .build())
                    .retrieve().body(RegistroRemoto[].class);
            return registros == null ? List.of() : Arrays.stream(registros).map(RegistroRemoto::paraRegistro).toList();
        } catch (RestClientException e) {
            log.warn("Servico de auditoria indisponivel na leitura; mostrando a trilha local: {}", e.getMessage());
            return local.recentes(pacienteId);
        }
    }

    /** Formato devolvido pelo servico (GET /eventos). */
    record RegistroRemoto(LocalDateTime quando, String usuario, String perfil, String acao, String recurso,
            Long recursoId, Long pacienteId, String detalhe) {

        RegistroDeAuditoria paraRegistro() {
            return new RegistroDeAuditoria(quando, usuario, perfil, acao, recurso, recursoId, pacienteId, detalhe);
        }
    }
}
