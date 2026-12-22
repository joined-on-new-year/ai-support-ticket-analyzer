# Backend — AI Support Ticket Analyzer

Spring Boot 3.4.3 + Java 21 + Spring Security (HTTP Basic) + Spring Data JPA + H2 + configurable LLM integration.

## Run Locally

```bash
mvn spring-boot:run
```

By default, `LLM_PROVIDER=mock` is enabled so no API key is required.

## Run Tests

```bash
mvn test
```

## Optional Live LLM Configuration

```bash
export LLM_PROVIDER=openai
export LLM_API_URL=https://api.openai.com/v1/chat/completions
export LLM_MODEL=gpt-4o-mini
export LLM_API_KEY="sk-..."
mvn spring-boot:run
```

## H2 Console
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:ticketanalyzerdb`
- Username: `sa`
- Password: *(empty)*
