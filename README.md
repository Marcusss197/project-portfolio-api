# Project Portfolio API

API REST pra gerenciar o portfólio de projetos de uma empresa. Cobre o ciclo de vida completo: análise de viabilidade, equipe, orçamento, risco e status até o projeto ser encerrado.

## Stack

- Java 17
- Spring Boot 3
- Spring Data JPA / Hibernate
- PostgreSQL
- Spring Security (usuário fixo em memória)
- Swagger/OpenAPI (springdoc)
- JUnit 5 + Mockito

## Rodando o projeto

Sobe o banco primeiro:

```bash
docker-compose up -d
```

Depois roda a aplicação:

```bash
./mvnw spring-boot:run
```

Sobe em `http://localhost:8080`. O Swagger fica em `/swagger-ui.html`.

Login pros endpoints autenticados (Basic Auth): `admin` / `admin123`.

Testes:

```bash
./mvnw test
```

## Algumas decisões

A API de membros mockada eu resolvi fazer como um controller dentro do próprio projeto mesmo (`MemberController`), pra não ter que subir outro serviço só pra isso. Ele que cuida de criar/consultar membro por nome e atribuição, e o `ProjectService` só usa esses dados na hora de alocar.

O nível de risco não fica salvo no banco, ele é recalculado toda vez que monto a resposta do projeto. Fiz assim porque orçamento e prazo podem mudar num update e eu não queria ficar com um campo de risco desatualizado.

Na alocação de membros (`POST /api/projects/{id}/members`) eu apago as alocações antigas e recrio tudo com o payload que chega. É mais simples do que ficar comparando lista antiga com a nova, mas por outro lado o endpoint sempre espera a lista completa, não dá pra só "adicionar um membro".

Pra transição de status usei uma lista ordenada mesmo (`StatusTransitionValidator`), valida se o próximo status bate com o esperado. CANCELADO é tratado à parte, pode acontecer a qualquer momento menos se já tiver ENCERRADO ou CANCELADO.

Projeto só pode ser excluído se não estiver em INICIADO, EM_ANDAMENTO ou ENCERRADO, isso é validado no service antes de mexer no repository.

O `GET /api/projects` aceita filtro por status e por nome (parcial, ignora case), pode combinar os dois ou usar isolado, com paginação do Spring Data normal.

## Endpoints

| Método | Rota | O que faz |
|---|---|---|
| POST | /api/members | cria membro (mock da API externa) |
| GET | /api/members | lista membros |
| POST | /api/projects | cria projeto |
| PUT | /api/projects/{id} | atualiza projeto |
| GET | /api/projects | lista projetos, com paginação e filtro |
| GET | /api/projects/{id} | busca projeto por id |
| PATCH | /api/projects/{id}/status | muda status |
| POST | /api/projects/{id}/members | aloca membros |
| DELETE | /api/projects/{id} | exclui projeto |
| GET | /api/reports/portfolio | relatório do portfólio |

## Fica pra próxima

- Endpoint de membro não tem paginação nem busca, deixei simples já que é só o mock
- O relatório carrega tudo em memória pra agregar. Resolve bem pro volume daqui, mas numa base grande valeria migrar pra query agregada direto no banco
- Segurança é só usuário/senha fixo mesmo, sem token nem nada mais elaborado
