# Backend P4 Prova — Aluno Online + Spring Security (JWT)

API REST do sistema **Aluno Online** (CRUD de Aluno, Professor, Disciplina e Matrícula)
com autenticação via **Spring Security + JWT**, persistindo em **MySQL**.

Combina:
- Estrutura, CRUD e modelo de dados do projeto `P3_apiAlunoOnline`;
- Camada de segurança (Spring Security + JWT) do projeto `apiBackend_P4`.

## Tecnologias
- Java 17 / Spring Boot 3.5.5
- Spring Web, Spring Data JPA, Spring Validation
- Spring Security + JWT (com.auth0:java-jwt)
- SpringDoc OpenAPI (Swagger UI)
- MySQL
- Lombok

## Documentação / testes
- **Swagger UI**: `http://localhost:8080/swagger-ui.html` — clique em **Authorize** e cole o token
  obtido no `POST /login` (formato Bearer JWT) para testar os endpoints protegidos.
- **Arquivo `requests.http`** (na raiz): exemplos prontos para o HTTP Client do IntelliJ ou a
  extensão *REST Client* do VS Code. Rode o `Login` primeiro — ele captura o token automaticamente.

## Configuração do banco
Banco MySQL já criado: **`backend_p4_prova`**.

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

## Endpoints principais (protegidos)
| Recurso     | Base            | Operações                                              |
|-------------|-----------------|--------------------------------------------------------|
| Alunos      | `/alunos`       | POST, GET, GET/{id}, PUT/{id}, DELETE/{id}             |
| Professores | `/professores`  | POST, GET, GET/{id}, PUT/{id}, DELETE/{id}             |
| Disciplinas | `/disciplinas`  | POST, GET, GET/{id}, PUT/{id}, DELETE/{id}             |
| Matrículas  | `/matriculas`   | POST, PATCH `/trancar/{id}`, PATCH `/atualizar-notas/{id}` |
