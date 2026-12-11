-- HM Agro multi-level component manufacturing + job-card upgrade
-- Take a PostgreSQL backup before running this script.
-- Existing manufacturing BOM rows remain RAW_MATERIAL rows.
ALTER TABLE manufacturing_bom_items ALTER COLUMN material_id DROP NOT NULL;
ALTER TABLE manufacturing_bom_items ADD COLUMN IF NOT EXISTS component_part_id BIGINT;
ALTER TABLE manufacturing_bom_items ADD COLUMN IF NOT EXISTS line_type VARCHAR(30) NOT NULL DEFAULT 'RAW_MATERIAL';
UPDATE manufacturing_bom_items SET line_type='RAW_MATERIAL' WHERE line_type IS NULL;
DO $$ BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname='fk_mfg_bom_component_part') THEN
    ALTER TABLE manufacturing_bom_items ADD CONSTRAINT fk_mfg_bom_component_part FOREIGN KEY (component_part_id) REFERENCES parts(id);
  END IF;
END $$;
CREATE INDEX IF NOT EXISTS idx_mfg_bom_component_part ON manufacturing_bom_items(component_part_id);
-- manufacturing_orders and manufacturing_job_steps are created by Hibernate on startup.
