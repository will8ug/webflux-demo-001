# AGENTS.md

This file contains guidelines and commands for agentic coding agents working in this Spring WebFlux project.

## Project Overview

This is a Spring Boot WebFlux demonstration project (Java 25, Spring Boot 3.5.7) showcasing reactive programming patterns with Project Reactor. The project contains controllers demonstrating various reactive operators and integration tests.

## Build, Test, and Development Commands

### Maven Commands
```bash
# Build the project
./mvnw clean compile

# Run all tests
./mvnw test

# Run a specific test class
./mvnw test -Dtest=HelloControllerIntegrationTest

# Run a specific test method
./mvnw test -Dtest=HelloControllerIntegrationTest#givenValidRequest_whenCallHello_thenReturnHelloMessage

# Run tests with coverage
./mvnw clean verify

# Package the application
./mvnw clean package

# Run the application locally
./mvnw spring-boot:run

# Run with specific profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### IDE Integration
- VS Code: Java extension pack configured with null analysis disabled
- IntelliJ IDEA: Standard Spring Boot configuration
- Build configuration updates automatically when pom.xml changes

## Code Style Guidelines

### Package Structure
- Base package: `io.will.webfluxdemo`
- Controllers: `io.will.webfluxdemo.controller`
- Context/Utilities: `io.will.webfluxdemo.context`
- Tests: Mirror source structure under `src/test/java`

### Import Organization
1. Java standard library imports (`java.*`)
2. Third-party library imports (org.springframework, reactor, etc.)
3. Project imports (`io.will.webfluxdemo.*`)
4. Static imports (placed after regular imports)

Use fully qualified imports, avoid wildcard imports except for static imports.

### Class and Method Naming
- **Classes**: PascalCase (e.g., `HelloController`, `FlatMapDemoController`)
- **Methods**: camelCase with descriptive names (e.g., `givenValidRequest_whenCallHello_thenReturnHelloMessage`)
- **Variables**: camelCase, meaningful names
- **Constants**: UPPER_SNAKE_CASE

### Reactive Programming Patterns
- Return `Mono<T>` for single-value operations
- Return `Flux<T>` for multi-value operations
- Use proper reactive operators (flatMap, map, filter, etc.)
- Include detailed JavaDoc for complex reactive operations explaining input/output transformations
- Use `delayElement()`/`delayElements()` to simulate async operations in demos

### Controller Guidelines
- Use `@RestController` annotation
- Apply `@RequestMapping` at class level for base path
- Specify media types with `produces` attribute for endpoints returning streams
- Use `@GetMapping`, `@PostMapping`, etc. for HTTP methods
- Support `@RequestParam` with sensible defaults for configurable behavior

### Error Handling
- Use reactive operators for error handling (onErrorReturn, onErrorResume, etc.)
- Include proper error messages and logging
- Use `@Nullable` annotation for methods that may return null

### Testing Guidelines
- Use `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)` for integration tests
- Inject `WebTestClient` for HTTP testing
- Follow BDD-style test method naming: `givenCondition_whenAction_thenExpectedResult`
- Use descriptive test names that explain the scenario
- Assert both status and response body
- Use `expectBodyList()` for collection responses
- Use `consumeWith()` for complex response validation

### Documentation Standards
- Include comprehensive JavaDoc for public classes and methods
- Document reactive transformations with input/output examples
- Use block comments for complex logic sections
- Include inline comments for non-obvious reactive operations

### Record and DTO Usage
- Use Java records for immutable data transfer objects (e.g., `CustomResponse`)
- Place records in the same class as inner records when only used locally
- Use proper constructor parameters and accessor methods

### Configuration
- Use YAML configuration files (application.yaml)
- Keep configuration minimal and environment-specific
- Use Spring Boot's default configuration where possible

### Dependencies and Libraries
- Spring Boot WebFlux starter for reactive web programming
- Reactor Test for testing reactive streams
- JUnit 5 for testing framework
- No additional dependencies beyond Spring Boot starters

## Development Workflow

1. **Before making changes**: Run existing tests to ensure baseline functionality
2. **During development**: Use `./mvnw compile` frequently to catch compilation issues
3. **After changes**: Run relevant tests and full test suite before committing
4. **Code review**: Ensure adherence to reactive programming patterns and Spring Boot conventions

## Common Patterns

### Async Operation Simulation
```java
private Mono<String> simulateAsyncOperation(String input) {
    return Mono.just(input)
        .delayElement(Duration.ofMillis(100));
}
```

### Controller Endpoint Structure
```java
@GetMapping(value = "/endpoint", produces = MediaType.APPLICATION_NDJSON_VALUE)
public Flux<ResponseType> endpointMethod(@RequestParam(defaultValue = "defaultValue") Type param) {
    return reactiveOperation(param)
        .doOnNext(item -> logProcessing(item));
}
```

### Integration Test Structure
```java
@Test
void givenCondition_whenAction_thenExpectedResult() {
    webTestClient.get()
        .uri("/endpoint")
        .exchange()
        .expectStatus().isOk()
        .expectBody(ResponseType.class)
        .isEqualTo(expectedResponse);
}
```

## Notes for Agents

- This project demonstrates reactive programming concepts - prioritize clarity and educational value
- Use proper reactive operators and avoid blocking operations
- Include comprehensive documentation for complex reactive transformations
- Maintain consistency with existing code patterns and naming conventions
- Always test reactive endpoints with appropriate media type expectations