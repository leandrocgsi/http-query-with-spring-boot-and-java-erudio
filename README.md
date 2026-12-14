# HTTP QUERY with Spring Boot and Java

A mesma busca de livros exposta de três formas, para comparar o método `QUERY` ([RFC 10008](https://www.rfc-editor.org/info/rfc10008/)) com `GET` e `POST`.

Java 25, Spring Boot 4.2 (Spring Framework 7.1), MySQL, Flyway, Dozer, springdoc e Testcontainers.

## Estrutura

| Pasta | Conteúdo |
|---|---|
| [api/](api) | código Java e build com Maven |
| [Collections/](Collections) | collection do Postman e exemplos em `.http` |

## Endpoints

| Método | Path | Onde vão os filtros | Safe e idempotente |
|---|---|---|---|
| `GET` | `/api/book/v1` | query string | sim |
| `POST` | `/api/book/v1/search` | body | não |
| `QUERY` | `/api/book/v1` | body | sim |
| `GET` | `/api/book/v1/{id}` | path | sim |

Filtros: `author`, `title`, `minPrice` e `maxPrice`. Todos são opcionais.

## Rodar

```bash
docker run -d --name http-query-db -p 3306:3306 -e MYSQL_ROOT_PASSWORD=admin123 -e MYSQL_DATABASE=http_query_with_spring_boot_and_java_erudio mysql:9.1.0
cd api
./mvnw spring-boot:run
```

Se a porta 3306 já estiver em uso, publique em outra (`-p 3307:3306`) e defina `SPRING_DATASOURCE_URL` com a nova porta.

```bash
curl -X QUERY -H "Content-Type: application/json" -d '{"author":"martin","minPrice":80,"maxPrice":100}' http://localhost:8080/api/book/v1
```

Mais exemplos em [requests.http](Collections/requests.http). No Postman, importe [http-query.postman_collection.json](Collections/http-query.postman_collection.json). A variável `baseUrl` aponta para `http://localhost:8080`.

## Testar

```bash
cd api
./mvnw clean package
```

Os testes sobem o MySQL com Testcontainers, então o Docker precisa estar rodando.

## Limitações

- O Swagger UI (`/swagger-ui/index.html`) não lista a operação `QUERY`. O springdoc 3.2.1 gera OpenAPI 3.1 e omite o método sem avisar.
- O Spring 7.1 ainda não tem `@QueryMapping`. Use `@RequestMapping(method = RequestMethod.QUERY)`.
- `QUERY` pode ser cacheado, mas o cache precisa considerar o body. Antes de usar em produção, confira se o proxy, o gateway e o CDN aceitam o método.
