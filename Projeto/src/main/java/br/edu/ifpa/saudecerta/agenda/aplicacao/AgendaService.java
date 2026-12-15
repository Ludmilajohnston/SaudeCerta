package br.edu.ifpa.saudecerta.agenda.aplicacao;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.DayOfWeek;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpa.saudecerta.agenda.api.AgendaFachada;
import br.edu.ifpa.saudecerta.agenda.api.ConsultaInfo;
import br.edu.ifpa.saudecerta.agenda.dominio.Consulta;
import br.edu.ifpa.saudecerta.agenda.dominio.Disponibilidade;
import br.edu.ifpa.saudecerta.auditoria.api.Auditoria;
import br.edu.ifpa.saudecerta.auditoria.api.EventoDeAuditoria;
import br.edu.ifpa.saudecerta.cadastro.api.CadastroFachada;
import br.edu.ifpa.saudecerta.cadastro.api.PacienteResumo;
import br.edu.ifpa.saudecerta.cadastro.api.ProfissionalResumo;
import br.edu.ifpa.saudecerta.compartilhado.erro.AcessoNegadoException;
import br.edu.ifpa.saudecerta.compartilhado.erro.ConflitoException;
import br.edu.ifpa.saudecerta.compartilhado.erro.RecursoNaoEncontradoException;
import br.edu.ifpa.saudecerta.compartilhado.erro.RegraDeNegocioException;
import br.edu.ifpa.saudecerta.seguranca.api.Perfil;
import br.edu.ifpa.saudecerta.seguranca.api.UsuarioLogado;

/**
 * Casos de uso da agenda. Esta camada ORQUESTRA: busca dados, chama o dominio
 * para decidir, salva e audita. As regras em si estao em Consulta.
 */
@Service
@Transactional
public class AgendaService implements AgendaFachada {

    private final ConsultaRepositorio consultas;
    private final CadastroFachada cadastro;
    private final Auditoria auditoria;
    private final Clock relogio;
    private final DisponibilidadeRepositorio disponibilidades;

    /** Sem faixas de disponibilidade: vale o horario geral da clinica (usado nos testes antigos). */
    public AgendaService(ConsultaRepositorio consultas, CadastroFachada cadastro, Auditoria auditoria,
            Clock relogio) {
        this(consultas, cadastro, auditoria, relogio, DisponibilidadeRepositorio.vazio());
    }

    @Autowired
    public AgendaService(ConsultaRepositorio consultas, CadastroFachada cadastro, Auditoria auditoria,
            Clock relogio, DisponibilidadeRepositorio disponibilidades) {
        this.consultas = consultas;
        this.cadastro = cadastro;
        this.auditoria = auditoria;
        this.relogio = relogio;
        this.disponibilidades = disponibilidades;
    }

    public ConsultaInfo agendar(NovaConsulta pedido, UsuarioLogado quem) {
        consultas.bloquearAgenda();

        PacienteResumo paciente = cadastro.paciente(pedido.pacienteId()).filter(PacienteResumo::ativo)
                .orElseThrow(() -> new RegraDeNegocioException("Paciente não encontrado ou inativo."));
        ProfissionalResumo profissional = cadastro.profissional(pedido.profissionalId())
                .filter(ProfissionalResumo::ativo)
                .orElseThrow(() -> new RegraDeNegocioException("Profissional não encontrado ou inativo."));

        Consulta nova = Consulta.agendar(paciente.id(), profissional.id(), pedido.inicio(), pedido.observacao(),
                LocalDateTime.now(relogio));
        exigirDisponibilidade(profissional.id(), nova.getInicio());

        LocalDate dia = nova.getInicio().toLocalDate();
        if (consultas.doProfissionalNoDia(profissional.id(), dia).stream().anyMatch(nova::conflitaCom)) {
            throw new ConflitoException(profissional.nome() + " já tem consulta nesse horário.");
        }
        if (consultas.doPacienteNoDia(paciente.id(), dia).stream().anyMatch(nova::conflitaCom)) {
            throw new ConflitoException(paciente.nome() + " já tem outra consulta nesse horário.");
        }

        Consulta salva = consultas.salvar(nova);
        auditar(quem, "CONSULTA_AGENDADA", salva, "Consulta com " + profissional.nome() + " em " + salva.getInicio());
        return detalhar(List.of(salva)).get(0);
    }

