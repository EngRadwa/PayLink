# Person 3 completion checklist

- [x] Notifications module skeleton and persistence entity
- [x] SMS, email and push gateway abstractions with mock implementations
- [x] Payment completed/failed message templates
- [x] Bounded three-attempt delivery and undelivered status
- [x] Notification API and query by payment
- [x] RabbitMQ payment-event listener and compose service
- [x] Reconciliation CSV parser and persisted difference report
- [x] Missing payment classified for support review; no automatic payment mutation
- [x] Unit tests authored for delivery retry and settlement mismatch cases
- [x] ADR drafts and deployment comparison
- [x] CI coverage report and Docker image build steps
- [ ] Run `./mvnw clean verify` on a machine with Maven wrapper download/cache available
- [ ] Confirm PaymentEvent schema and routing with Payment Processing owner
- [ ] Replace reconciliation snapshot request with Payment module read-only interface
- [ ] Exercise full stack with `docker compose up --build` and verify `/actuator/health`
- [ ] Confirm self-hosted runner before enabling main-branch local deployment
- [ ] Capture actual coverage percentage and ensure domain logic exceeds 70%
