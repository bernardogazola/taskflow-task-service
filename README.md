# TaskFlow - Task Service (Microsserviço 1)

Microsserviço de **projetos e tarefas** do TaskFlow. Persiste dados em **MongoDB Atlas** e publica eventos de domínio no **Azure Service Bus**. O serviço segue **Clean Architecture + Vertical Slice** e é responsável pelo CRUD de projetos, CRUD de tarefas, atribuição de responsáveis, mudança de status e emissão dos eventos `TaskCreated` e `TaskAssigned`.

---

## 1. Descrição da arquitetura

O Task Service é o **Microsserviço 1** da plataforma TaskFlow, um sistema distribuído para gestão de tarefas em equipe. Ele é o dono dos agregados de **projeto** e **tarefa**, mantendo as regras de criação, atualização, remoção, atribuição e transição de status.

### Onde ele se encaixa no sistema

* **Fluxo síncrono REST:** `Browser → API Gateway → BFF → Task Service → MongoDB`.
* **Fluxo assíncrono:** o Task Service publica eventos no tópico `task-events` do Azure Service Bus. O User Service consome esses eventos pela subscription `user-notifications` e cria notificações para os usuários.

O frontend não chama este microsserviço diretamente. As chamadas passam pelo API Gateway e pelo BFF, que centraliza a comunicação com os serviços internos.

O Task Service **não emite JWT**. Ele apenas valida os tokens recebidos, usando a chave pública do User Service.

```text
                          fluxo síncrono REST
Browser ──▶ API Gateway ──▶ BFF ──▶ Task Service ──▶ MongoDB

                          fluxo assíncrono
Task Service ──publish──▶ task-events ──▶ user-notifications ──▶ User Service
```

---

## 2. Arquitetura interna

O projeto é organizado em quatro camadas principais:

```text
br.pucpr.taskflow.task
├── domain
│   ├── model
│   ├── event
│   ├── port
│   ├── pagination
│   └── exception
├── application
│   └── features
├── infrastructure
│   ├── config
│   ├── messaging
│   └── persistence
└── api
    ├── dto
    ├── error
    ├── filter
    └── security
```

A regra principal é manter as dependências apontando para dentro:

```text
api ──▶ application ──▶ domain
infrastructure ───────▶ domain
```

O domínio não depende de Quarkus, MongoDB, Azure, Jackson, JAX-RS ou qualquer outro framework. Essa regra é protegida por testes de arquitetura com **ArchUnit**.

A camada `application` é organizada por **Vertical Slice**, com uma pasta por caso de uso:

* `createproject`
* `listprojects`
* `getproject`
* `updateproject`
* `deleteproject`
* `createtask`
* `listtasks`
* `gettask`
* `updatetask`
* `assigntask`
* `changetaskstatus`
* `deletetask`

---

## 3. Funcionalidades principais

### Projetos

* Criação de projetos.
* Listagem paginada com filtros opcionais.
* Busca por identificador.
* Atualização parcial.
* Remoção.
* Todo projeto nasce com status `ACTIVE`.
* O dono do projeto é obtido pelo `sub` do JWT, nunca pelo corpo da requisição.

### Tarefas

* Criação de tarefas.
* Listagem paginada com filtros opcionais.
* Busca por identificador.
* Atualização parcial de conteúdo.
* Atribuição ou reatribuição de responsável.
* Mudança de status com validação de transição.
* Remoção.

A tarefa nasce com status `PENDING`. Quando a prioridade não é informada, o domínio assume `MEDIUM`.

Transições de status permitidas:

```text
PENDING     ──▶ IN_PROGRESS
PENDING     ──▶ DONE
IN_PROGRESS ──▶ PENDING
IN_PROGRESS ──▶ DONE
DONE        ──▶ estado terminal
```

---

## 4. Endpoints REST

