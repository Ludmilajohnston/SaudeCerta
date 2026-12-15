# Matriz de rastreabilidade

Requisito → decisão → componente/tática → como se verifica. A numeração segue o documento do estudo de caso (RF01–RF13, RNF01–RNF07).

## Requisitos funcionais

| ID | Requisito | Decisão | Componentes | Verificação |
|---|---|---|---|---|
| RF01 | Cadastrar e manter pacientes (CPF válido e único – RN01) | — | `PacienteController`, `PacienteService`, `Cpf` (componente `validador-cpf` 1.0.0, ADR 0014) | `CpfTest` (no componente) |
| RF02 | Cadastrar profissionais com uma ou mais especialidades | ADR 0016 | `Profissional` (N:N com `Especialidade`), `ProfissionalService`, `ProfissionalController` | `ProfissionalTest` |
| RF03 | Disponibilidade do profissional | ADR 0012 | `Disponibilidade`, `DisponibilidadeRepositorio`, `AgendaService`, `DisponibilidadeController` | `DisponibilidadeTest`, `DisponibilidadeAgendaTest` |
| RF04 | Marcar consulta | ADR 0002 | `Consulta.agendar`, `AgendaService.agendar` | `AgendaServiceTest.agendaConsultaEAudita` |
| RF05 | Remarcar/cancelar consulta (RN07) | ADR 0007 | `Consulta.remarcar`, `Consulta.cancelar`, `AgendaService` | `ConsultaTest.remarcaAgendada`, `ConsultaTest.regrasDeCancelamento`, `AgendaServiceTest.cancelamentoLiberaHorario` |
| RF06 | Impedir conflito de horário (RN02), inclusive sob concorrência | ADR 0011 | `Consulta.conflitaCom`, `BloqueioAgendaRepository` | `FluxoDaClinicaTest.agendaEDetectaConflito`, `AgendaConcorrenciaTest.impedeAgendamentoSimultaneo` |
| RF07 | Registrar atendimento no prontuário (RN03, RN05) | ADR 0002 | `Atendimento.registrar`, `Atendimento.finalizar`, `ProntuarioService` | `ProntuarioServiceTest.registraEvolucaoClinica`, `AtendimentoTest.finalizadoEhImutavel`, `ConsultaTest.atendimentoExigeChegada` |
| RF08 | Emitir prescrição (RN04) | ADR 0008 | `Prescricao`, `PrescricaoRepositorio`, `ProntuarioController` | `PrescricaoTest`, `FluxoDaClinicaTest.fluxoCompletoDePrescricao` |
| RF09 | Solicitar exames (RN04) | ADR 0002 | `SolicitacaoDeExame`, `SolicitacaoDeExameRepositorio`, `ExameService`, `ExameController` | `SolicitacaoDeExameTest` |
| RF10 | Consultar histórico do paciente (atendimentos, prescrições e exames) | ADR 0006 | `ProntuarioService.doPaciente`, `AtendimentoInfo.exames` | `ProntuarioServiceTest.consultaHistoricoDoPacienteEAudita` |
| RF11 | Autenticar usuários e aplicar perfis (RN06) | ADR 0004, ADR 0005, ADR 0010 | `AuthController`, `SecurityConfig`, `PortalController` | `FluxoDaClinicaTest.recusaSenhaErrada`, `FluxoDaClinicaTest.prontuarioRestritoAProfissionais`, `PortalDoPacienteTest.naoAcessaConsultaDeOutroPaciente`, `ConsultaPortalTest.pertenceSomenteAoProprioPaciente` |
| RF12 | Registrar auditoria de acesso ao prontuário | ADR 0013, ADR 0015 | `Auditoria`, `AuditoriaService`, `AuditoriaRemota` | `FluxoDaClinicaTest.leituraDeProntuarioEhAuditada` |
| RF13 | Gerar relatórios | ADR 0009 | `PainelService.relatorioDeConsultas`, `PeriodoDoRelatorio` | `PeriodoDoRelatorioTest.recusaPeriodoMaiorQueUmAno` |

Funções além do documento: confirmar chegada do paciente (`Consulta.confirmarChegada`), resumo do dia (`PainelService`), portal do paciente (ADR 0010).

## Requisitos não funcionais

| ID | Atributo | Decisão | Componente / tática | Verificação |
|---|---|---|---|---|
| RNF01 | Segurança/Privacidade | ADR 0004 | RBAC por rota; administrador e recepção não leem prontuário | `FluxoDaClinicaTest.prontuarioRestritoAProfissionais` |
| RNF02 | Auditabilidade | ADR 0013, ADR 0015 | `Auditoria.registrar` em leitura e escrita | `FluxoDaClinicaTest.leituraDeProntuarioEhAuditada`, `AuditoriaRemotaTest`, `EventoControllerTest` |
| RNF03 | Desempenho (busca < 2 s) | — | consultas simples; junção de nomes em lote | Raio-X (medição manual). **Limitação:** sem paginação/índice |
| RNF04 | Disponibilidade | — | healthcheck (`/actuator/health`) | `curl http://localhost:8080/actuator/health`. **Limitação:** processo único |
| RNF05 | Modificabilidade | ADR 0001, ADR 0002 | módulos com pacote `api`; sem ciclos | `ArquiteturaTest` |
| RNF06 | Usabilidade (≤ 1 min, ≤ 5 cliques) | ADR 0007 | agendamento a partir da grade de horários livres | roteiro, etapa 3 (teste manual) |
| RNF07 | Segurança de credenciais | ADR 0005 | hash BCrypt; token assinado | revisão de `Usuario` e `SecurityConfig` |

As limitações estão registradas de propósito: uma matriz honesta mostra também o que ainda não é atendido.
