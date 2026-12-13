# ApiKit Spring Sample

A Product CRUD API built with apikit, using in-memory H2.

From the repository root:

```bash
./mvnw clean install -DskipTests
./mvnw -pl apikit-spring-sample spring-boot:run
```

Create a product:

```bash
curl -i -H 'Content-Type: application/json' \
  -d '{"name":"Mouse","price":25}' localhost:8080/products
```

Search, then get one using the returned `id`:

```bash
curl -i 'localhost:8080/products?name=Mo&size=10&sort=price,desc'
curl -i localhost:8080/products/{id}
```

Update and delete:

```bash
curl -i -X PUT -H 'Content-Type: application/json' \
  -d '{"name":"Mouse Pro","price":40}' localhost:8080/products/{id}
curl -i -X DELETE localhost:8080/products/{id}
```

Errors are returned as `application/problem+json`:

```bash
curl -i 'localhost:8080/products?sort=id'   # 400
```