    public ConsultaInfo confirmarChegada(Long id, UsuarioLogado quem) {
        consultas.bloquearAgenda();

        Consulta consulta = obter(id);
        consulta.confirmarChegada();
        Consulta salva = consultas.salvar(consulta);
        auditar(quem, "CHEGADA_CONFIRMADA", salva, "Paciente aguardando atendimento");
        return detalhar(List.of(salva)).get(0);
    }

    public ConsultaInfo cancelar(Long id, String motivo, UsuarioLogado quem) {
        consultas.bloquearAgenda();

        Consulta consulta = obter(id);
        consulta.cancelar(motivo);
        Consulta salva = consultas.salvar(consulta);
        auditar(quem, "CONSULTA_CANCELADA", salva, "Motivo: " + salva.getMotivoCancelamento());
        return detalhar(List.of(salva)).get(0);
    }

    // ---- Portal do paciente (E3-4) ----

    /** Consultas do paciente logado. O id vem do token, nunca da URL. */
    @Transactional(readOnly = true)
    public List<ConsultaDoPortal> minhasConsultas(UsuarioLogado quem) {
        if (quem.pacienteId() == null) {
            return List.of();
        }
        return paraPortal(consultas.doPaciente(quem.pacienteId()));
    }

    /** O paciente cancela uma consulta futura sua. Consulta de outro paciente: 404, como se nao existisse. */
    public ConsultaDoPortal cancelarPeloPaciente(Long consultaId, String motivo, UsuarioLogado quem) {
        consultas.bloquearAgenda();

        Consulta consulta = consultas.buscarPorId(consultaId)
                .filter(c -> c.pertenceA(quem.pacienteId()))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Consulta " + consultaId + " não encontrada."));
        consulta.cancelarPeloPaciente(motivo, LocalDateTime.now(relogio));
        Consulta salva = consultas.salvar(consulta);
        auditar(quem, "CONSULTA_CANCELADA", salva,
                "Cancelada pelo paciente no portal. Motivo: " + salva.getMotivoCancelamento());
        return paraPortal(List.of(salva)).get(0);
    }

    /** Remarca uma consulta, verificando conflitos e registrando a auditoria. */
    public ConsultaInfo remarcar(Long id, LocalDateTime novoInicio, UsuarioLogado quem) {
        consultas.bloquearAgenda();


        Consulta consulta = obter(id);

        LocalDateTime inicioAnterior = consulta.getInicio();

        // Aplica as regras de negócio do domínio.
        consulta.remarcar(novoInicio, LocalDateTime.now(relogio));
        exigirDisponibilidade(consulta.getProfissionalId(), consulta.getInicio());

        LocalDate dia = consulta.getInicio().toLocalDate();

        // Verifica conflitos na agenda do profissional.
        boolean conflitoProfissional = consultas
                .doProfissionalNoDia(consulta.getProfissionalId(), dia)
                .stream()
                .filter(outra -> !id.equals(outra.getId()))
                .anyMatch(consulta::conflitaCom);

        if (conflitoProfissional) {
            throw new ConflitoException(
                    "O profissional já tem consulta nesse horário.");
        }

        // Verifica conflitos na agenda do paciente.
        boolean conflitoPaciente = consultas
                .doPacienteNoDia(consulta.getPacienteId(), dia)
                .stream()
                .filter(outra -> !id.equals(outra.getId()))
                .anyMatch(consulta::conflitaCom);

        if (conflitoPaciente) {
            throw new ConflitoException(
                    "O paciente já tem outra consulta nesse horário.");
        }

        // Persiste a consulta com o novo horário.
        Consulta salva = consultas.salvar(consulta);

        // Registra o horário anterior e o novo na auditoria.
        auditar(quem, "CONSULTA_REMARCADA", salva,
                "Horário anterior: " + inicioAnterior
                        + " | Novo horário: " + salva.getInicio());

        return detalhar(List.of(salva)).get(0);
    }

