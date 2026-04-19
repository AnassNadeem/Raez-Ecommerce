# RAEZ Reviews & Ratings

Assessment B implementation for the `Reviews & Ratings` module using `JavaFX`, `FXML`, `SQLite`, and `Maven`.

This version is now prepared for the shared team database merge:

- the app bootstraps the unified master schema from bundled SQL resources
- authentication uses shared `users`, `roles`, and `user_roles`
- reviews data uses the prefixed module tables `reviews_reviews`, `reviews_votes`, `reviews_moderation`, and `reviews_settings`
- the FXML and CSS resource files are prefixed with `reviews-` to avoid collisions during integration

## Open In Eclipse

1. Open `Eclipse`.
2. Choose `File -> Import -> Existing Maven Projects`.
3. Select `2452215_NC1605_Implementation_Code`.
4. Let Eclipse resolve dependencies with its embedded Maven runtime.
5. Set the project JRE to `JDK 25`.
6. Run `com.raez.reviews.app.ReviewsApplication` as a `Java Application`.

If Eclipse or Maven is still pointing to Java 8, update `JAVA_HOME` or the Eclipse installed JRE before building. This project targets `JDK 25`.

## Verify The Build

- Run the Maven test suite with `JDK 25`.
- In this workspace, Maven worked when `JAVA_HOME` was set to `C:\Program Files\Java\jdk-25`.
- Eclipse can also run the tests through its embedded Maven support if `mvn` is not on PATH.

## Shared Accounts For Testing

- Reviews admin: `reviews_admin_user` / `reviews123`
- Super admin: `superadmin` / `admin123`
- Customer: `alice@raez.com` / `alice123`
- Customer: `omar@raez.com` / `omar123`
- Customer: `sara@raez.com` / `sara123`
- Customer: `maya@raez.com` / `maya123`
- Customer: `zaid@raez.com` / `zaid123`

The login screen includes quick-fill buttons and a shared-accounts popup for local testing.

## Main Features

- Customer and admin login flows through the shared `users` table
- Verified-purchase review submission through shared `orders` and `order_items`
- One review per customer per product
- Review edit and delete within a configurable time window
- Dynamic average rating and review count calculation from `reviews_reviews`
- Helpful and unhelpful voting
- Admin moderation, status changes, and audit log

## Project Notes

- Runtime database file: `data/raez_master.db`
- SQL bootstrap files: `src/main/resources/sql/reviews-unified-schema.sql` and `src/main/resources/sql/reviews-unified-seed.sql`
- Prefixed UI resources live under `src/main/resources/fxml` and `src/main/resources/css`
- Automated tests live under `src/test/java`
