# Adapter Hot-Swap with Spring Cloud Bus

> **Runtime adapter switching across microservices using Ports & Adapters.**  
> When one service detects a failure, it broadcasts to all others, so they switch before encountering the problem.

## The Pattern Alistair Cockburn Didn't Document

In his original [Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/) paper, Cockburn describes adapters as interchangeable components. In Chapter 5, he states:

> *"For each port, there may be multiple adapters, for various technologies that may plug into that port."*

What the original pattern doesn't address: **what happens when you need to switch adapters at runtime, across a distributed system, in response to a failure?**

This project demonstrates **emergency hot-swapping** of adapters at runtime, propagated across all service instances via Spring Cloud Bus.

### Cockburn's Reaction

> *"Fabulous! I got around to documenting live swaps for long-running systems, but didn't dare think about emergency hot-swapping — thank you!"*
>
> — Alistair Cockburn, co-author of the Agile Manifesto, creator of Hexagonal Architecture

## How It Works

```
┌───────────────────────────────────────────────────────┐
│  hotswap-demo (instance 1)                            │
│                                                       │
│  AnimalService ──► AdapterConfig ──► [active adapter] │
│       │                  ▲                            │
│       │ timeout?         │ switch!                    │
│       ▼                  │                            │
│  AdapterSwitchEvent ─────┘                            │
│       │                                               │
└───────┼───────────────────────────────────────────────┘
        │  Spring Cloud Bus (RabbitMQ)
        ▼
┌───────────────────────────────────────────────────────┐
│  hotswap-demo (instance 2)                            │
│                                                       │
│  AdapterSwitchListener ──► AdapterConfig.switchTo()   │
│  Switches BEFORE encountering the timeout itself      │
└───────────────────────────────────────────────────────┘
```

### Sequence

1. **Instance 1** calls the primary adapter → timeout detected (Resilience4j TimeLimiter)
2. **Instance 1** publishes `AdapterSwitchEvent` via Spring Cloud Bus
3. **RabbitMQ** broadcasts the event to all instances
4. **All instances** (including instance 1) switch from `primary` → `fallback`
5. **Health checker** periodically pings the primary service
6. When primary recovers → broadcasts switch back to `primary`

This is **eventual consistency applied to infrastructure**.

## Tech Stack

| Component | Version |
|-----------|---------|
| Java | 25 |
| Spring Boot | 4.0.2 |
| Spring Cloud | 2025.1.0 |
| Spring Cloud Bus | via BOM |
| Resilience4j | 2.3.0 (core modules) |
| RabbitMQ | 4.x |

## Quick Start

```bash
docker-compose up --build
```

Then watch the logs. You'll see:

```
Response: Chien        ← primary adapter
Response: Chien
EVENT: Primary adapter timeout — broadcasting switch to fallback
EVENT: Switching adapter from 'primary' to 'fallback'
(instance 2) EVENT RECEIVED: Switch to 'fallback'
Response: Chat          ← fallback adapter
Response: Chat
HEALTHCHECK: Primary adapter responding again
EVENT: Switching adapter from 'fallback' to 'primary'
Response: Chien        ← back to primary
```

## Architecture

```
adapter-hotswap-spring/
├── docker-compose.yml
├── hotswap-demo/                           (main module)
│   └── be.charleshornick.hotswap/
│       ├── adapter/
│       │   ├── AnimalPort.java             ← Port (interface)
│       │   ├── PrimaryAnimalAdapter.java   ← Calls primary-service
│       │   └── FallbackAnimalAdapter.java  ← Calls fallback-service
│       ├── config/
│       │   └── AdapterConfig.java          ← Active adapter registry (AtomicReference)
│       ├── event/
│       │   ├── AdapterSwitchEvent.java     ← Spring Cloud Bus event
│       │   ├── AdapterSwitchListener.java  ← Receives bus events
│       │   └── BusConfig.java              ← Event scan config
│       ├── health/
│       │   └── PrimaryHealthChecker.java   ← Recovery detection
│       └── service/
│           └── AnimalService.java          ← Timeout detection + bus broadcast
├── primary-service/                        (returns "Chien", cyclic timeouts)
└── fallback-service/                       (returns "Chat", always up)
```

## Key Design Decisions

1. **AtomicReference for thread-safe swap** — Multiple threads can read the active adapter while a bus event triggers a swap on another thread.

2. **Resilience4j core, not Spring Boot starter** — The `resilience4j-spring-boot3` starter has [known compatibility issues](https://github.com/resilience4j/resilience4j/issues/2351) with Spring Boot 4. We use `resilience4j-circuitbreaker` and `resilience4j-timelimiter` directly.

3. **`"**"` destination** — The bus event targets all services, not a specific instance. This is the "broadcast" behavior.

4. **Virtual threads** — `Executors.newVirtualThreadPerTaskExecutor()` for the timeout wrapper, leveraging Java 25's virtual threads.

5. **Health checker only runs on fallback** — No unnecessary pings when the primary is active.

## API

| Endpoint | Description |
|----------|-------------|
| `GET /animal` | Returns the animal from the active adapter |
| `GET /status` | Returns the name of the currently active adapter |

## Blog Posts

- 🇬🇧 [dev.to article](https://dev.to/charleshornick) — *Runtime Adapter Switching with Ports & Adapters — The Pattern Alistair Cockburn Didn't Document*
- 🇫🇷 [charles-hornick.be](https://charles-hornick.be/blog) — Version française

## License

MIT

## Author

**Charles Hornick** — [charles-hornick.be](https://charles-hornick.be) | [LinkedIn](https://www.linkedin.com/in/charles-hornick/)  
Java consultant specializing in smart refactoring and legacy application rescue.
