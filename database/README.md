# Database — BBSR-explore

This directory contains **MySQL schema definitions, seed scripts, and verification queries** for **BBSR-explore**.

> **Status:** Initial 11-table MySQL schema (`schema.sql`), role seed (`seed.sql`), and verification queries (`test_queries.sql`) are in place. Versioned migrations (Flyway/Liquibase) and full Bhubaneswar venue seed data are planned under Issues #7 and #8.

---

## Documentation

- [Entity-Relationship Diagram](../docs/er-diagram.md)
- [Database Schema Specification](../docs/schema-specification.md)

---

## Files

| File | Purpose |
|---|---|
| `schema.sql` | Creates the `bbsr_explore` database, all 11 core tables, constraints, and indexes |
| `seed.sql` | Seeds default `ADMIN` and `USER` roles (venue/category seed data pending Issue #8) |
| `test_queries.sql` | Verification queries for table structures, joins, and budget filtering |

---

## Prerequisites

- **MySQL Server** — A locally running instance.
- **A MySQL client** — MySQL Workbench, DBeaver, or the `mysql` CLI.
- Local database credentials configured via gitignored environment/properties files (`backend/.env.example`).
