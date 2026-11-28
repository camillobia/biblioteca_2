# API Biblioteca — CloudTech Solutions

API REST em **Java 21 + Spring Boot 4** para gerenciar o acervo de livros de uma biblioteca. O projeto também aplica práticas de DevOps: Git/GitHub, testes manuais no Thunder Client, testes automatizados com JUnit 5 + MockMvc, integração contínua com GitHub Actions e deploy na Railway.

**URL pública (Railway):** `https://SEU-PROJETO.up.railway.app` ← substitua depois do deploy

## Modelo `Livro`

| Campo | Tipo | Descrição |
|---|---|---|
| id | Long | Código de identificação (gerado automaticamente) |
| titulo | String | Título do livro |
| autor | String | Nome do autor |
| editora | String | Editora |
| ano | Integer | Ano de publicação |
| categoria | String | Categoria |
| status | String | `Disponível` ou `Emprestado` |

## Endpoints

| Método | Rota | Descrição | Resposta |
|---|---|---|---|
| GET | `/` | Mensagem de boas-vindas | 200 |
| GET | `/livros` | Lista os livros cadastrados | 200 |
| POST | `/livros/cadastrar` | Cadastra um livro | 201 / 400 |
| PUT | `/livros/alterar/{id}` | Altera um livro | 200 / 404 / 400 |
| GET | `/livros/{id}` | Consulta um livro pelo id | 200 / 404 |
| DELETE | `/livros/deletar/{id}` | Remove um livro (extra) | 204 / 404 |
| GET | `/documentacao` | Lista os endpoints | 200 |
| GET | `/status` | Status da aplicação (extra) | 200 |

### Exemplos

`POST /livros/cadastrar`
```json
{
  "titulo": "Banco de Dados para Iniciantes",
  "autor": "Maria Souza",
  "editora": "EduTech",
  "ano": 2023,
  "categoria": "Informática",
  "status": "Disponível"
}
```

`GET /livros/999` → **404**
```json
{ "erro": "Livro com id 999 não encontrado" }
```

O acervo fica em memória e começa com 2 livros (ids 1 e 2). Tudo volta a esse estado quando a aplicação reinicia.

## Estrutura

```
biblioteca_2/
├── src/main/java/biblioteca/
│   ├── BibliotecaApplication.java
│   ├── model/        Livro.java
│   ├── controller/   LivroController.java, HomeController.java, TratamentoErros.java
│   └── service/      LivroService.java
├── src/test/java/biblioteca/LivroControllerTest.java
├── thunder-tests/    coleção do Thunder Client
├── .github/workflows/pipeline.yml
├── Dockerfile, railway.json, pom.xml, README.md, .gitignore
```

## Como executar

Pré-requisitos: **JDK 21+** (o Maven vem pelo wrapper `mvnw`).

```bash
./mvnw spring-boot:run    # http://localhost:8080
./mvnw test        # testes JUnit 5 + MockMvc
./mvnw clean package    # gera target/biblioteca_2.jar
```

## Testes manuais (Thunder Client)

Importe `thunder-tests/thunder-collection_biblioteca.json` (Collections → Import) e `thunder-environment_local.json` (Env → Import). As requisições seguem a ordem 1–7 do enunciado. Para testar em produção, troque `baseUrl` pela URL da Railway.

## CI — GitHub Actions

O arquivo `.github/workflows/pipeline.yml` roda a cada push e pull request. Ele faz checkout → configura o Java 21 → baixa as dependências e compila com Maven → executa os testes → gera o `.jar` → publica o `.jar` e os relatórios de teste como artefatos.

## Deploy — Railway

O projeto é criado na Railway a partir deste repositório do GitHub, com build pelo `Dockerfile`. A porta vem da variável `PORT` (`server.port=${PORT:8080}`), e a cada push na `main` a Railway faz um novo deploy.

> No Windows, use `.\mvnw.cmd` no lugar de `./mvnw`.
