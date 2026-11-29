# Baozi Store - API REST

API REST em Java + Spring Boot + Spring Data JPA (H2 por padrão, MySQL opcional).

## Executar
```
mvn spring-boot:run
```
API em http://localhost:8080 | Console H2: http://localhost:8080/h2-console

## Endpoints (clientes, produtos, pedidos)
POST /{recurso} | GET /{recurso} | GET /{recurso}/{id} | DELETE /{recurso}/{id} | PUT /{recurso}/{id} (opcional)

Exemplo de pedido: `POST /pedidos` com `{ "clienteId": 1, "produtoId": 1, "quantidade": 3 }`