Todos os endpoints exigem JWT válido. Criar projetos, criar tarefas e atribuir tarefas exigem papel `MANAGER` ou `ADMIN`.

| Método   | Caminho                                                | Descrição                                                |
| -------- | ------------------------------------------------------ | -------------------------------------------------------- |
| `POST`   | `/projects`                                            | Cria um projeto                                          |
| `GET`    | `/projects?ownerId=&status=&page=0&size=20`            | Lista projetos com filtros opcionais e paginação         |
| `GET`    | `/projects/{id}`                                       | Busca projeto por identificador                          |
| `PUT`    | `/projects/{id}`                                       | Atualiza parcialmente um projeto                         |
| `DELETE` | `/projects/{id}`                                       | Remove um projeto                                        |
| `POST`   | `/tasks`                                               | Cria uma tarefa e publica `TaskCreated`                  |
| `GET`    | `/tasks?projectId=&status=&assigneeId=&page=0&size=20` | Lista tarefas com filtros opcionais e paginação          |
| `GET`    | `/tasks/{id}`                                          | Busca tarefa por identificador                           |
| `PUT`    | `/tasks/{id}`                                          | Atualiza parcialmente uma tarefa                         |
| `PATCH`  | `/tasks/{id}/assignee`                                 | Atribui ou reatribui uma tarefa e publica `TaskAssigned` |
| `PATCH`  | `/tasks/{id}/status`                                   | Altera o status da tarefa                                |
| `DELETE` | `/tasks/{id}`                                          | Remove uma tarefa                                        |

### `ProjectResponse`

```json
{
  "id": "8b9b6b85-83e4-4d4c-bdb5-89df8de3a021",
  "name": "Projeto TaskFlow",
  "description": "Projeto para organizar as tarefas da equipe.",
  "ownerId": "11111111-1111-1111-1111-111111111111",
  "status": "ACTIVE",
  "createdAt": "2026-06-15T12:30:00Z"
}
```

### `TaskResponse`

```json
{
  "id": "e6a5d0d5-4a97-4d9b-9a0d-51d82d2b9c91",
  "title": "Revisar documentação",
  "description": "Revisar os endpoints e atualizar o README do serviço.",
  "status": "PENDING",
  "priority": "HIGH",
  "dueDate": "2026-06-30",
  "assigneeId": "22222222-2222-2222-2222-222222222222",
  "projectId": "8b9b6b85-83e4-4d4c-bdb5-89df8de3a021",
  "createdAt": "2026-06-15T12:30:00Z"
}
```

---

## 5. Eventos produzidos

O Task Service publica eventos no tópico `task-events` do Azure Service Bus.

### Envelope comum

```json
{
  "eventId": "2b0b5932-bfc9-4aa0-b36f-2a7110b75d4d",
  "eventType": "TaskCreated",
  "occurredAt": "2026-06-15T12:30:00Z",
  "version": 1,
  "data": {}
}
```

A mensagem também recebe propriedades do Service Bus:

| Propriedade     | Valor                                        |
| --------------- | -------------------------------------------- |
| `messageId`     | `eventId`                                    |
| `subject`       | `eventType`                                  |
| `contentType`   | `application/json`                           |
| `correlationId` | Valor de `X-Correlation-Id`, quando presente |

### Eventos

| Evento         | Quando ocorre                                                             | Dados                                                     |
| -------------- | ------------------------------------------------------------------------- | --------------------------------------------------------- |
| `TaskCreated`  | Ao criar uma tarefa                                                       | `taskId`, `title`, `projectId`, `creatorId`, `assigneeId` |
| `TaskAssigned` | Ao atribuir ou reatribuir uma tarefa pelo endpoint `/tasks/{id}/assignee` | `taskId`, `title`, `assigneeId`, `assignedBy`             |

Quando a tarefa é criada com `assigneeId`, o evento `TaskCreated` carrega esse responsável no campo `assigneeId`. O User Service interpreta esse evento e cria a notificação apropriada. Por isso, a criação da tarefa não publica um segundo evento `TaskAssigned`.

