# ADR-0001 — Payment reference uniqueness

**Proposed · 2026-12-27 · Governance test only**

This AI-drafted proposal exercises strict review on the test branch only.
No decision maker, authority evidence, accepted risks or delivery approval is recorded.

## Proposed decision

Require the datastore to enforce unique payment references across all payments,
independently of idempotency keys. Retain the existing UNIQUE constraint in
`src/main/resources/schema.sql`. This would constrain future datastore choices.

Application-only checks could avoid a unique index but concurrent inserts
could assign one reference to two payments. Retaining the constraint adds
index write cost. Verify that concurrent inserts with distinct keys and
the same reference allow only one payment. Revisit if storage or reference
generation changes.

## Pending review

An authorised human reviewer must explicitly approve the exact revision
and test scope, stating conditions or none. Link the original authenticated
review and verify identity, authority, date and current applicability before
acceptance. This exercise grants no implementation authority.
