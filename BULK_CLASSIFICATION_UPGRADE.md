# HM Agro v1.3 – Bulk Part Classification

## What's added
- Bulk classification upload from Excel, matched by Part No.
- Downloadable classification template with dropdown validation.
- Export of the current part classification list.
- Parts Master filters for component type and search by part name/number.
- Counts for total parts and unclassified parts.
- Individual Part edit form now retains/edits Preferred Supply Mode.

## Classification values
- `PURCHASED` – bought as a ready-made component; defaults to `SUPPLIER`.
- `MANUFACTURED` – made in the HM Agro workshop; defaults to `IN_HOUSE`.
- `SUB_ASSEMBLY` – assembled in-house from child components; defaults to `IN_HOUSE`.
- `UNCLASSIFIED` – not yet reviewed.

## Upgrade steps in STS
1. Stop the currently running HM Agro application.
2. Extract this ZIP to a new folder (keep a backup of your current project).
3. In STS, choose **File → Import → Maven → Existing Maven Projects** and select the extracted project folder.
4. Right-click the project → **Maven → Update Project**; enable **Force Update of Snapshots/Releases** and click OK.
5. Run `HmAgroApplication.java` as a Spring Boot App.
6. Open `http://localhost:8080/parts`.

The project uses `spring.jpa.hibernate.ddl-auto=update`; Hibernate should add the `preferred_supply_mode` column if it is missing. No existing part, stock balance, or BOM rows are intentionally deleted or rewritten by this upgrade.

## How to classify
1. Open Parts Master.
2. Click **Download classification template**.
3. Fill the Component Type column using the dropdown. Keep Part No unchanged.
4. Set Preferred Supply Mode if needed (`SUPPLIER` or `IN_HOUSE`).
5. Save as `.xlsx`, choose it in the upload control, and click **Upload & apply**.
6. Review the success/error message and filter by `UNCLASSIFIED` to find remaining parts.

The template has blank classification cells intentionally: it does not guess how a part is sourced or manufactured. Classify according to the actual HM Agro workshop process.