    /** Horarios ainda vagos de um profissional em um dia (grade de 30 minutos). */
    public List<LocalTime> horariosLivres(Long profissionalId, LocalDate data) {
        if (data.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return List.of();
        }
        Set<LocalTime> ocupados = consultas.doProfissionalNoDia(profissionalId, data).stream()
                .filter(Consulta::ocupaHorario)
                .map(c -> c.getInicio().toLocalTime())
                .collect(Collectors.toSet());
        LocalDateTime agora = LocalDateTime.now(relogio);
        List<Disponibilidade> faixas = disponibilidades.doProfissional(profissionalId);
        List<LocalTime> livres = new ArrayList<>();
        for (LocalTime h = Consulta.ABERTURA; h.isBefore(Consulta.FECHAMENTO); h = h
                .plusMinutes(Consulta.DURACAO_MINUTOS)) {
            if (!ocupados.contains(h) && data.atTime(h).isAfter(agora) && atende(faixas, data.atTime(h))) {
                livres.add(h);
            }
        }
        return livres;
    }

    // ---- Disponibilidade do profissional (RF03) ----

    @Transactional(readOnly = true)
    public List<DisponibilidadeInfo> disponibilidadeDo(Long profissionalId) {
        return disponibilidades.doProfissional(profissionalId).stream().map(DisponibilidadeInfo::de).toList();
    }

