# Bazaar Hijau Backend - Phase 1/2 Changes

Implemented:

- Added authenticated image upload endpoint: `POST /api/uploads`.
- Added public serving of uploaded files under `/uploads/**`.
- Added image validation: image MIME type only, 5MB max.
- Added seller-owned product endpoints:
  - `GET /api/products/mine`
  - `GET /api/products/mine/{id}`
- Product create/update now requires product image and enforces ownership.
- Added seller bank QR field to seller shop settings and public seller profile.
- Added payment method, payment proof, and payment status fields to orders.
- Bank transfer checkout requires payment proof.
- Changed JPA ddl mode from `create` to `update` to avoid wiping data each run.

Note: Maven is not installed in this environment, so backend packaging could not be executed here.
