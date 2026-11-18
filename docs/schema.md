# Database Schema Design (`subtracker_db`)

## Entity Relationships

- **`users` (1) -> (N) `categories`**: Each user defines custom spending categories (with optional monthly budget caps). Deleting a user cascades to their categories.
- **`users` (1) -> (N) `subscriptions`**: Each subscription belongs to one user. Deleting a user cascades to their subscriptions.
- **`categories` (1) -> (N) `subscriptions`**: Optional category link (`ON DELETE SET NULL` so deleting a category does not delete active subscriptions).
- **`users` (1) -> (N) `transactions`**: Every billed charge or one-off expense belongs to a user.
- **`subscriptions` (1) -> (N) `transactions`**: Optional link (`subscription_id` is nullable so manual one-off expenses can also be recorded).

---

## 1. `users`

| Column | Type | Constraints | Purpose |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | `PRIMARY KEY DEFAULT gen_random_uuid()` | Prevents sequential ID enumeration in REST URLs |
| `email` | `VARCHAR(255)` | `UNIQUE NOT NULL` | User login identifier |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` | BCrypt/Argon2 password hash |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT NOW()` | Account creation timestamp in UTC |

---

## 2. `categories`

| Column | Type | Constraints | Purpose |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | `PRIMARY KEY DEFAULT gen_random_uuid()` | Unique category identifier |
| `user_id` | `UUID` | `NOT NULL REFERENCES users(id) ON DELETE CASCADE` | Owner of the category |
| `name` | `VARCHAR(100)` | `NOT NULL` (`UNIQUE (user_id, name)`) | Category label (e.g., Streaming, Utilities) |
| `monthly_budget_limit` | `NUMERIC(12, 2)` | `NULL` (`CHECK (monthly_budget_limit >= 0)`) | Optional monthly spending limit |

---

## 3. `subscriptions`

| Column | Type | Constraints | Purpose |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | `PRIMARY KEY DEFAULT gen_random_uuid()` | Unique subscription identifier |
| `user_id` | `UUID` | `NOT NULL REFERENCES users(id) ON DELETE CASCADE` | Owner of the subscription |
| `category_id` | `UUID` | `NULL REFERENCES categories(id) ON DELETE SET NULL` | Optional spending category |
| `name` | `VARCHAR(150)` | `NOT NULL` | Service name (e.g., Netflix, Spotify) |
| `amount` | `NUMERIC(12, 2)` | `NOT NULL CHECK (amount >= 0)` | Exact recurring charge amount |
| `billing_cycle` | `VARCHAR(20)` | `NOT NULL CHECK (billing_cycle IN ('MONTHLY', 'YEARLY'))` | Billing frequency |
| `next_billing_date` | `DATE` | `NOT NULL` | Next scheduled renewal date |
| `status` | `VARCHAR(20)` | `NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'PAUSED', 'CANCELLED'))` | Current subscription state |

---

## 4. `transactions`

| Column | Type | Constraints | Purpose |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | `PRIMARY KEY DEFAULT gen_random_uuid()` | Unique transaction identifier |
| `user_id` | `UUID` | `NOT NULL REFERENCES users(id) ON DELETE CASCADE` | User who incurred the charge |
| `subscription_id` | `UUID` | `NULL REFERENCES subscriptions(id) ON DELETE SET NULL` | Linked subscription (null for one-off expenses) |
| `category_id` | `UUID` | `NULL REFERENCES categories(id) ON DELETE SET NULL` | Category at time of charge |
| `amount` | `NUMERIC(12, 2)` | `NOT NULL CHECK (amount >= 0)` | Exact billed amount |
| `billed_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT NOW()` | Exact UTC timestamp when billed |