# Backend P4 Prova — Aluno Online + Spring Security (JWT)

API REST do sistema **Aluno Online** (CRUD de Aluno, Professor, Disciplina e Matrícula)
com autenticação via **Spring Security + JWT**, persistindo em **MySQL**.

Este projeto combina:
- Estrutura, CRUD e modelo de dados do projeto `P3_apiAlunoOnline`;
- Camada de segurança (Spring Security + JWT) do projeto `apiBackend_P4`.

## Tecnologias
- Java 21 / Spring Boot 3.5.5
- Spring Web, Spring Data JPA, Spring Validation
- Spring Security + JWT (`com.auth0:java-jwt`)
- SpringDoc OpenAPI (Swagger UI)
- MySQL
- Lombok

## Estrutura do projeto
```
src/main/java/br/com/alunoonline/api
├── AlunoOnlineApplication.java      # classe principal
├── controller/                      # endpoints REST
├── service/                         # regras de negócio
├── repository/                      # acesso a dados (JpaRepository)
├── model/                           # entidades JPA (inclui Usuario)
├── dtos/                            # objetos de transferência
├── enums/                           # MatriculaStatusEnum
└── infra/
    ├── security/                    # Spring Security + JWT
    ├── springdoc/                   # configuração do Swagger
    ├── exception/                   # tratador global de erros
    └── DatabaseSeeder.java          # carga de dados de teste
```

## Pré-requisitos
- JDK 21 (ex.: Amazon Corretto 21)
- MySQL em execução, com o banco **`backend_p4_prova`** já criado

## Configuração do banco
Ajuste usuário/senha em `src/main/resources/application.properties` se necessário:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/backend_p4_prova
spring.datasource.username=root
spring.datasource.password=123
```

As tabelas são criadas automaticamente pelo Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

O segredo do JWT pode ser definido pela variável de ambiente `JWT_SECRET`
(padrão `12345678` se não definida).

## Como rodar
```bash
./mvnw spring-boot:run
```
A API sobe em `http://localhost:8080`.

## Dados de teste (seeder)
Ao subir a aplicação com o banco **vazio**, a classe `infra/DatabaseSeeder` insere
automaticamente 5 registros de cada model (Professores, Alunos, Disciplinas, Matrículas)
e 5 usuários. Se o banco já tiver dados, ele não faz nada (seguro reiniciar).

Usuários criados (senha igual para todos): **`123456`**
- `roberto`, `maria`, `joao`, `ana`, `lucas`

Para forçar uma nova carga, esvazie as tabelas (ou recrie o banco) e reinicie a aplicação.

## Autenticação
Todos os endpoints exigem token JWT, **exceto**:
- `POST /cadastros` — cria um usuário (`{ "login": "...", "senha": "..." }`)
- `POST /login` — autentica e retorna o token (`{ "login": "...", "senha": "..." }`)

Use o token retornado no header das demais requisições:
```
Authorization: Bearer <token>
```

## Documentação / testes
- **Swagger UI**: `http://localhost:8080/swagger-ui.html` — clique em **Authorize** e cole o
  token obtido no `POST /login` (apenas o token, sem `Bearer`). O esquema Bearer JWT é global,
  então após autorizar todos os endpoints recebem o header automaticamente.
- **Arquivo `requests.http`** (na raiz): exemplos prontos para o HTTP Client do IntelliJ ou a
  extensão *REST Client* do VS Code. Rode o `Login` primeiro — ele captura o token automaticamente.

## Endpoints (protegidos por JWT)
| Recurso     | Método e rota                          | Descrição                          |
|-------------|----------------------------------------|------------------------------------|
| Alunos      | `POST /alunos`                         | criar aluno                        |
|             | `GET /alunos`                          | listar todos                       |
|             | `GET /alunos/{id}`                      | buscar por id                      |
|             | `PUT /alunos/{id}`                      | atualizar                          |
|             | `DELETE /alunos/{id}`                   | remover                            |
| Professores | `POST /professores`                    | criar professor                    |
|             | `GET /professores`                     | listar todos                       |
|             | `GET /professores/{id}`                 | buscar por id                      |
|             | `PUT /professores/{id}`                 | atualizar                          |
|             | `DELETE /professores/{id}`              | remover                            |
| Disciplinas | `POST /disciplinas`                    | criar disciplina                   |
|             | `GET /disciplinas`                     | listar todas                       |
|             | `GET /disciplinas/{id}`                 | buscar por id                      |
|             | `PUT /disciplinas/{id}`                 | atualizar                          |
|             | `DELETE /disciplinas/{id}`              | remover                            |
| Matrículas  | `POST /matriculas`                     | matricular aluno (status MATRICULADO) |
|             | `GET /matriculas`                      | listar todas                       |
|             | `PATCH /matriculas/trancar/{id}`        | trancar matrícula                  |
|             | `PATCH /matriculas/atualizar-notas/{id}`| atualizar notas (calcula aprovação)|

## Autenticação (público)
| Método e rota     | Descrição                          |
|-------------------|------------------------------------|
| `POST /cadastros` | cadastrar usuário                  |
| `POST /login`     | autenticar e obter o token JWT     |
