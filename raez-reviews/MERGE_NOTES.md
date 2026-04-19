## Reviews Module Merge Notes

This reviews module is prepared for the shared team database.

### What changed

- Shared authentication now uses `users`, `roles`, and `user_roles`.
- Shared customer and purchase checks now use `customers`, `orders`, and `order_items`.
- Reviews module data now uses:
  - `reviews_reviews`
  - `reviews_votes`
  - `reviews_moderation`
  - `reviews_settings`
- JavaFX resources are prefixed to avoid name collisions:
  - `reviews-login-view.fxml`
  - `reviews-customer-dashboard.fxml`
  - `reviews-admin-dashboard.fxml`
  - `reviews-review-form.fxml`
  - `reviews-app.css`

### SQL bootstrap

The project bundles the shared SQL files here:

- `src/main/resources/sql/reviews-unified-schema.sql`
- `src/main/resources/sql/reviews-unified-seed.sql`

On first launch, the app creates and seeds `data/raez_master.db` if the shared tables are missing.

### Shared accounts used in this module

- Reviews admin: `reviews_admin_user` / `reviews123`
- Super admin: `superadmin` / `admin123`
- Customer: `alice@raez.com` / `alice123`

### Build note

Use `JDK 25` for Eclipse and Maven.
If Maven picks up Java 8 from the machine environment, update `JAVA_HOME` before building.

### Verification

Verified with:

- `mvn clean test`
- Result: `23 tests, 0 failures, 0 errors`
