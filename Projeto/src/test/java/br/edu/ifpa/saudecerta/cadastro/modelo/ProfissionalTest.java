package br.edu.ifpa.saudecerta.cadastro.modelo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.edu.ifpa.saudecerta.compartilhado.erro.RegraDeNegocioException;

/** RF02: um profissional tem uma ou mais especialidades; nao salva sem nenhuma. */
class ProfissionalTest {

    private final Especialidade clinica = new Especialidade("Clínica Geral");
    private final Especialidade cardio = new Especialidade("Cardiologia");

    @Test
    @DisplayName("aceita mais de uma especialidade")
    void aceitaVariasEspecialidades() {
        Profissional rafael = new Profissional("Dr. Rafael", "CRM-PA 1", cardio, clinica);

        assertThat(rafael.getEspecialidades()).hasSize(2);
        assertThat(rafael.nomesDasEspecialidades()).isEqualTo("Cardiologia, Clínica Geral");
    }

    @Test
    @DisplayName("nao cria sem especialidade")
    void recusaSemEspecialidade() {
        assertThatThrownBy(() -> new Profissional("Dr. Rafael", "CRM-PA 1", List.of()))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("ao menos uma");
    }

    @Test
    @DisplayName("nao altera para nenhuma especialidade")
    void recusaAlterarParaNenhuma() {
        Profissional ana = new Profissional("Dra. Ana", "CRM-PA 2", clinica);

        assertThatThrownBy(() -> ana.atualizar("Dra. Ana", "CRM-PA 2", List.of(), true))
                .isInstanceOf(RegraDeNegocioException.class);
        assertThat(ana.getEspecialidades()).containsExactly(clinica);
    }

    @Test
    @DisplayName("troca as especialidades ao alterar")
    void trocaEspecialidades() {
        Profissional ana = new Profissional("Dra. Ana", "CRM-PA 2", clinica);

        ana.atualizar("Dra. Ana", "CRM-PA 2", List.of(clinica, cardio), true);

        assertThat(ana.getEspecialidades()).containsExactlyInAnyOrder(clinica, cardio);
    }
}
