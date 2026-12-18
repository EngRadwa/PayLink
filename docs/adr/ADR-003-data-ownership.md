# ADR-003: Module data ownership

- **Status:** Proposed for team agreement.
- **Decision:** Notifications owns `notifications`; Reconciliation owns `reconciliation_runs` and `reconciliation_differences`. Payment Processing remains the source of truth for payment state. Reconciliation compares an imported PayLink payment snapshot with the biller's settlement file and never changes a payment state automatically.
- **Alternatives:** Shared mutable payment tables (simple initially but creates coupling); a separate reconciliation database (stronger isolation but unnecessary infrastructure for the current modular monolith).
- **Trade-offs:** The current reconciliation endpoint accepts payment snapshots as request input because the Payment module is not yet present in the supplied Phase 1 archive. Replace this adapter with a read-only Payment query/interface once the team agrees the contract; do not duplicate or own payment records here.
