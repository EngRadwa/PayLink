# ADR-002: RabbitMQ for asynchronous payment notifications

- **Status:** Proposed; event contract requires agreement with Payment Processing owner.
- **Context:** Notifications must react to successful and failed payments without coupling the payment flow to external messaging providers.
- **Decision:** Payment Processing publishes a `PaymentEvent` to durable queue `paylink.payment.events`; Notifications listens asynchronously. The current consumer accepts `eventId`, `eventType`, `paymentId`, `customerId`, `recipient`, `amount`, `currency` and `occurredAt`.
- **Alternatives:** Synchronous REST call (tight runtime coupling); in-process Spring events (not broker-backed); Kafka (more operational overhead for this project).
- **Trade-offs / integration work:** Agree the event schema and exchange/routing convention with Person 2. Add event-id deduplication and dead-letter/replay policy before production use. A missing recipient is currently ignored; production contract should source a verified contact from Accounts.