    public DisponibilidadeInfo definirDisponibilidade(Long profissionalId, DayOfWeek dia, LocalTime inicio,
            LocalTime fim, UsuarioLogado quem) {
        exigirPermissaoSobreAgenda(profissionalId, quem);
        ProfissionalResumo profissional = cadastro.profissional(profissionalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional " + profissionalId + " não encontrado."));
        Disponibilidade nova = Disponibilidade.criar(profissionalId, dia, inicio, fim);
        if (disponibilidades.doProfissional(profissionalId).stream().anyMatch(nova::sobrepoe)) {
            throw new ConflitoException("Essa faixa se sobrepõe a outra já cadastrada para " + profissional.nome() + ".");
        }
        Disponibilidade salva = disponibilidades.salvar(nova);
        auditarAgenda(quem, "DISPONIBILIDADE_DEFINIDA", profissionalId,
                profissional.nome() + ": " + dia + " " + inicio + "-" + fim);
        return DisponibilidadeInfo.de(salva);
    }

    public void removerDisponibilidade(Long profissionalId, Long faixaId, UsuarioLogado quem) {
        exigirPermissaoSobreAgenda(profissionalId, quem);
        Disponibilidade faixa = disponibilidades.buscarPorId(faixaId)
                .filter(f -> f.getProfissionalId().equals(profissionalId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Faixa " + faixaId + " não encontrada."));
        disponibilidades.remover(faixaId);
        auditarAgenda(quem, "DISPONIBILIDADE_REMOVIDA", profissionalId,
                faixa.getDiaSemana() + " " + faixa.getHoraInicio() + "-" + faixa.getHoraFim());
    }

    /** Se o profissional tem faixas cadastradas, a consulta precisa caber em uma delas. */
    private void exigirDisponibilidade(Long profissionalId, LocalDateTime inicio) {
        if (!atende(disponibilidades.doProfissional(profissionalId), inicio)) {
            throw new RegraDeNegocioException("Horário fora da disponibilidade do profissional.");
        }
    }

    /** Sem faixas cadastradas vale o horario geral da clinica (ADR 0012). */
    private static boolean atende(List<Disponibilidade> faixas, LocalDateTime inicio) {
        return faixas.isEmpty() || faixas.stream().anyMatch(f -> f.cobre(inicio));
    }

    private static void exigirPermissaoSobreAgenda(Long profissionalId, UsuarioLogado quem) {
        boolean admin = quem.perfil() == Perfil.ADMIN;
        boolean propria = quem.perfil() == Perfil.PROFISSIONAL && profissionalId.equals(quem.profissionalId());
        if (!admin && !propria) {
            throw new AcessoNegadoException("Só o administrador ou o próprio profissional altera a disponibilidade.");
        }
    }

    private void auditarAgenda(UsuarioLogado quem, String acao, Long profissionalId, String detalhe) {
        auditoria.registrar(new EventoDeAuditoria(quem.login(), quem.perfil().name(), acao, "Disponibilidade",
                profissionalId, null, detalhe));
    }

    // ---- AgendaFachada (uso por outros modulos) ----

    @Override
    public ConsultaInfo consulta(Long id) {
        return detalhar(List.of(obter(id))).get(0);
    }

    @Override
    public List<ConsultaInfo> consultasDoDia(LocalDate data, Long profissionalId) {
        List<Consulta> doDia = profissionalId == null
                ? consultas.doDia(data)
                : consultas.doProfissionalNoDia(profissionalId, data);
        return detalhar(doDia);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsultaInfo> consultasDoPeriodo(LocalDate de, LocalDate ate) {
        return detalhar(consultas.doPeriodo(de, ate));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsultaInfo> consultasDoPaciente(Long pacienteId) {
        return detalhar(consultas.doPaciente(pacienteId));
    }

    @Override
    public void iniciarAtendimento(Long consultaId) {
        consultas.bloquearAgenda();

        Consulta consulta = obter(consultaId);
        consulta.iniciarAtendimento();
        consultas.salvar(consulta);
    }

    @Override
    public void concluir(Long consultaId) {
        consultas.bloquearAgenda();

        Consulta consulta = obter(consultaId);
        consulta.concluir();
        consultas.salvar(consulta);
    }

    // ---- apoio ----

    private Consulta obter(Long id) {
        return consultas.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Consulta " + id + " não encontrada."));
    }

    /** Junta os nomes vindos do cadastro em duas consultas ao todo (e nao duas por consulta). */
    private List<ConsultaInfo> detalhar(List<Consulta> lista) {
        Map<Long, PacienteResumo> pacientes = cadastro
                .pacientes(lista.stream().map(Consulta::getPacienteId).collect(Collectors.toSet()));
        Map<Long, ProfissionalResumo> profissionais = cadastro
                .profissionais(lista.stream().map(Consulta::getProfissionalId).collect(Collectors.toSet()));
        return lista.stream()
                .sorted(Comparator.comparing(Consulta::getInicio))
                .map(c -> {
                    PacienteResumo p = pacientes.get(c.getPacienteId());
                    ProfissionalResumo m = profissionais.get(c.getProfissionalId());
                    return new ConsultaInfo(c.getId(), c.getInicio(), c.getDuracaoMinutos(), c.getStatus().name(),
                            c.getPacienteId(), p == null ? "(paciente removido)" : p.nome(),
                            p == null ? null : p.alertas(), c.getProfissionalId(),
                            m == null ? "(profissional removido)" : m.nome(),
                            m == null ? null : m.especialidade(), c.getObservacao(), c.getMotivoCancelamento());
                })
                .toList();
    }

    /** Versao para o portal: so o nome do profissional e a especialidade, sem dados clinicos. */
    private List<ConsultaDoPortal> paraPortal(List<Consulta> lista) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        Map<Long, ProfissionalResumo> profissionais = cadastro
                .profissionais(lista.stream().map(Consulta::getProfissionalId).collect(Collectors.toSet()));
        return lista.stream()
                .sorted(Comparator.comparing(Consulta::getInicio))
                .map(c -> {
                    ProfissionalResumo m = profissionais.get(c.getProfissionalId());
                    return new ConsultaDoPortal(c.getId(), c.getInicio(), c.getDuracaoMinutos(), c.getStatus().name(),
                            m == null ? "(profissional removido)" : m.nome(),
                            m == null ? null : m.especialidade(),
                            c.getMotivoCancelamento(), c.podeSerCanceladaPeloPaciente(agora));
                })
                .toList();
    }

    private void auditar(UsuarioLogado quem, String acao, Consulta consulta, String detalhe) {
        auditoria.registrar(new EventoDeAuditoria(quem.login(), quem.perfil().name(), acao, "Consulta",
                consulta.getId(), consulta.getPacienteId(), detalhe));
    }
}
