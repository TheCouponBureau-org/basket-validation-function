# Changelog

All notable changes to the Java Basket Validation SDK are documented here.
The project follows Semantic Versioning.

## 1.0.0 - 2026-12-08

- Initial versioned Java SDK release.
- Supports scanned GS1 resolution, local and TCB-backed basket validation,
  final redemption, rollback, token retrieval, and Master Offer File sync.
- Includes retry handling, redemption idempotency, authentication error
  normalization, and multi-batch response aggregation.
- Returns rollback results as JSON strings, including request-level
  `MISSING_COUPON` errors and GS1-keyed per-coupon responses.
- Normalizes a missing MOF sync status to `success` and omits null or empty
  purchase-requirement fields from serialized MOF records.
