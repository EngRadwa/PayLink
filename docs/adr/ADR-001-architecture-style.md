# ADR-001: Modular monolith with event-driven extensions

- **Status:** Proposed for Phase 2 integration
- **Context:** Phase 1 is a Spring Boot modular-monolith bootstrap. Phase 2 requires Notifications and Reconciliation to evolve through a broker/event bus or equivalent service split.
- **Decision:** Keep the core PayLink application as a modular monolith and introduce RabbitMQ for asynchronous payment events. Notifications consumes payment outcome events. Reconciliation remains an isolated module with an API for settlement ingestion; it can publish reconciliation outcomes when payment-event contracts are agreed.
- **Alternatives:** (1) Split every module into microservices: stronger isolation but higher deployment/operational cost. (2) In-process events only: simpler but does not demonstrate broker-based evolution. RabbitMQ-backed module boundaries provide a practical middle ground.
- **Trade-offs:** Broker availability becomes a runtime dependency; messages need stable schemas, idempotency and dead-letter handling before production. Modular monolith retains simpler local development.
