# validador-cpf

Componente reutilizável do SaúdeCerta (missão PF-3): limpeza, validação dos dígitos verificadores e máscara de CPF.

## Interface

Uma única classe, `br.edu.ifpa.componentes.cpf.Cpf`, só com métodos estáticos:

| Método | O que faz | Exemplo |
|---|---|---|
| `String limpar(String cpf)` | mantém só os dígitos; `null` vira `""` | `"158.813.998-03"` → `"15881399803"` |
| `boolean valido(String cpf)` | confere tamanho, sequência repetida e dígitos verificadores; aceita com ou sem máscara | `valido("158.813.998-03")` → `true` |
| `String formatar(String cpf)` | aplica a máscara `000.000.000-00`; se não tiver 11 dígitos, devolve como veio | `"15881399803"` → `"158.813.998-03"` |

## Dependências

Nenhuma em tempo de execução: Java 17 puro, sem Spring. JUnit 5 só para os testes.

## Como usar

```xml
<dependency>
    <groupId>br.edu.ifpa</groupId>
    <artifactId>validador-cpf</artifactId>
    <version>1.0.0</version>
</dependency>
```

Na raiz do repositório, `mvn install` compila, testa e instala o componente no repositório Maven local, junto com os projetos que o usam.

## Quem usa

- `Projeto/` (SaúdeCerta): cadastro de pacientes (`PacienteService`, `PacienteResposta`).
- `exemplos/verificador-cpf/`: programa de linha de comando mínimo.

## Versionamento

Versionamento semântico (`MAIOR.MENOR.CORREÇÃO`):

- **CORREÇÃO** (1.0.1): conserto sem mudar a interface.
- **MENOR** (1.1.0): método novo, sem quebrar quem já usa.
- **MAIOR** (2.0.0): muda ou remove um método existente; quem usa precisa se adaptar.

Cada projeto declara a versão que usa no próprio `pom.xml`, então o componente pode evoluir sem quebrar ninguém de surpresa.