A publicação ocorre depois da persistência da tarefa. Se o broker estiver indisponível, a falha é registrada em log e a operação principal continua concluída.

---

## 6. Tratamento de erros

A API usa um envelope padronizado:

```json
{
  "code": "VALIDATION_ERROR",
  "message": "Erro de validação nos dados informados.",
  "timestamp": "2026-06-15T12:30:00Z",
  "path": "/tasks",
  "details": [
    {
      "field": "title",
      "message": "não pode estar em branco"
    }
  ]
}
```

Principais códigos:

| Código                      | Situação                               |
| --------------------------- | -------------------------------------- |
| `VALIDATION_ERROR`          | Dados inválidos na requisição          |
| `INVALID_REQUEST`           | Parâmetros inválidos ou inconsistentes |
| `PROJECT_NOT_FOUND`         | Projeto não encontrado                 |
| `TASK_NOT_FOUND`            | Tarefa não encontrada                  |
| `INVALID_STATUS_TRANSITION` | Transição de status inválida           |
| `UNAUTHORIZED`              | Token ausente, inválido ou expirado    |
| `FORBIDDEN`                 | Papel insuficiente                     |
| `INTERNAL_ERROR`            | Erro inesperado                        |

---

## 7. Limites do módulo

Este microsserviço não deve:

* Chamar o User Service de forma síncrona.
* Validar `assigneeId` consultando outro microsserviço.
* Consumir eventos.
* Emitir JWT.
* Armazenar ou usar chave privada em produção.
* Colocar segredos reais no GitHub.
* Adicionar dependências de framework no pacote `domain`.

O `creatorId`, `ownerId` e `assignedBy` vêm do `sub` do JWT. O `assigneeId` é aceito como referência externa; se o User Service não encontrar o destinatário ao consumir o evento, a notificação simplesmente não é criada.

---

## 8. Tecnologias utilizadas

* **Java 21**
* **Quarkus 3.36.0**
* **MongoDB Atlas**
* **MongoDB with Panache**
* **Azure Service Bus**
* **Quarkus Azure Service Bus**
* **SmallRye JWT**
* **Hibernate Validator**
* **SmallRye OpenAPI**
* **SmallRye Health**
* **Quarkus Security**
* **Quarkus Logging JSON**
* **REST Assured**
* **JUnit 5**
* **ArchUnit**
* **Testcontainers 2.0.3**

---

## 9. Como rodar localmente

### Pré-requisitos

* JDK 21
* Docker em execução
* Maven ou Maven Wrapper

Em desenvolvimento e testes, não é necessário configurar MongoDB Atlas nem Azure Service Bus manualmente. O Quarkus Dev Services sobe os containers necessários.

### Rodar em modo desenvolvimento

```bash
./mvnw quarkus:dev
```

