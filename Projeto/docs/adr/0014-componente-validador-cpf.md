# ADR 0014 — Validador de CPF como componente reutilizável

- **Situação:** aceita
- **Data:** 2026-12-15

## Contexto

PF-3 pede empacotar algo do projeto para ser usado por outra aplicação. Candidatos: o Raio-X (`compartilhado.raiox`), o tratamento de erros (`compartilhado.erro`) e a validação de CPF (`cadastro.modelo.Cpf`).

## Opções consideradas

1. Validação de CPF como biblioteca Java pura.
2. Tratamento de erros (Problem Details) como biblioteca Spring.
3. Raio-X como *starter* do Spring Boot.

## Decisão

Opção 1. A classe `Cpf` saiu de `cadastro.modelo` e virou o módulo Maven `componentes/validador-cpf` (`br.edu.ifpa:validador-cpf:1.0.0`). O SaúdeCerta passou a depender dele, e o programa `exemplos/verificador-cpf` prova o reuso fora do SaúdeCerta. Um `pom.xml` agregador na raiz compila tudo na ordem certa com `mvn install`.

## Custo e benefício

| | CPF (escolhida) | Erros (Spring) | Raio-X (starter) |
|---|---|---|---|
| Benefício | zero dependências; reutilizável em qualquer Java (web, desktop, outro serviço) | padroniza respostas de erro entre serviços | ferramenta didática reaproveitável |
| Custo | ganho funcional pequeno | amarra quem usa a uma versão do Spring | autoconfiguração e AOP: mais complexo de empacotar |
| Risco | baixo | conflito de versões do Spring | comportamento implícito difícil de depurar |

## Consequências

- Construir o projeto agora exige o componente: na raiz, `mvn install` (uma vez), depois `mvn spring-boot:run` dentro de `Projeto/`.
- Mudanças no componente seguem versionamento semântico (ver `componentes/validador-cpf/README.md`).
- Os testes do CPF (`CpfTest`) foram para o componente.
- Próximo candidato natural: o tratamento de erros, quando houver um segundo serviço (PF-1).
