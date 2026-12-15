# Roteiro da defesa — SaúdeCerta

Guia para a apresentação do Projeto Final: preparação, ordem da demonstração (~15 min) e perguntas prováveis com respostas. **Todos do grupo devem conseguir responder qualquer pergunta**, não só quem apresenta a parte.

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
4. Solicitar exame pelo Swagger: `POST /api/atendimentos/{id}/exames` (RF09, RN04).
5. Finalizar: o atendimento fica imutável (RN05).
6. Mostrar o **Raio-X** no rodapé: a requisição passando pelas camadas.

### 2.4 Segurança (1 min)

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

## 3. Perguntas prováveis

### Arquitetura

**Por que monólito modular e não microsserviços desde o início?**
Equipe pequena e clínica de médio porte: microsserviços trariam deploy, rede e observabilidade sem benefício imediato. Os módulos só conversam pelo pacote `api` e não têm chave estrangeira entre si, então um módulo pode virar serviço sem reescrever os outros — foi o que fizemos com a auditoria (ADR 0001, ADR 0015).

**Qual a diferença entre camada e tier?**
Camada é divisão lógica do código (apresentação, aplicação, domínio, persistência). Tier é divisão física de implantação. No PF passamos a ter dois tiers de aplicação: o SaúdeCerta (8080) e o serviço de auditoria (8081), cada um com seu banco.

**Por que hexagonal só na agenda e no prontuário?**
É onde estão as regras importantes (conflito de horário, prontuário imutável). Lá o domínio não conhece Spring nem JPA, os testes rodam sem banco, e o custo é o mapeamento domínio ⇄ entidade JPA. No cadastro, que é CRUD simples, camadas bastam (ADR 0002).

**Como vocês garantem que ninguém quebre a arquitetura?**
O `ArquiteturaTest` (ArchUnit) transforma as regras em testes: domínio não depende de framework, controller não acessa repositório, módulo só usa o `api` do outro, sem ciclos. Violar uma regra quebra o `mvn test`.

### Regras e concorrência

**Duas recepcionistas marcam o mesmo horário ao mesmo tempo. O que acontece?**
O `AgendaService` pede `bloquearAgenda()` (bloqueio pessimista, `PESSIMISTIC_WRITE`) antes de verificar conflito e gravar; a segunda requisição espera a primeira terminar e recebe 409. O `AgendaConcorrenciaTest` prova isso com duas threads (ADR 0011). Custo: as escritas da agenda são serializadas — aceitável para o volume da clínica.

**Como funciona a disponibilidade do profissional?**
Faixas semanais (dia, início, fim) na entidade de domínio `Disponibilidade`. Agendar e remarcar fora da faixa é recusado, e os horários livres são gerados a partir delas. Se o profissional ainda não tem faixa, vale o horário geral da clínica — assim os dados existentes continuaram válidos (ADR 0012). Limitação: férias e feriados ainda não são tratados.

**Remarcar cria outra consulta?**
Não: a mesma consulta muda de horário, preservando a identidade, e a auditoria registra o horário antigo e o novo (ADR 0007).

### Segurança

**Como o paciente é impedido de ver dados de outro paciente?**
O `pacienteId` vem do token JWT assinado, nunca da URL. Consulta de outro paciente responde 404 (e não 403, que confirmaria que ela existe). O `PortalDoPacienteTest` prova isso (ADR 0010).

**Por que JWT? E as senhas?**
Sem sessão no servidor, o que facilita ter mais de um processo; o token carrega perfil e vínculo e vale 8 h. Senhas com BCrypt (hash com sal), nunca em texto (RNF07, ADR 0005).

**O administrador vê prontuário?**
Não. Princípio do menor privilégio: prontuário só para o perfil profissional (RNF01, ADR 0004). A regra "só o profissional responsável altera o atendimento" fica no domínio (`Atendimento.exigirResponsavel`).

