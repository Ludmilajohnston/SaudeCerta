# Adendo ao Projeto Arquitetural (E2)

O documento da E2 (`Projeto Arquitetural.pdf`) foi entregue antes da implementação. Este adendo liga as decisões dele às ADRs do repositório (`docs/adr/`), que são a versão atual.

## Correspondência das ADRs

| E2 | Repositório | Situação |
|---|---|---|
| ADR-001 Monólito modular | ADR 0001 | mantida; no PF a auditoria foi extraída como serviço (ADR 0015) |
| ADR-002 Auditoria por eventos assíncronos | ADR 0003 → ADR 0013 | no protótipo (E3) ficou síncrona (0003); no PF virou assíncrona (0013), como previsto na E2 |
| ADR-003 RBAC com Spring Security | ADR 0004 (+ 0005 JWT, 0010 portal) | mantida |
| ADR-004 Banco relacional com Repository | ADR 0006 | mantida |

## Decisões tomadas depois da E2

| ADR | Decisão |
|---|---|
| 0002 | Hexagonal na agenda e no prontuário; camadas no cadastro |
| 0007 | Remarcação preservando a identidade da consulta |
| 0008 | Persistência de prescrições |
| 0009 | Agregação do relatório em memória |
| 0011 | Bloqueio pessimista contra conflito de horário concorrente |
| 0012 | Disponibilidade do profissional por faixas semanais (RF03) |
| 0013 | Auditoria assíncrona (substitui a 0003) |
| 0014 | Validador de CPF como componente reutilizável |
| 0015 | Extração da auditoria como serviço |

## Diferenças entre a E2 e o sistema final

- O C4 de contêineres da E2 mostra um único backend; o atual (`docs/arquitetura.md`, seção 7) inclui o Serviço de Auditoria com banco próprio.
- Os componentes `AtendimentoService`, `CadastroService` e `RelatorioService` da E2 correspondem, no código, a `ProntuarioService`, `PacienteService`/`ProfissionalService` e `PainelService`.
- A matriz de rastreabilidade atualizada está em `docs/rastreabilidade.md`.
