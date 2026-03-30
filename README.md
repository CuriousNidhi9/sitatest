# Microservices Test Project

A multi-module Maven project with two Spring Boot microservices: **UserService** and **OrderService**.

# Architecture

```
┌─────────────────────┐    HTTP (REST)     ┌─────────────────────┐
│                     │◄───────────────────│                     │
│    UserService      │   GET /users/{id}  │    OrderService     │
│    (port 8081)      │                    │    (port 8082)      │
│                     │                    │                     │
│    H2: userdb       │                    │    H2: orderdb      │
└─────────────────────┘                    └─────────────────────┘
```

- **UserService** manages user CRUD operations on port `8081`.
- **OrderService** manages order CRUD operations on port `8082` and validates user existence by calling UserService before creating an order.

## Assumptions

1. **No service discovery** -- OrderService calls UserService via a hardcoded base URL ('http://Localhost:8081*) configured in 'application.yt
2. **No security/authentication** -- all endpoints are open. The 'password field on User is stored as plain text (out of scope).
3. **No API Gateway** -- each service is accessed directly on its own port.
4. **Duplicate user handling is not implemented** (explicitly excluded by requirements).
5. **DOs** are used for request/response payloads to decouple from JPA entities.
6. **In-memory H2 databases** -- data is lost on restart. Each service uses its own database.
7. **Both services must be running** for order creation to succeed, since OrderService validates users against UserService over HTTP.

## Technology Stack

| Component            | Version / Choice                    |
|----------------------|-------------------------------------|
| Java                 | 21                                  |
| Spring Boot          | 3.4.4                               |
| Build Tool           | Maven                               |
| Database             | H2 (in-memory)                      |
| Inter-service HTTP   | Spring RestClient                   |
| Testing              | JUnit 5, Mockito, MockMvc           |
| Coverage             | JaCoCo                              |

## Prerequisites

- Java 17+
- Maven 3.9+

# Build

From the project root:

```bash
mvn clean install
```

## Run

Start each service in a separate terminal:

```bash
# Terminal 1 -- UserService
cd user-service 
mvn spring-boot: run

# Terminal 2 -- OrderService
cd order-service 
mvn spring-boot: run
```

Or run the packaged JARs:

```bash
java -jar user-service/target/user-service-1.0.0-SNAPSHOT. jar 
java -jar order-service/target/order-service-1.0.0-SNAPSHOT. jar
```

## Run Tests

```bash
# ALl modules
mvn clean test

# Single module
mvn clean test -pl user-service 
mvn clean test -pl order-service
```

## View Coverage Reports

After running tests, JaCoCo HTML reports are generated at:

- `user-service/target/site/jacoco/index.html`
- `order-service/target/site/jacoco/index.html`

## H2 Console

Both services expose the H2 console for debugging:

- UserService: http://ocalhost:8081/h2-console (JDBC URL: `jdbc:h2:mem:userdb`)
- OrderService: http://Localhost:8082/h2-console (UDBC URL: `jdbe:h2:mem:orderdb`)

## API Documentation

### UserService (port 8081)

#### Create User
```bash
curl -X POST http://localhost:8081/users \
  -H "Content-Type: application/json"\
  -d '{"username": "john","password": "secret", "email": "john@example.com"}
```

Response: `201 Created`

#### Get User by ID
```bash
curl http://localhost: 8081/users/1
```
Response: `200 0K`

#### Update User
```bash
curl -X PUT http://Localhost:8081/users/1 \
  -H "Content-Type: application/json" \
  -d '{"username": "john_updated", "password" : "newsecret", "email": "john.new@example.com"}'
```
Response: `200 0K`

#### DeLete User
```bash
curl -X DELETE http://Localhost:8081/users/1
```
Response: `204 No Content`

### OrderService (port 8082)
#### Create Order
```bash
curl -X POST http://localhost:8082/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":1, "product": "Laptop", "quantity" :2, "price" :999.99}
```
Response: `201 Created (requires UserService running and user with ID 1 to exist)`

#### Get Order by ID
```bash
curl http://localhost:8082/orders/1
```
Response: `200 OK`

#### Update Order
```bash
curl -X PUT http://localhost:8082/orders/1 \
  -H "Content-Type: application/json" \
  -d '{"userId":1, "product": "Phone", "quantity":3, "price":599.99}'
```
Response: `200 0K`

#### Delete Order
```bash
curL -X DELETE http://Localhost:8082/orders/1
```
Response: `204 No Content`

### Error Responses

All errors return a JSON body:
```json
{
  "status": 404,
  "message": "User not found with id: 99",
  "timestamp": "2026-03-27T12:00:00"
}
```

| HTTP Status | Scenario                  |
|-------------|---------------------------|
| 404         | User or Order not found   |
| 500         | Unexpected server error   |