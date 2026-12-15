package br.edu.ifpa.auditoriaservico;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:auditoria-teste;DB_CLOSE_DELAY=-1",
        "auditoria.chave=chave-teste" })
@AutoConfigureMockMvc
class EventoControllerTest {

    private static final String EVENTO = """
            {"usuario":"ana","perfil":"PROFISSIONAL","acao":"PRONTUARIO_LIDO",
             "recurso":"Prontuário","recursoId":7,"pacienteId":7,"detalhe":"Leitura do histórico"}
            """;

    @Autowired
    private MockMvc mvc;

    @Test
    void registraEConsultaPorPaciente() throws Exception {
        mvc.perform(post("/eventos").header(EventoController.CABECALHO_CHAVE, "chave-teste")
                .contentType(MediaType.APPLICATION_JSON).content(EVENTO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quando").exists());

        mvc.perform(get("/eventos").param("pacienteId", "7").header(EventoController.CABECALHO_CHAVE, "chave-teste"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].acao").value("PRONTUARIO_LIDO"))
                .andExpect(jsonPath("$[0].usuario").value("ana"));
    }

    @Test
    void recusaSemAChave() throws Exception {
        mvc.perform(post("/eventos").contentType(MediaType.APPLICATION_JSON).content(EVENTO))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/eventos").header(EventoController.CABECALHO_CHAVE, "errada"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void recusaEventoSemAcao() throws Exception {
        mvc.perform(post("/eventos").header(EventoController.CABECALHO_CHAVE, "chave-teste")
                .contentType(MediaType.APPLICATION_JSON).content("{\"usuario\":\"ana\"}"))
                .andExpect(status().isBadRequest());
    }
}
