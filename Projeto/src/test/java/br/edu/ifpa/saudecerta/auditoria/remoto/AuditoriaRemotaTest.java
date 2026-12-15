package br.edu.ifpa.saudecerta.auditoria.remoto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import br.edu.ifpa.saudecerta.auditoria.api.EventoDeAuditoria;
import br.edu.ifpa.saudecerta.auditoria.aplicacao.AuditoriaService;
import br.edu.ifpa.saudecerta.auditoria.modelo.RegistroDeAuditoria;

/** PF-1: o cliente do servico de auditoria, com o servico simulado (sem subir processo). */
class AuditoriaRemotaTest {

    private static final String URL = "http://auditoria.teste";
    private static final EventoDeAuditoria EVENTO = new EventoDeAuditoria("ana", "PROFISSIONAL",
            "PRONTUARIO_LIDO", "Prontuário", 7L, 7L, "Leitura do histórico");

    private MockRestServiceServer servico;
    private AuditoriaService local;
    private AuditoriaRemota remota;

    @BeforeEach
    void preparar() {
        RestClient.Builder builder = RestClient.builder().baseUrl(URL)
                .defaultHeader(AuditoriaRemota.CABECALHO_CHAVE, "chave-teste");
        servico = MockRestServiceServer.bindTo(builder).build();
        local = mock(AuditoriaService.class);
        remota = new AuditoriaRemota(builder.build(), local);
    }

    @Test
    @DisplayName("envia o evento ao servico com a chave")
    void enviaOEventoAoServico() {
        servico.expect(requestTo(URL + "/eventos"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(AuditoriaRemota.CABECALHO_CHAVE, "chave-teste"))
                .andExpect(jsonPath("$.acao").value("PRONTUARIO_LIDO"))
                .andRespond(withStatus(HttpStatus.CREATED));

        remota.registrar(EVENTO);

        servico.verify();
        verify(local, never()).registrar(EVENTO);
    }

    @Test
    @DisplayName("servico fora do ar: tenta de novo e grava no banco local")
    void servicoForaDoArGravaLocalmente() {
        servico.expect(ExpectedCount.times(AuditoriaRemota.TENTATIVAS), requestTo(URL + "/eventos"))
                .andRespond(withServerError());

        remota.registrar(EVENTO);

        servico.verify();
        verify(local).registrar(EVENTO);
    }

    @Test
    @DisplayName("le a trilha do servico")
    void leATrilhaDoServico() {
        servico.expect(requestTo(URL + "/eventos?pacienteId=7"))
                .andRespond(withSuccess("""
                        [{"id":1,"quando":"2026-12-15T10:00:00","usuario":"ana","perfil":"PROFISSIONAL",
                          "acao":"PRONTUARIO_LIDO","recurso":"Prontuário","recursoId":7,"pacienteId":7,
                          "detalhe":"Leitura do histórico"}]
                        """, MediaType.APPLICATION_JSON));

        List<RegistroDeAuditoria> trilha = remota.recentes(7L);

        assertThat(trilha).extracting(RegistroDeAuditoria::getAcao).containsExactly("PRONTUARIO_LIDO");
    }

    @Test
    @DisplayName("servico fora do ar na leitura: mostra a trilha local")
    void leituraComServicoForaDoAr() {
        servico.expect(requestTo(URL + "/eventos")).andRespond(withServerError());
        when(local.recentes(null)).thenReturn(List.of());

        assertThat(remota.recentes(null)).isEmpty();
        verify(local).recentes(null);
    }
}
