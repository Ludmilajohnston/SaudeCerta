package br.edu.ifpa.exemplos.cpf;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class VerificadorCpfTest {

    @Test
    void usaOComponenteParaValidarEFormatar() {
        assertEquals("158.813.998-03 -> valido", VerificadorCpf.verificar("15881399803"));
        assertEquals("11111111111 -> invalido", VerificadorCpf.verificar("11111111111"));
    }
}
