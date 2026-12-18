# Person 3 implementation and integration notes

## Included in this branch/archive
- Notifications persistence, API, SMS/Email/Push mock gateways, message templates and bounded three-attempt delivery.
- RabbitMQ listener for `PAYMENT_COMPLETED` and `PAYMENT_FAILED` events.
- Reconciliation CSV ingestion, comparison against supplied PayLink payment snapshots, persisted difference report, and support-review classification.
- Unit tests for provider outage/retry and settlement mismatches.
- RabbitMQ in Docker Compose, CI verification/image build, deployment comparison and ADR drafts.

## Contracts to confirm with teammates
1. Payment owner: confirm the `PaymentEvent` JSON schema, queue/exchange/routing key, recipient source, event idempotency and payment status vocabulary.
2. Payment/data owner: provide a read-only payment lookup interface for reconciliation and confirm settlement CSV columns. Current accepted CSV columns are `payment_id,status,amount`.
3. Team: confirm whether email/push should be sent for all payment events and the approved contact/preferences source.

## Important limitations before production/demo sign-off
- Mock gateways log messages; they do not contact real SMS/email/push providers.
- The listener currently sends SMS only, as a safe initial default; channel preferences and verified contacts need the Accounts contract.
- Reconciliation currently receives payment snapshots in the multipart request because no Payment module exists in the supplied Phase 1 source tree. It does not mutate payment states.
- Add event de-duplication, retry/backoff and a dead-letter queue before claiming production-grade broker resilience.
- The local deploy job requires a configured self-hosted GitHub runner with Docker. GitHub-hosted runners cannot deploy to a team laptop automatically.