A aplicação ficará disponível em:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/q/swagger-ui
```

OpenAPI:

```text
http://localhost:8080/q/openapi
```

Health:

```text
http://localhost:8080/q/health
```

---

## 10. Dados de desenvolvimento

No perfil `%dev`, a aplicação cria dados de demonstração automaticamente.

| Referência              | UUID                                   |
| ----------------------- | -------------------------------------- |
| Dono do projeto         | `11111111-1111-1111-1111-111111111111` |
| Responsável das tarefas | `22222222-2222-2222-2222-222222222222` |

Esses identificadores são apenas referências externas de usuários. Eles facilitam a inspeção manual da API no Swagger.

O semeador grava diretamente pelos repositórios e não publica eventos no Service Bus durante a inicialização.

---

## 11. Chaves JWT em desenvolvimento e produção

O arquivo abaixo é usado em desenvolvimento e testes para validar tokens:

```text
src/main/resources/publicKey.pem
```

O arquivo abaixo existe apenas para testes automatizados, porque os testes precisam gerar JWTs válidos:

```text
src/main/resources/privateKey.pem
```

Essas chaves podem ficar versionadas somente se forem fixtures locais, criadas exclusivamente para desenvolvimento e testes.

Em produção, o Task Service usa apenas:

```env
JWT_PUBLIC_KEY=
```

O Task Service não usa chave privada em runtime e não emite JWT.

---

## 12. Azure Service Bus Emulator

Para desenvolvimento e testes, o projeto usa o emulador do Azure Service Bus.

A configuração local das entidades fica em:

```text
src/main/azure/servicebus-emulator/config.json
```

Esse arquivo deve declarar pelo menos:

```text
namespace: sbemulatorns
topic: task-events
subscription: user-notifications
```

O Task Service usa apenas o tópico para publicar eventos. A subscription existe localmente para que os testes consigam ler as mensagens publicadas e para manter compatibilidade com o fluxo do User Service.

---

## 13. Variáveis de ambiente para produção

Copie `.env.example` para `.env` quando precisar simular produção localmente.

```bash
cp .env.example .env
```

Variáveis esperadas no perfil `%prod`:

| Variável                       | Descrição                                   |
| ------------------------------ | ------------------------------------------- |
| `QUARKUS_PROFILE`              | Perfil da aplicação. Use `prod` em produção |
| `MONGODB_CONNECTION_STRING`    | Connection string do MongoDB Atlas          |
| `MONGODB_DATABASE`             | Nome do banco. Padrão: `taskflow`           |
| `JWT_PUBLIC_KEY`               | Chave pública RSA em formato PEM            |
| `SERVICEBUS_CONNECTION_STRING` | Connection string do Azure Service Bus      |
| `SERVICEBUS_TOPIC`             | Nome do tópico. Padrão: `task-events`       |

A variável `SERVICEBUS_SUBSCRIPTION` não é necessária em produção neste microsserviço, porque o Task Service não consome eventos.

---

## 14. Testes

Para executar os testes:

```bash
./mvnw clean test
```

Os testes cobrem:

* Regras de domínio
* Casos de uso da camada `application`
* Repositórios MongoDB
* Endpoints REST
* Validação JWT
* Autorização por papel
* Publicação de eventos no Service Bus
* Correlação via `X-Correlation-Id`
* Envelope de erros
* Documento OpenAPI
* Regras de arquitetura com ArchUnit

Também é possível executar:

```bash
./mvnw clean verify
```

---

## 15. Build da aplicação

### Build JVM

```bash
./mvnw package
```

### Build da imagem Docker JVM

```bash
docker build -f src/main/docker/Dockerfile.jvm -t taskflow-task-service:jvm .
```

### Rodar localmente com Docker

```bash
docker run --rm -p 8080:8080 --env-file .env taskflow-task-service:jvm
```

### Build nativo opcional

```bash
./mvnw package -Dnative -Dquarkus.native.container-build=true
docker build -f src/main/docker/Dockerfile.native-micro -t taskflow-task-service:native .
```

---

## 16. Nome dos alunos

* Bernardo Gazola
* Emmanuel Victorio Sousa de Araujo
* Icaro Henrique Ales Nery
* Misael Vicente Rodrigues
* Otávio Augusto Ribeiro da Silva

---

## 17. Links

* Docker Hub:
* Swagger local: `http://localhost:8080/q/swagger-ui`
* OpenAPI local: `http://localhost:8080/q/openapi`
* Repositório do User Service: https://github.com/bernardogazola/taskflow-user-service
* Repositório do BFF: https://github.com/bernardogazola/taskflow-bff
* Repositório da Azure Function: https://github.com/bernardogazola/taskflow-enrichment-function
* Repositório do Frontend: https://github.com/bernardogazola/taskflow-frontend
* Repositório do API Gateway: https://github.com/bernardogazola/taskflow-api-gateway
