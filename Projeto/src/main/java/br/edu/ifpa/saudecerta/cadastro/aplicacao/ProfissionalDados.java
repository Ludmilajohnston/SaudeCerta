package br.edu.ifpa.saudecerta.cadastro.aplicacao;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dados aceitos ao criar ou alterar um profissional.
 * RF02: especialidadeIds aceita uma ou mais especialidades. O campo antigo
 * especialidadeId continua aceito para nao quebrar quem ja usa a API.
 */
public record ProfissionalDados(
        @NotBlank(message = "Informe o nome") @Size(max = 120, message = "Nome com no máximo 120 caracteres") String nome,
        @NotBlank(message = "Informe o registro profissional") @Size(max = 30, message = "Registro com no máximo 30 caracteres") String registro,
        Long especialidadeId,
        List<Long> especialidadeIds,
        Boolean ativo) {

    /** Todas as especialidades informadas, sem repeticao. */
    public Set<Long> todasAsEspecialidades() {
        Set<Long> ids = new LinkedHashSet<>();
        if (especialidadeIds != null) {
            especialidadeIds.stream().filter(id -> id != null).forEach(ids::add);
        }
        if (especialidadeId != null) {
            ids.add(especialidadeId);
        }
        return ids;
    }
}
