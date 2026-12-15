# ADR 0012 — Disponibilidade do profissional por faixas semanais

- **Situação:** aceita
- **Data:** 2026-12-15

## Contexto

RF03: o profissional (ou o administrador) define dias e faixas de horário, e o sistema gera os horários marcáveis. Até aqui a agenda usava uma grade fixa (07h–19h, segunda a sábado) igual para todos.

## Opções consideradas

1. Faixas semanais recorrentes (dia da semana + hora de início + hora de fim).
2. Lista de horários avulsos por data.
3. Manter a grade fixa e só bloquear horários.

## Decisão

Opção 1, com uma regra de transição: **se o profissional não tem nenhuma faixa cadastrada, vale o horário geral da clínica**. Assim os dados e testes existentes continuam válidos, e cada profissional passa a ter agenda própria quando suas faixas forem cadastradas.

- Domínio: `Disponibilidade` (valida a faixa, diz se cobre um horário e se sobrepõe outra).
- Aplicação: `AgendaService` recusa agendar/remarcar fora da faixa e gera `horariosLivres` a partir dela.
- Porta `DisponibilidadeRepositorio` com adaptador JPA.

## Custo e benefício

| | Faixas semanais | Horários avulsos | Grade fixa |
|---|---|---|---|
| Benefício | simples de cadastrar; cobre a rotina da clínica | flexível para exceções | nenhum esforço |
| Custo | exceções (férias, feriados) ficam para depois | muito cadastro repetitivo | não atende RF03 |

## Consequências

- Férias e folgas pontuais não são tratadas (extensão futura: bloqueio por data).
- Uma consulta já marcada não é cancelada se a faixa for removida depois.
