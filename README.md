# HM Agro – Plough Manufacturing Management

Spring Boot 3.5 / Java 21 / PostgreSQL / Thymeleaf application.

## Included in this starter
- Dashboard for parts, raw materials, active production orders and low-stock alerts.
- Parts Master seeded from the supplied `Plough_Parts_Filled.xlsx` (178 records).
- Raw Material register with grade, specification, unit, stock, reorder level, rate and storage location.
- Production order creation and tracking.
- Stage update log with operator, quantity, status and remarks.
- Standard workflow: Material Planning → Cutting → Drilling → Bending/Forming → Machining → Fabrication → Welding → Sub-Assembly → Final Assembly → Quality Inspection → Painting → Tagging → Finished Goods.

## Requirements
- Java 21
- Maven 3.9+
- PostgreSQL 14+

## Database setup
```sql
CREATE DATABASE hmagro_plough;
```

Default local connection is `jdbc:postgresql://localhost:5432/hmagro_plough`, username `postgres`, password `postgres`.

Set environment variables to override:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `PORT`

## Run
```bash
mvn spring-boot:run
```
Open http://localhost:8080

On first startup, the application imports the 178 parts from `src/main/resources/data/plough-parts.csv`. It only seeds when the parts table is empty. Hibernate creates/updates the tables automatically (`ddl-auto=update`).

## Important scope notes
This is a working first version / foundation. It provides editable master data, material stock balances, production orders and stage history. It does **not yet** automatically deduct material consumption, manage supplier purchase orders or invoices, calculate a bill of materials, or generate finished-goods serial labels. Those should be implemented as the next phase after confirming your actual plough BOM and shop-floor process. Stage names are starter defaults and can be customized in code.

## Load sample data for screen validation

1. Start the Spring Boot application once so Hibernate can create/update the PostgreSQL tables.
2. Open pgAdmin, select the `hmagro_plough` database, open Query Tool, and run `database/sample-data.sql`.
3. Refresh the app. The Dashboard, Raw Materials, Procurement, Production Orders, Quality Inspection, and Painting & Tagging screens should now show sample records.
4. The script is designed to be re-run without duplicating its sample materials, demo work orders, or stage-history rows.

The records are synthetic and labelled `[SAMPLE]` in work-order notes and stage remarks. They are for UI/workflow validation only, not actual stock or accounting records.


## Bill of Materials (BOM)

The BOM module lets you define one component list per product model. Create a BOM using the same model code entered on a production order (for example `HM-HRMB-2B`), then add components from the imported Parts Master and enter quantity per finished plough.

When you open a production order, the app matches its model code to the BOM and calculates each component requirement as:

`Quantity required = Quantity per plough × Planned production quantity`

### Sample validation data

Run `database/sample-data.sql` after starting the application once, so Hibernate has created the tables. The script adds demo raw materials, production orders, stage logs and two sample BOMs. It is safe to re-run without duplicating the demo keys.

**Important:** The quantities in the sample BOMs are illustrative only. They are not approved engineering specifications. Replace them with your actual measured/approved quantities before using BOM figures for purchasing or production. This version calculates component requirements only; it does not reserve or deduct inventory automatically.


## Component inventory, material planning and issue control

This phase adds a separate **Component Inventory** for parts from Parts Master. It is intentionally separate from the **Raw Materials** register (MS flats, angles, channels, plates, etc.). The current product BOM contains part/component lines, not raw-material consumption recipes, so this phase calculates stock needs for BOM components only. Raw-material planning will require approved raw-material usage/yield definitions for each manufactured component.

### Workflow
1. Open **Component Inventory** and enter verified physical on-hand quantities for stocked parts. Parts without a stock record are treated as zero stock.
2. Open a Production Order. **Material planning & stock availability** compares BOM requirements with on-hand, already-reserved, available and shortage quantities.
3. Choose **Reserve all required components**. Reservation is all-or-nothing: it will not reserve partially if any component is short.
4. When the workshop physically receives the materials, choose **Record material issue**. This creates an issue record and deducts the reserved quantity from component on-hand stock.

The application does not deduct stock merely because a production order is created or a reservation is made. Reservation reduces available stock but does not reduce on-hand stock. Material issue reduces both on-hand and reserved stock. The issue action currently issues the full reserved quantity in one transaction; partial issues, returns, scrap and raw-material cutting yield are future enhancements.

**Important:** Set component stock from a verified physical count. Do not use the illustrative BOM quantities for live production until engineering quantities are confirmed. Existing raw-material stock and component stock are independent balances.


## Material planning and component inventory
- Component Inventory maintains on-hand, reserved, available and location quantities for Parts Master items.
- Material Planning summarizes open work orders, BOM coverage and shortage lines.
- A work order can reserve all BOM component quantities only when every component is available and the stock unit matches the BOM unit.
- Recording a material issue deducts the reserved quantities from component stock and stores an issue header and line history.
- Raw Materials (MS flats, angles, channels, sheets, etc.) remain a separate inventory class. Their consumption is not inferred from the component BOM; add approved raw-material usage mapping before using that calculation.
- Enter verified opening stock balances before trying to reserve demo orders. Demo BOM quantities remain illustrative until approved by engineering.

Optional database script: `database/material-planning-schema.sql` creates the component stock, reservation and material issue tables. Run it only if you prefer explicit SQL setup; Hibernate also creates these tables at startup.


## Deploy / first-use checklist for this phase
1. Deploy this updated project to the same PostgreSQL database as the current app.
2. Start the app once. With `spring.jpa.hibernate.ddl-auto=update`, Hibernate creates `part_stock`, `material_reservations`, `material_issues` and `material_issue_lines`.
3. Open **Component Inventory** and enter verified physical balances for the component parts you actually have. Do not use sample quantities as opening stock.
4. Open **Material Planning** to review all open orders. Open an order to inspect the component-by-component stock calculation.
5. Use **Reserve all required components** only after the BOM and physical stock balances have been verified.
6. Use **Record material issue** when the store physically hands the reserved parts to the workshop. The issue deducts stock and records an issue slip with its component lines.

The optional SQL schema file is for manual database setup only. Do not run it if Hibernate has already created the tables unless you want an explicit schema check; it uses `IF NOT EXISTS`.
