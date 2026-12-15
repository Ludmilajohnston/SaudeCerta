# auditoria-servico

Serviço extraído do monólito SaúdeCerta (missão PF-1, ADR 0015). Recebe e guarda a trilha de auditoria em **banco próprio** (`./dados/auditoria`, H2 em arquivo), em **processo próprio** (porta 8081).

## API

Todas as chamadas exigem o cabeçalho `X-Chave-Servico` com a chave configurada em `auditoria.chave` (sem ela: 401).

| Método | Rota | O que faz |
|---|---|---|
| `POST` | `/eventos` | registra um evento (`usuario`, `perfil`, `acao`, `recurso`, `recursoId`, `pacienteId`, `detalhe`); o horário é carimbado pelo serviço |
| `GET` | `/eventos?pacienteId=` | últimos 200 eventos (todos, ou só de um paciente) |
| `GET` | `/actuator/health` | healthcheck |

## Como rodar os dois processos

Terminal 1, o serviço:

```
cd servicos/auditoria-servico
mvn spring-boot:run
```

Terminal 2, o SaúdeCerta em modo remoto:

```
cd Projeto
mvn spring-boot:run -Dspring-boot.run.arguments=--saudecerta.auditoria.modo=remoto
```

Se o serviço estiver fora do ar, o SaúdeCerta tenta 2 vezes (timeout de 2 s cada, fora do caminho da requisição) e grava o evento no banco local como reserva. Detalhes na ADR 0015.
