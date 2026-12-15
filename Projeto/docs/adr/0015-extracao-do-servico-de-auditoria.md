# ADR 0015 — Extração da auditoria como serviço separado

- **Situação:** aceita
- **Data:** 2026-12-15

## Contexto

PF-1 pede transformar um módulo em aplicação separada, com banco próprio, falando com o monólito por REST. Candidatos: `auditoria` (só recebe eventos) e `agenda` (o prontuário e o painel dependem dela de forma síncrona). A ADR 0001 já preparava isso: os módulos só usam a interface `Auditoria` do pacote `api`.

## Opções consideradas

1. Extrair a **auditoria**.
2. Extrair a **agenda**.
3. Não extrair (manter o monólito modular).

## Decisão

Opção 1.

- Novo processo `servicos/auditoria-servico` (porta 8081, banco H2 próprio em arquivo), com `POST /eventos` e `GET /eventos`, protegido por chave compartilhada (`X-Chave-Servico`).
- No monólito, `AuditoriaRemota` implementa a **mesma** interface `Auditoria` (e a leitura `LeituraDaTrilha`) com um cliente HTTP (`RestClient`). Nenhum outro módulo mudou.
- O modo é escolhido por configuração: `saudecerta.auditoria.modo=local` (padrão, um processo só) ou `remoto` (dois processos).

### Quando o serviço está fora do ar

| Situação | O que acontece |
|---|---|
| Gravação | o envio já roda fora da requisição (`@Async`, ADR 0013); timeout de 2 s, **1 nova tentativa** e, se ainda falhar, o evento é **gravado no banco local** como reserva. O usuário não percebe a falha. |
| Leitura (tela de auditoria) | timeout de 2 s; se falhar, mostra a **trilha local** (só o que caiu na reserva) e registra o aviso no log. |

## Custo e benefício

| | Auditoria (escolhida) | Agenda | Não extrair |
|---|---|---|---|
| Benefício | só recebe eventos: a falha não bloqueia o negócio; escala e guarda a trilha separada dos dados clínicos | separaria o núcleo da clínica | nenhuma infraestrutura nova |
| Custo | dois processos para rodar; chave para configurar; trilha dividida entre serviço e reserva local durante falhas | prontuário e painel passariam a depender da rede a cada operação | não atende o PF-1 |
| Risco | eventos na fila em memória se perdem se o monólito cair (já aceito na ADR 0013) | agenda fora do ar para a clínica inteira | — |

## Consequências

- Os testes do monólito continuam no modo local; o cliente remoto é testado com o serviço simulado (`AuditoriaRemotaTest`), e o serviço tem seus próprios testes (`EventoControllerTest`).
- Eventos gravados na reserva local durante uma falha **não são reenviados** automaticamente ao serviço (melhoria futura: tarefa agendada de reenvio ou padrão *outbox*).
- A chave padrão `troque-esta-chave` serve só para desenvolvimento.
