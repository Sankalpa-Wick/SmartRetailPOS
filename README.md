# SmartRetailPOS
NetBeans-compatible Maven Java 17/Swing/JDBC/MySQL retail application.

## Features
Secure BCrypt login, role-aware UI, dashboard, products/categories/suppliers/customers, barcode POS, cart, stock checks, discounts, cash/card/QR, atomic checkout and purchase service, sales history, low-stock metrics, schema/indexes, and tests.

## Setup
1. Install JDK 17, MySQL 8, Maven, and NetBeans.
2. Run `database/schema.sql` in MySQL Workbench.
3. Edit `src/main/resources/db.properties`.
4. Open this folder in NetBeans (Maven project).
5. Run `mvn clean test`, then `mvn exec:java`.

Demo usernames: `admin`, `manager`, `cashier`; password: `password`. Change these immediately.
