# Deployment comparison (Phase 2)

| Criterion | Local Docker Compose | Cloud VM (self-managed) | Managed container service |
|---|---|---|---|
| Cost | Lowest incremental cost when using an existing team laptop; hardware and availability are the team's responsibility. | VM, disk, network traffic and backups are billed; predictable baseline cost. | Usually higher platform cost; pay for allocated CPU/memory and supporting managed services. |
| Scaling | Manual; limited by the host machine. | Vertical scaling is straightforward; horizontal scaling requires load balancing and operations work. | Easier horizontal scaling and rolling deployment; capacity may scale with demand depending on provider. |
| Risk | Host shutdown, local network, and single-machine failure. | OS patching, firewall, backups, monitoring and deployment security are team responsibilities. | Provider lock-in, configuration complexity and service limits; less host maintenance. |
| Operational effort | Low for demos and development. | Medium/high: team maintains the OS and runtime. | Medium: provider manages orchestration but the team owns app configuration, secrets and observability. |
| Suitable use | Development, automated local deployment and demonstration. | Small production footprint when the team needs OS-level control. | Production workloads needing managed orchestration and easier scaling. |

**Assumptions:** This is a qualitative comparison, not a price quote. Actual cloud cost depends on region, instance size, uptime, storage, egress, managed database and message-broker choices. No cloud deployment is claimed by this report.
