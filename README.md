# SaúdeCerta

Sistema de gestão de clínica — estudo de caso da disciplina **Desenvolvimento de Aplicações Multicamadas** (IFPA, TADS, 2026.2, turma C795NL).

## Alunos

- Júlia Rodrigues
- Ludmila Johnston
- Marielli Macedo
- Ronaldo Ângelo

## Entregas

| Entrega | Onde está |
|---|---|
| E1 — Documento de Visão e Requisitos | `SaudeCerta 1.pdf` |
| E2 — Projeto Arquitetural | `Projeto Arquitetural.pdf` e `Projeto/docs/adendo-e2.md` |
| E3 — Protótipo em Spring Boot | `Projeto/` |
| Projeto Final — serviços e reutilização | `servicos/`, `componentes/`, `exemplos/` e `Projeto/docs/` |

## Estrutura do repositório

| Pasta | O que é |
|---|---|
| `Projeto` | o SaúdeCerta (monólito modular, porta 8080) — detalhes em `Projeto/README.md` |
| `servicos/auditoria-servico` | serviço de auditoria extraído do monólito (PF-1, ADR 0015, porta 8081) |
| `componentes/validador-cpf` | componente reutilizável de CPF (PF-3, ADR 0014) |
| `exemplos/verificador-cpf` | segundo projeto que reutiliza o componente |

## Como compilar e rodar

Requisitos: JDK 17 ou mais novo e Maven 3.9.

```
mvn install                  # na raiz: compila e testa os quatro projetos, na ordem certa
cd Projeto
mvn spring-boot:run          # sobe o SaúdeCerta em http://localhost:8080
```

Para rodar com o serviço de auditoria separado, veja `servicos/auditoria-servico/README.md`.

## Documentação

- `Projeto/docs/arquitetura.md` — C4 (contexto, contêineres, componentes), camadas e módulos
- `Projeto/docs/adr/` — decisões arquiteturais (ADR 0001 a 0016)
- `Projeto/docs/rastreabilidade.md` — requisito → decisão → componente → teste, com as limitações
- `Projeto/docs/roteiro-da-defesa.md` — roteiro de demonstração
