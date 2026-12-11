# Changelog

All notable changes to the JavaScript Basket Validation SDK are documented
here. The package follows Semantic Versioning.

## 1.0.0 - 2026-12-08

- Initial versioned JavaScript SDK release.
- Supports scanned GS1 resolution, local and TCB-backed basket validation,
  final redemption, rollback, token retrieval, and Master Offer File sync.
- Includes retry handling, redemption idempotency, authentication error
  normalization, and multi-batch processing.
- Normalizes a missing MOF sync status to `success` and omits null or empty
  purchase-requirement fields from mapped MOF records.