### Auditoria (tradeoff central do caso)

**Por que a auditoria ficou assíncrona? O que se perde?**
RNF02 pede registrar todo acesso e RNF03 pede leitura rápida. Síncrona, cada leitura esperava uma escrita extra. Com `@Async`, a trilha é gravada em outra thread. Medimos com o Raio-X: síncrona ~5,6 ms, assíncrona ~4,2 ms (~26%). O que se perde: se o processo cair entre a operação e a gravação, os eventos na fila em memória somem. A solução completa seria o padrão *outbox* (ADR 0013, que substitui a 0003).

**Por que extraíram a auditoria e não a agenda?**
A auditoria só recebe eventos: se ela cair, a clínica continua funcionando. A agenda é usada pelo prontuário e pelo painel a cada operação; extraí-la colocaria a rede no caminho crítico (ADR 0015).

**O que acontece quando o serviço de auditoria cai?**
Gravação: timeout de 2 s, uma nova tentativa e, se falhar, grava no banco local como reserva — tudo fora da requisição, o usuário não percebe. Leitura: mostra a trilha local. Limitação: a reserva não é reenviada automaticamente ao serviço (próximo passo: reenvio agendado ou *outbox*).

**Os outros módulos tiveram que mudar para usar o serviço?**
Não. Todos usam a interface `Auditoria` do pacote `api`. No modo remoto, ela é implementada por `AuditoriaRemota` (cliente HTTP); no modo local, pelo `AuditoriaService`. A troca é por configuração (`saudecerta.auditoria.modo`).

**Como o serviço sabe que a chamada veio do SaúdeCerta?**
Chave compartilhada no cabeçalho `X-Chave-Servico`; sem ela, 401. Em produção seria trocada por uma chave secreta de verdade ou autenticação entre serviços (mTLS/OAuth2).

### Reuso

**Por que o CPF como componente?**
Java puro, sem dependências: dá para usar em qualquer projeto (web, desktop, outro serviço). O SaúdeCerta e o `verificador-cpf` usam o mesmo `validador-cpf` 1.0.0. Versionamento semântico: correção muda o último número; método novo, o do meio; quebra de interface, o primeiro (ADR 0014).

**Onde está a injeção de dependências?**
Em todo lugar: os serviços recebem as portas pelo construtor (`AgendaService` recebe `ConsultaRepositorio`, `DisponibilidadeRepositorio`, `Auditoria`, `Clock`). É isso que permite trocar a implementação JPA por uma em memória nos testes, e a auditoria local pela remota.

### Qualidade

**Como vocês verificam o RNF03 (busca em menos de 2 s)?**
Medição manual com o Raio-X. É uma limitação registrada na matriz: falta paginação e índice na busca de paciente, e não há teste automatizado de desempenho.

**E a disponibilidade (RNF04)?**
Healthcheck em `/actuator/health` nos dois processos. Limitação: o SaúdeCerta ainda é um processo único.

---

## 4. Limitações conhecidas (falar com naturalidade se perguntarem)

- Profissional tem uma especialidade só (o PDF pede uma ou mais).
- Paciente vê e cancela consultas, mas não solicita pelo portal; admin não tem tela de gestão de usuários.
- Exames são acessados pela API; ainda não aparecem na tela de atendimento nem no histórico.
- Rotas diferentes dos exemplos do PDF (ex.: `PUT /api/consultas/{id}/horario` em vez de `PATCH /api/consultas/{id}`), por separar ações com regras diferentes.
- Reserva local da auditoria não é reenviada ao serviço.
- Busca de paciente sem paginação/índice.

---

## 5. Divisão sugerida

| Parte | Quem |
|---|---|
| 2.1 Visão e arquitetura | |
| 2.2 Agenda + 2.4 Segurança | |
| 2.3 Atendimento | |
| 2.5 Auditoria como serviço + 2.6 Componente + 2.7 Qualidade | |
