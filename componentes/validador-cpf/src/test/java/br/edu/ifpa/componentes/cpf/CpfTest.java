package br.edu.ifpa.componentes.cpf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CpfTest {

    @Test
    void aceitaCpfValidoComOuSemMascara() {
        assertTrue(Cpf.valido("15881399803"));
        assertTrue(Cpf.valido("158.813.998-03"));
    }

    @Test
    void recusaDigitoVerificadorErrado() {
        assertFalse(Cpf.valido("15881399804"));
    }

    @Test
    void recusaSequenciasRepetidasETamanhoErrado() {
        assertFalse(Cpf.valido("11111111111"));
        assertFalse(Cpf.valido("1588139980"));
        assertFalse(Cpf.valido(null));
    }

    @Test
    void formataComMascara() {
        assertEquals("158.813.998-03", Cpf.formatar("15881399803"));
    }

    @Test
    void limpaMascaraENulo() {
        assertEquals("15881399803", Cpf.limpar("158.813.998-03"));
        assertEquals("", Cpf.limpar(null));
    }
}
