package br.edu.ifpa.saudecerta.cadastro.web;

import java.util.List;

import br.edu.ifpa.saudecerta.cadastro.modelo.Especialidade;
import br.edu.ifpa.saudecerta.cadastro.modelo.Profissional;

/**
 * especialidadeIds/especialidades: a lista completa (RF02).
 * especialidade: os nomes juntos, para as telas que mostram um texto so.
 */
public record ProfissionalResposta(Long id, String nome, String registro, List<Long> especialidadeIds,
        List<String> especialidades, String especialidade, boolean ativo) {

    public static ProfissionalResposta de(Profissional p) {
        return new ProfissionalResposta(p.getId(), p.getNome(), p.getRegistro(),
                p.getEspecialidades().stream().map(Especialidade::getId).toList(),
                p.getEspecialidades().stream().map(Especialidade::getNome).toList(),
                p.nomesDasEspecialidades(), p.isAtivo());
    }
}
