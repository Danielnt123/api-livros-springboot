# api-livros-springboot

API REST de catálogo de livros (consultar, cadastrar, atualizar e excluir), desenvolvida para a atividade **AV2 – Revisão 2** da disciplina Backend Frameworks.

## Tecnologias e versões

| Item | Versão |
|---|---|
| Java | 25 (propriedade `java.version` no `pom.xml`; ajuste para a versão do seu JDK, ex.: 21) |
| Spring Boot | 3.5.8 |
| Maven | via Maven Wrapper (3.9.11) |
| Banco de dados | H2 Database (modo arquivo) |

## Dependências selecionadas (Spring Initializr)

- Spring Web
- Spring Data JPA
- H2 Database
- Validation (para validar os campos obrigatórios)

## Pré-requisitos

- JDK instalado (versão compatível com `java.version` do `pom.xml`)
- Acesso à internet na primeira execução (download das dependências e do Maven pelo wrapper)

## Como executar

```bash
git clone https://github.com/SEU-USUARIO/api-livros-springboot.git
cd api-livros-springboot

# Linux/macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

A API ficará disponível em `http://localhost:8080`. Para rodar os testes automatizados: `./mvnw test`.

## Banco de dados

Configuração em `src/main/resources/application.properties`:

- H2 **em arquivo** (`jdbc:h2:file:./data/livrosdb`): os dados persistem entre reinicializações (pasta `data/`, ignorada pelo Git).
- Tabela criada pelo mapeamento JPA (`spring.jpa.hibernate.ddl-auto=update`).
- Console do H2: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/livrosdb`, usuário `sa`, senha vazia).
- **Carga inicial:** `config/DadosIniciais.java` (`CommandLineRunner`) insere os três livros iniciais somente se ainda não existirem (verifica título + autor). Reiniciar não duplica.
- Para recomeçar do zero, apague a pasta `data/`.

## Estrutura

```
src/main/java/br/com/seunome/apilivros/
├── ApiLivrosApplication.java
├── config/DadosIniciais.java
├── controller/LivroController.java
├── dto/ListaLivrosResponse.java
├── exception/{GlobalExceptionHandler, LivroNaoEncontradoException}.java
├── model/Livro.java
└── repository/LivroRepository.java
```

## Rotas

### GET /livros — 200 OK

```json
{
  "quantidade": 3,
  "livros": [
    {"id": 1, "titulo": "Harry Potter e a Pedra Filosofal", "autor": "J. K. Rowling", "ano": 1997, "genero": "Fantasia"},
    {"id": 2, "titulo": "O Hobbit", "autor": "J. R. R. Tolkien", "ano": 1937, "genero": "Fantasia"},
    {"id": 3, "titulo": "Dom Casmurro", "autor": "Machado de Assis", "ano": 1899, "genero": "Romance"}
  ]
}
```

### POST /livros — 201 Created

```bash
curl -X POST http://localhost:8080/livros -H "Content-Type: application/json" \
  -d '{"titulo":"A Sociedade do Anel","autor":"J. R. R. Tolkien","ano":1954,"genero":"Fantasia"}'
```
```json
{"id": 4, "titulo": "A Sociedade do Anel", "autor": "J. R. R. Tolkien", "ano": 1954, "genero": "Fantasia"}
```

Campo obrigatório ausente/inválido → **400 Bad Request**:

```json
{
  "timestamp": "2026-11-30T10:00:00",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos: O campo 'autor' é obrigatório",
  "detalhes": ["O campo 'autor' é obrigatório"]
}
```

### PUT /livros/{id} — 200 OK

```bash
curl -X PUT http://localhost:8080/livros/2 -H "Content-Type: application/json" \
  -d '{"titulo":"O Hobbit — Edição revisada","autor":"J. R. R. Tolkien","ano":1937,"genero":"Fantasia"}'
```

Retorna o livro atualizado. ID inexistente → **404 Not Found**; dados inválidos → **400**.

### DELETE /livros/{id} — 204 No Content

```bash
curl -X DELETE http://localhost:8080/livros/3
```

ID inexistente → **404 Not Found**:

```json
{"timestamp": "...", "status": 404, "erro": "Not Found", "mensagem": "Livro com id 9999 não encontrado"}
```

## Tratamento de erros

| Situação | Status |
|---|---|
| Campo obrigatório ausente/inválido, JSON malformado, id não numérico | 400 |
| Livro inexistente (PUT/DELETE) | 404 |
| Falha de persistência (banco) | 500 |

## Testes

- **Automatizados:** `./mvnw test` (`LivroControllerTest`, cobre os cenários do enunciado).
- **Manuais:** `docs/testar-api.sh` executa os 10 testes obrigatórios com `curl`.
  Gere as evidências com `./docs/testar-api.sh | tee docs/evidencias-testes.txt` (API rodando) e/ou anexe prints do Thunder Client/Postman em `docs/`.
