# Spring Panic Sheet (1 page)

> Insurance if the interviewer surprises you with Spring. Buzzword-level defenses that sound competent for 30 seconds.
> v3 doc does NOT list Spring as expected topic. Odds low; still be ready.

---

## Elevator pitch (10 sec)

*"Spring is a Java framework built around Inversion of Control and Dependency Injection. Spring Boot layers on auto-configuration, embedded server, and starter dependencies to eliminate boilerplate."*

---

## Core annotations (30 sec)

| Annotation | Purpose |
|------------|---------|
| `@Component` | Generic Spring-managed bean |
| `@Service` | Business logic layer bean |
| `@Repository` | Data access bean; exceptions translated |
| `@Controller` | Web controller (returns view name) |
| `@RestController` | REST controller (returns JSON body) |
| `@Configuration` | Class contains `@Bean` factory methods |
| `@Bean` | Method produces a Spring-managed bean |
| `@Autowired` | Inject dependency (constructor preferred) |
| `@Qualifier("name")` | Disambiguate multiple candidates |
| `@Value("${prop}")` | Inject property |
| `@Profile("dev")` | Only active in profile |

---

## Injection styles

**Constructor (preferred).** Immutable, testable, no field reflection.
```java
@Service
class TradeService {
    private final PricingClient pricing;
    TradeService(PricingClient pricing) { this.pricing = pricing; }
}
```

**Field.** Discouraged. Hides dependencies, hard to test without reflection.

**Setter.** For optional dependencies.

---

## REST layer

```java
@RestController
@RequestMapping("/api/v1/trades")
class TradeController {
    private final TradeService service;
    TradeController(TradeService s) { this.service = s; }

    @GetMapping("/{id}")
    Trade get(@PathVariable String id) { return service.getById(id); }

    @PostMapping
    ResponseEntity<Trade> create(@Valid @RequestBody TradeDto dto) {
        Trade t = service.create(dto);
        return ResponseEntity.created(URI.create("/api/v1/trades/" + t.getId())).body(t);
    }

    @GetMapping
    List<Trade> search(@RequestParam String symbol,
                       @RequestParam(defaultValue = "10") int limit) {
        return service.search(symbol, limit);
    }
}
```

**Common status codes.** 200 OK (GET), 201 Created (POST), 204 No Content (DELETE OK), 400 Bad Request, 401 Unauthorized, 403 Forbidden, 404 Not Found, 409 Conflict, 422 Unprocessable, 500 Internal.

---

## Exception handling

```java
@ControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<ErrorResponse> handleNotFound(NotFoundException e) {
        return ResponseEntity.status(404).body(new ErrorResponse(e.getMessage()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> handleValidation(...) { ... }
}
```

---

## Bean lifecycle (30 sec)

```
Instantiate → populate properties → BeanNameAware → BeanFactoryAware → ApplicationContextAware
→ pre-init (BeanPostProcessor before) → @PostConstruct → InitializingBean.afterPropertiesSet → custom init
→ post-init (BeanPostProcessor after)
→ (bean is in use)
→ @PreDestroy → DisposableBean.destroy → custom destroy
```

Key annotations: `@PostConstruct`, `@PreDestroy`.

---

## Bean scopes

- **singleton** (default) — one per Spring container.
- **prototype** — new instance per request/lookup.
- **request** / **session** — web-scoped.
- **application** — one per `ServletContext`.

---

## `@Transactional`

```java
@Service
class TransferService {
    @Transactional
    public void transfer(String from, String to, BigDecimal amount) {
        accounts.debit(from, amount);
        accounts.credit(to, amount);
    }
}
```

- **Propagation:** `REQUIRED` (default), `REQUIRES_NEW`, `NESTED`, `SUPPORTS`, `NEVER`.
- **Isolation:** `READ_UNCOMMITTED`, `READ_COMMITTED` (default in most DBs), `REPEATABLE_READ`, `SERIALIZABLE`.
- **Trap:** self-invocation doesn't trigger the AOP proxy. Call must come from another bean.
- **Rollback:** by default rolls back on runtime exceptions only, not checked. Override: `@Transactional(rollbackFor = Exception.class)`.

---

## Spring Boot key concepts

- **Auto-configuration** — Spring Boot inspects classpath and auto-wires beans.
- **Starter dependencies** — `spring-boot-starter-web`, `-data-jpa`, `-security`, etc. Pull in dependency sets.
- **`@SpringBootApplication`** = `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan`.
- **Actuator** — health checks, metrics, info endpoints (`/actuator/health`).
- **`application.properties` / `application.yml`** — externalized config.
- **Profiles** — `--spring.profiles.active=prod`.

---

## When asked "how does DI work?"

*"Container reads bean definitions (from `@Component` scanning or `@Configuration`), instantiates them, resolves dependencies by type (or name with `@Qualifier`), injects via constructor (preferred) or setter. Singletons are cached; prototypes are re-created."*

---

## What to say if you don't know

*"I've used Spring at a level where I write controllers, services, and repositories, wire dependencies via constructor injection, and use `@Transactional` for atomicity. If you're asking about specific internals like the BeanFactory hierarchy, I'd want to check the docs, but at the application level I can walk you through how I'd structure it."*

Honest signal, not bluff.

---

[← Strategy](../00_STRATEGY.md) · [Kafka panic sheet →](./kafka_panic.md)
