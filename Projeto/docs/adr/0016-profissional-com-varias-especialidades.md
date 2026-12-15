# ADR 0016 — Profissional com uma ou mais especialidades

- **Situação:** aceita
- **Data:** 2026-12-15

## Contexto

RF02: "Um profissional pode ter uma ou mais especialidades; não é possível salvar sem ao menos uma." O modelo de domínio do estudo de caso define Profissional N ↔ N Especialidade. O protótipo tinha uma especialidade por profissional (`@ManyToOne`).

## Opções consideradas

1. Relação N:N (`@ManyToMany` com tabela `profissional_especialidade`).
2. Manter 1:N e cadastrar o mesmo profissional duas vezes, uma por especialidade.
3. Especialidade principal (1:N) + lista de secundárias.

## Decisão

Opção 1. A regra "ao menos uma" fica na entidade `Profissional` (`definirEspecialidades`), com teste em `ProfissionalTest`.

Para não quebrar quem usa o cadastro:

- A API aceita `especialidadeIds` (lista) e continua aceitando o campo antigo `especialidadeId`.
- A resposta traz a lista (`especialidadeIds`, `especialidades`) e também o texto `especialidade` com os nomes juntos ("Cardiologia, Clínica Geral").
- `ProfissionalResumo` (pacote `api`) continua com `especialidade` em texto, então agenda, prontuário e painel não mudaram.

## Custo e benefício

| | N:N (escolhida) | Cadastro duplicado | Principal + secundárias |
|---|---|---|---|
| Benefício | fiel ao modelo de domínio e ao RF02 | nenhuma mudança no código | relatório por especialidade continua simples |
| Custo | tabela de junção; consultas um pouco maiores | registro no conselho duplicado; agenda dividida | duas formas de representar a mesma coisa |

## Consequências

- O relatório "consultas por especialidade" agrupa pelo texto das especialidades do profissional. Uma consulta de um profissional com duas especialidades aparece no grupo "Cardiologia, Clínica Geral". Melhoria futura: registrar na consulta qual especialidade foi atendida.
- Nos dados de demonstração, o Dr. Rafael passou a ter Cardiologia e Clínica Geral.
