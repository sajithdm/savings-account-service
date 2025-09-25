# Savings Account Service

This is a simple Spring Boot project for managing customer bank accounts. Supports account creation with rules for maximum accounts and nickname validation.

## Features
- Create bank accounts with customer name and nickname.
- Prevent offensive nicknames.
- Limit accounts per customer to 5.
- Exception handling for validation and database errors.

## Requirements
- Java 17+
- Maven
- PostgresSQL (In production mode)

## Running the App
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev ( Development mode)
mvn spring-boot:run -Dspring-boot.run.profiles=prod ( Production mode )
```

## Testing
```bash
mvn verity
```
## Sample curl requests
curl -X POST http://localhost:8080/accounts -H "Content-Type: application/json" \
  -d '{
        "customerName": "Sajith Madurachchi",
        "nickName": "HolidaySavings"
      }'
curl -X GET http://localhost:8080/accounts

## Error Handling
- IllegalArgumentException → Invalid input (e.g., offensive nickname).
- IllegalStateException → Business rule violation (e.g., >5 accounts).
- DataAccessException → Database unavailable or query issues.

## Notes
- Redis caching has been added for GET calls in production mode to reduce load on database.

## ToDo
- Only handles http traffic. Should be enhanced to handle https traffic in production environment.
- Use proper authentication and authorization framework ( e.g. OIDC)
- Containerize the app with Docker
- Add API documentation with Swagger/OpenAPI
- Add more unit and integration tests with real Postgres & Redis
- Enhance Account table with more fields ( e.g. Balance, isActive, createdDate, lastUpdatedDate, remarks )
- Improve validations (e.g. more customer validation, stronger nickname rules)









