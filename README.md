# Sistema de Biblioteca — Microsserviço de Livros

API REST responsável pelo gerenciamento do catálogo de livros, controle de estoque/disponibilidade, pesquisas paginadas e integração de autorização com o microsserviço de usuários via JWT e OpenFeign.

---

## Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 4.1.2** (Web MVC, Data JPA, Security, Validation)
- **Spring Cloud OpenFeign** (`2025.1.4`)
- **PostgreSQL**
- **JWT (`jjwt` 0.12.6)**
- **MapStruct 1.6.3** & **Lombok**
- **SpringDoc OpenAPI / Swagger UI 3.2.0**
- **JUnit 5** & **Mockito** (`@WebMvcTest` / `MockMvc`)
- **Gradle** & **Docker**

---

## Funcionalidades

- Cadastro, consulta por ID, consulta por ISBN, atualização parcial e exclusão de livros
- Listagem e buscas paginadas e ordenadas por **título**, **autor**, **categoria** e **disponíveis**
- Controle de disponibilidade:
  - Bloqueio de quantidades negativas no cadastro e na atualização
  - Recálculo automático de `quantidadeDisponivel` ao alterar `quantidadeTotal`, preservando exemplares já emprestados
  - Endpoints para consulta de disponibilidade, diminuição e aumento de estoque
- Autenticação e controle de acesso por perfil (`ADMIN` e `USER`) validando o token JWT e consultando a role no microsserviço de usuários (`/usuario/me`)
- Tratamento global de exceções (`GlobalHandlerException`)

---

## Endpoints Principais

### Documentação (Público)
- **Swagger UI:** `http://localhost:8081/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8081/v3/api-docs`

### Livros (`/livros`)

| Método | Rota | Permissão | Descrição |
| :--- | :--- | :--- | :--- |
| `POST` | `/livros` | `ADMIN` | Cadastra um novo livro |
| `GET` | `/livros` | `ADMIN`, `USER` | Lista livros de forma paginada e ordenada |
| `GET` | `/livros/{id}` | `ADMIN`, `USER` | Consulta um livro por ID |
| `GET` | `/livros/titulo?titulo=...` | `ADMIN`, `USER` | Pesquisa livros por título (paginado) |
| `GET` | `/livros/autor?autor=...` | `ADMIN`, `USER` | Pesquisa livros por autor (paginado) |
| `GET` | `/livros/isbn/{isbn}` | `ADMIN`, `USER` | Consulta um livro pelo ISBN |
| `GET` | `/livros/categoria?categoria=...` | `ADMIN`, `USER` | Pesquisa livros por categoria (paginado) |
| `GET` | `/livros/disponiveis` | `ADMIN`, `USER` | Lista livros com estoque disponível (paginado) |
| `GET` | `/livros/{id}/disponibilidade` | `ADMIN`, `USER` | Verifica disponibilidade e quantidades de um livro |
| `PATCH` | `/livros/{id}` | `ADMIN` | Atualiza parcialmente os dados de um livro |
| `PATCH` | `/livros/{id}/disponibilidade/diminuir?quantidade=1` | `ADMIN` | Diminui a quantidade disponível |
| `PATCH` | `/livros/{id}/disponibilidade/aumentar?quantidade=1` | `ADMIN` | Aumenta a quantidade disponível |
| `DELETE` | `/livros/{id}` | `ADMIN` | Exclui um livro por ID |

> As listagens paginadas aceitam os parâmetros `page`, `size` e `sort` (padrão: `size=10`, `sort=titulo,asc`).

---

## Como Executar Localmente

### Via Gradle

1. Certifique-se de que o PostgreSQL e o microsserviço de **usuários** estejam em execução.
2. Configure o arquivo `.env` na raiz do projeto.
3. Execute:

```bash
./gradlew bootRun
```

### Via Docker

1. Gere o `.jar` da aplicação:

```bash
./gradlew bootJar
```

2. Construa a imagem Docker:

```bash
docker build -t biblioteca-livro .
```

3. Crie a rede compartilhada (caso ainda não exista) e inicie o container com seu `.env.docker`:

```bash
docker network create biblioteca-network
docker run -d --name biblioteca-livro --network biblioteca-network --env-file .env.docker -p 8081:8081 biblioteca-livro
```

---

## Testes

Para rodar todos os testes (requer PostgreSQL disponível para `LivroApplicationTests`):

```bash
./gradlew test
```

Para rodar apenas os testes unitários e de controller (sem necessidade de banco):

```bash
./gradlew test --tests com.biblioteca.livro.business.LivroServiceTest --tests com.biblioteca.livro.controller.LivroControllerTest
```

---

## CI (GitHub Actions)

O workflow em `.github/workflows/gradle.yml` executa `./gradlew build` com PostgreSQL 16 em Pull Requests direcionados às branches `develop` e `master`.

---

## Autor

Lucas Vinícius
