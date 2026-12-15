# Roteiro da defesa — SaúdeCerta

Roteiro de demonstração do Projeto Final (PF-4): preparação do ambiente, ordem da demonstração (~15 min) e limitações conhecidas.

---

## 1. Preparação (antes de começar)

Na raiz do repositório:

```
mvn install
```

Tem que terminar com `BUILD SUCCESS` nos 5 projetos (validador-cpf, SaudeCerta, auditoria-servico, verificador-cpf e o agregador).

Deixe abertos:

| Janela | Comando | Porta |
|---|---|---|
| Terminal 1 | `cd servicos/auditoria-servico` → `mvn spring-boot:run` | 8081 |
| Terminal 2 | `cd Projeto` → `mvn spring-boot:run -Dspring-boot.run.arguments=--saudecerta.auditoria.modo=remoto` | 8080 |
| Navegador | http://localhost:8080 | — |
| Editor | `docs/arquitetura.md`, `docs/adr/`, `docs/rastreabilidade.md` | — |

No PowerShell, o argumento vai entre aspas: `"-Dspring-boot.run.arguments=--saudecerta.auditoria.modo=remoto"`.

Usuários (senha de todos: `saude123`): `recepcao`, `ana` e `rafael` (profissionais), `admin`, `joana` (paciente).

---

## 2. Demonstração

### 2.1 Visão e arquitetura (2 min)

- Problema: agenda em planilha, prontuário em papel, nenhum registro de quem acessou dados de saúde.
- Drivers: **segurança/privacidade (RNF01)**, **auditabilidade (RNF02)** e **desempenho (RNF03)** — e o conflito entre eles.
- Mostrar `docs/arquitetura.md`: C4 de contexto, de contêineres (seção 7, com o serviço de auditoria) e de componentes (módulos).
- Estilo: **monólito modular** (ADR 0001), **hexagonal** na agenda e no prontuário, **camadas** no cadastro (ADR 0002).

### 2.2 Agenda (3 min) — logado como `recepcao`

1. Marcar uma consulta pela grade de horários livres (RF04, RNF06: poucos cliques).
2. Tentar marcar o mesmo horário de novo → recusado (RF06/RN02).
3. Remarcar a consulta (RF05, ADR 0007).
4. Mostrar a disponibilidade do profissional (RF03, ADR 0012) pelo Swagger (`/swagger-ui.html`): `POST /api/profissionais/{id}/disponibilidade` e depois `GET /api/agenda/horarios-livres` só com os horários da faixa.

### 2.3 Atendimento (3 min) — logado como `ana`

1. Confirmar chegada (recepção) → `ana` inicia o atendimento.
2. Registrar queixa, evolução e conduta (RF07).
3. Emitir prescrição (RF08); tentar um medicamento dos alertas do paciente → recusado (422).
4. Solicitar exame pelo Swagger: `POST /api/atendimentos/{id}/exames` (RF09, RN04); ele aparece no histórico do paciente (RF10).
5. Finalizar: o atendimento fica imutável (RN05).
6. Mostrar o **Raio-X** no rodapé: a requisição passando pelas camadas.

### 2.4 Segurança (1 min)

- `admin` → Profissionais: o Dr. Rafael tem Cardiologia e Clínica Geral (RF02, ADR 0016).
- `admin` tenta abrir prontuário → negado (RNF01, ADR 0004).
- `joana` entra no portal e só vê as próprias consultas (RN06, ADR 0010).

### 2.5 Auditoria como serviço (4 min) — o ponto alto

1. `admin` → tela Auditoria: a leitura do prontuário da `ana` aparece, vinda do **serviço na porta 8081**.
2. Provar que está no banco do serviço:
   `curl.exe -s -H "X-Chave-Servico: troque-esta-chave" http://localhost:8081/eventos`
3. Sem a chave → **401**: `curl.exe -s -o NUL -w "%{http_code}" http://localhost:8081/eventos`
4. **Derrubar o serviço** (Ctrl+C no terminal 1). Como `ana`, abrir outro prontuário: a tela funciona normal.
5. Mostrar no terminal 2: `tentativa 1/2`, `tentativa 2/2`, `gravado no banco local como reserva` — e o nome da thread `[auditoria-1]` (está fora da requisição, ADR 0013).
6. `admin` → Auditoria: agora mostra a **trilha local** (reserva).
7. Subir o serviço de novo: a tela volta a ler do serviço.

### 2.6 Componente reutilizável (1 min)

```
cd exemplos/verificador-cpf
mvn -q exec:java -Dexec.args="158.813.998-03 11111111111"
```

O mesmo `validador-cpf` 1.0.0 usado pelo SaúdeCerta, num segundo projeto (ADR 0014).

### 2.7 Qualidade e rastreabilidade (1 min)

- `mvn install`: testes de domínio, casos de uso sem banco, integração e **ArchUnit** (`ArquiteturaTest`), que quebra o build se alguém violar as camadas.
- `docs/rastreabilidade.md`: requisito → ADR → componente → teste, **incluindo as limitações**.

---

## 3. Limitações conhecidas

- Profissional tem uma especialidade só (o PDF pede uma ou mais).
- Paciente vê e cancela consultas, mas não solicita pelo portal; admin não tem tela de gestão de usuários.
- Exames são acessados pela API; ainda não aparecem na tela de atendimento nem no histórico.
- Rotas diferentes dos exemplos do PDF (ex.: `PUT /api/consultas/{id}/horario` em vez de `PATCH /api/consultas/{id}`), por separar ações com regras diferentes.
- Reserva local da auditoria não é reenviada ao serviço.
- Busca de paciente sem paginação/índice.

---

