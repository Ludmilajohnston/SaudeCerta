# ADR 0013 — Auditoria assíncrona (substitui a ADR 0003)

- **Situação:** aceita
- **Data:** 2026-12-15
- **Substitui:** ADR 0003

## Contexto

RNF02 exige registrar todo acesso ao prontuário; RNF03 exige leitura rápida. Na ADR 0003 cada operação esperava a gravação da trilha (uma escrita e uma conexão a mais antes de responder). A E2 (ADR-002) já apontava a auditoria assíncrona como objetivo.

## Opções consideradas

1. Manter síncrona em transação própria (ADR 0003).
2. Assíncrona em memória: `@Async` com um pool de threads dedicado, gravando no mesmo banco.
3. Assíncrona com fila externa (RabbitMQ/Kafka) ou padrão *outbox*.

## Decisão

Opção 2. `AuditoriaService.registrar` passa a ser `@Async("auditoriaExecutor")` e continua gravando em transação própria (`REQUIRES_NEW`), agora em uma thread do pool `auditoria-*` (`AuditoriaAssincronaConfig`). Os módulos não mudaram: continuam chamando a porta `Auditoria`.

A propriedade `saudecerta.auditoria.assincrona` (padrão `true`) permite voltar ao modo síncrono sem mudar código. Os testes de integração usam o modo síncrono para conferir a trilha logo após cada operação.

## Custo e benefício

| | Síncrona (0003) | `@Async` em memória (escolhida) | Fila externa / outbox |
|---|---|---|---|
| Benefício | registro garantido antes da resposta | resposta não espera a escrita da trilha; nenhuma infraestrutura nova | entrega garantida mesmo com queda do processo |
| Custo | latência extra em toda operação auditada | pequena defasagem até o registro aparecer | broker para operar ou tabela de saída + processo de envio |
| Risco | — | **eventos na fila em memória se perdem se o processo cair** | complexidade operacional |

## Consequências

- Se o processo cair entre a operação e a gravação, os eventos ainda na fila do pool são perdidos. Mitigação parcial: no desligamento normal o pool espera até 10 s para terminar a fila. A solução completa seria o padrão *outbox* (gravar o evento na mesma transação da operação e publicar depois).
- Uma falha ao gravar a trilha não derruba mais a operação de negócio; o erro fica no log.
- A trilha pode aparecer com alguns milissegundos de atraso para o administrador (RNF02 aceita até 1 minuto).
- Medição antes/depois com o Raio-X: _preencher com o tempo de `GET /api/pacientes/{id}/prontuario` com `saudecerta.auditoria.assincrona=false` e `=true`._
