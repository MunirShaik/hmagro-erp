# HM Agro Plough Manufacturing – Hybrid Manufacturing Edition

Spring Boot 3.5.7 · Java 21 · Maven · PostgreSQL · Thymeleaf · Apache POI

This project continues the latest HM Agro inventory-import application. It retains Parts Master, Raw Materials, Component Inventory, Excel stock import, finished-product BOMs, production orders, material planning, component reservation/issue, quality and finishing screens.

## Download / local URLs

After starting the application locally:
- Dashboard: http://localhost:8080/
- Parts Master: http://localhost:8080/parts
- Raw Materials: http://localhost:8080/materials
- Component Inventory: http://localhost:8080/inventory
- Material Planning: http://localhost:8080/material-planning
- Procurement overview: http://localhost:8080/procurement
- Component Manufacturing BOMs: http://localhost:8080/manufacturing-bom
- Manufacturing Orders / workshop job cards: http://localhost:8080/manufacturing-orders
- Finished-product BOM: http://localhost:8080/bom
- Production Orders: http://localhost:8080/production
- Quality Inspection: http://localhost:8080/quality
- Painting & Tagging: http://localhost:8080/finishing

## Requirements

- JDK 21
- Maven 3.9+
- PostgreSQL 14+
- STS / Eclipse or IntelliJ IDEA

## Database setup

Create a database named `hmagro_plough` in PostgreSQL:

```sql
CREATE DATABASE hmagro_plough;
```

Default local connection:
- JDBC URL: `jdbc:postgresql://localhost:5432/hmagro_plough`
- Username: `postgres`
- Password: `postgres`

Change these in `src/main/resources/application.properties` or set environment variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`. The app listens on port 8080 by default; `PORT` can override it.

## Upgrade an existing HM Agro database

1. Back up your existing database first.
2. Open pgAdmin → `hmagro_plough` → Query Tool.
3. Run `database/multi-level-manufacturing-upgrade.sql`. This makes the existing manufacturing recipe lines compatible with raw-material or child-component inputs.
4. Start the updated app. Hibernate creates the new `manufacturing_orders` and `manufacturing_job_steps` tables.
5. Do not run the optional demo SQL against live stock unless you deliberately want sample records.

For a brand-new database, create it and start the app; Hibernate creates the tables. The migration SQL is only needed when upgrading the existing v1.1 database because its `material_id` column was originally NOT NULL.

## Run in STS

1. Extract the ZIP.
2. In STS choose File → Import → Maven → Existing Maven Projects.
3. Select the extracted project folder containing `pom.xml`.
4. Right-click the project → Maven → Update Project.
5. Configure PostgreSQL credentials in `application.properties`.
6. Run `HmAgroApplication.java` as Spring Boot App.
7. Open http://localhost:8080.

You can also run `run-local.bat` on Windows after installing Maven and PostgreSQL, or execute `mvn spring-boot:run` in the project directory.

## Item classification and inventory design

- **Parts Master**: the catalogue/identity of components used in products. It is not a stock balance.
- **Raw Materials**: purchased input materials such as MS plate, flat, angle, channel and round bar, tracked in their appropriate units.
- **Component Inventory**: physical stock of ready purchased or manufactured parts/sub-assemblies.
- Part Component Type: `UNCLASSIFIED`, `PURCHASED`, `MANUFACTURED`, `SUB_ASSEMBLY`.
- Existing parts are intentionally left `UNCLASSIFIED`; review each item and classify it based on your real sourcing/workshop process.
- A part such as Boot Bottom Assembly belongs in Parts Master as a `SUB_ASSEMBLY` or `MANUFACTURED` part. Its recipe can contain raw-material lines and/or child-component lines.
- Finished-product BOM remains separate and lists the parts/sub-assemblies required per complete plough.

## Seasonal and order-based manufacturing

Open **Manufacturing Orders** and create an order for a `MANUFACTURED` or `SUB_ASSEMBLY` part:
- `STOCK_BUILD`: manufacture ahead of the season and post accepted components into Component Inventory for later use.
- `ORDER_SHORTAGE`: manufacture a required quantity against an off-season customer / production requirement. The optional linked production-order ID is a reference.

When a manufacturing order is created, its job card is populated from the operation sequence configured in that component's manufacturing BOM. The operator can update each step to Pending, In Progress, Completed or Blocked, and record worker and remarks.

When posting accepted output, the application:
1. Requires all generated job-card steps to be completed (if operations are configured).
2. Checks the raw-material and child-component input balances and unit matches for the accepted quantity.
3. If any input is short or has a unit mismatch, it makes no stock changes.
4. Deducts the BOM inputs in a transaction.
5. Adds accepted output units to Component Inventory.
6. Supports partial accepted-output postings up to the remaining planned quantity.

**Important:** Enter only approved BOM quantities and verified stock. The system currently performs direct recipe-line consumption. Child-component lines consume existing child-component stock; it does not automatically explode multiple lower-level BOMs and raise all dependent manufacturing orders recursively. Plan and create child-component manufacturing orders separately where required.

## Component inventory Excel import

- Download the `.xlsx` template from Component Inventory.
- Fill the `Inventory Upload` sheet. Keep the sheet name and headers unchanged: `Part No`, `Part Name`, `Physical Qty`, `Unit`, `Location`.
- The import matches by Part No. It validates duplicate/unknown part numbers, quantities, units and existing reservations.
- Import is all-or-nothing. For listed parts, Physical Qty replaces on-hand stock; reserved quantity is preserved. Omitted parts are unchanged.

## Existing material planning controls

- Finished-product BOM requirements are compared against component inventory.
- Reservations are all-or-nothing and material issue deducts reserved component quantities.
- Raw material inventory is separate from component inventory.
- Raw-material consumption for a manufactured component is defined in its component manufacturing BOM and is deducted when a Manufacturing Order is completed.

## Scope and operational cautions

This is a local ERP application foundation and workflow implementation, not a certified accounting or production-control system. The current Procurement screen is a stock/reorder overview; full supplier master, purchase requisitions, purchase orders, goods receipt notes, supplier invoices and payment reconciliation are not yet implemented. Manufacturing costing, scrap/yield, rework, returns, barcode/serial labels and recursive multi-level shortage explosion are also future work. Validate the application and your engineering BOMs with a test database before using it for live production.

The project includes the 178-part CSV seed from the prior project. It seeds only when Parts Master is empty. It does not infer purchased/manufactured classifications from the part names.
