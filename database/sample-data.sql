-- HM Agro Plough Manufacturing App - sample validation data
-- Run AFTER starting the Spring Boot app once (Hibernate creates the tables).
-- Safe to re-run: materials/orders/logs are inserted only when their sample keys are absent.
-- All records below are synthetic demo data. They do not represent actual purchases or production.

BEGIN;

-- 1) Raw materials: includes healthy stock and low-stock items to test reorder alerts.
INSERT INTO raw_materials
    (name, grade, specification, unit, stock_qty, reorder_level, average_rate, storage_location)
SELECT v.name, v.grade, v.specification, v.unit, v.stock_qty, v.reorder_level, v.average_rate, v.storage_location
FROM (VALUES
    ('MS Flat', 'IS 2062 E250', '50 x 6 mm', 'Kg', 420.00, 150.00, 68.50, 'Steel Rack A1'),
    ('MS Flat', 'IS 2062 E250', '75 x 8 mm', 'Kg', 85.00, 120.00, 69.00, 'Steel Rack A1'),
    ('MS Angle', 'IS 2062 E250', '50 x 50 x 6 mm', 'Kg', 310.00, 100.00, 70.00, 'Steel Rack A2'),
    ('MS Channel', 'IS 2062 E250', '75 x 40 mm', 'Kg', 190.00, 80.00, 72.00, 'Steel Rack A3'),
    ('MS Sheet', 'IS 2062', '6 mm thick', 'Kg', 65.00, 100.00, 74.00, 'Sheet Store'),
    ('MS Round Bar', 'EN8', '25 mm dia', 'Kg', 145.00, 50.00, 82.00, 'Steel Rack B1'),
    ('High Tensile Bolt', 'Grade 8.8', 'M16 x 50 mm', 'Nos', 240.00, 100.00, 18.00, 'Fastener Bin F1'),
    ('High Tensile Nut', 'Grade 8', 'M16', 'Nos', 75.00, 100.00, 6.50, 'Fastener Bin F1'),
    ('Spring Washer', 'MS', 'M16', 'Nos', 600.00, 200.00, 1.20, 'Fastener Bin F2'),
    ('Cutting Disc', 'Abrasive', '4 inch', 'Nos', 48.00, 30.00, 22.00, 'Consumables C1'),
    ('Welding Electrode', 'E6013', '3.15 mm', 'Kg', 32.00, 25.00, 145.00, 'Welding Store'),
    ('Primer Paint', 'Red Oxide', 'Industrial primer', 'Litre', 18.00, 25.00, 185.00, 'Paint Store'),
    ('Enamel Paint', 'HM Agro Green', 'Industrial enamel', 'Litre', 42.00, 20.00, 260.00, 'Paint Store'),
    ('Thinner', 'Industrial', 'Paint thinner', 'Litre', 12.00, 15.00, 115.00, 'Paint Store'),
    ('Grease', 'Multipurpose', 'NLGI-2', 'Kg', 28.00, 10.00, 210.00, 'Consumables C2')
) AS v(name, grade, specification, unit, stock_qty, reorder_level, average_rate, storage_location)
WHERE NOT EXISTS (
    SELECT 1 FROM raw_materials r
    WHERE lower(r.name) = lower(v.name)
      AND coalesce(r.grade, '') = coalesce(v.grade, '')
      AND coalesce(r.specification, '') = coalesce(v.specification, '')
);

-- 2) Production orders distributed across the workflow so every production screen has data.
INSERT INTO work_orders
    (order_no, product_name, product_model, planned_qty, completed_qty, priority, status, current_stage, target_date, notes)
VALUES
    ('DEMO-WO-001', 'Hydraulic Reversible MB Plough', 'HM-HRMB-2B', 5, 0, 'High', 'Planning', 'Material Planning', CURRENT_DATE + 14, '[SAMPLE] New batch awaiting material confirmation.'),
    ('DEMO-WO-002', 'Hydraulic Reversible MB Plough', 'HM-HRMB-3B', 4, 0, 'Normal', 'In Progress', 'Cutting', CURRENT_DATE + 12, '[SAMPLE] Plates and structural members in cutting.'),
    ('DEMO-WO-003', 'Rigid Plough', 'HM-RP-2B', 6, 2, 'Normal', 'In Progress', 'Welding', CURRENT_DATE + 10, '[SAMPLE] Frame fabrication and welding underway.'),
    ('DEMO-WO-004', 'Hydraulic Reversible MB Plough', 'HM-HRMB-2B', 3, 3, 'High', 'In Progress', 'Final Assembly', CURRENT_DATE + 3, '[SAMPLE] Assembly completed; ready for inspection.'),
    ('DEMO-WO-005', 'Rigid Plough', 'HM-RP-3B', 4, 4, 'High', 'In Progress', 'Quality Inspection', CURRENT_DATE + 2, '[SAMPLE] Dimensional and weld inspection pending approval.'),
    ('DEMO-WO-006', 'Hydraulic Reversible MB Plough', 'HM-HRMB-3B', 2, 2, 'Normal', 'In Progress', 'Painting', CURRENT_DATE + 1, '[SAMPLE] Surface preparation and painting in progress.'),
    ('DEMO-WO-007', 'Rigid Plough', 'HM-RP-2B', 5, 5, 'Normal', 'In Progress', 'Tagging', CURRENT_DATE, '[SAMPLE] Paint cured; product identification tagging pending.'),
    ('DEMO-WO-008', 'Hydraulic Reversible MB Plough', 'HM-HRMB-2B', 2, 2, 'Low', 'Completed', 'Finished Goods', CURRENT_DATE - 2, '[SAMPLE] Completed demo order ready for dispatch.')
ON CONFLICT (order_no) DO NOTHING;

-- 3) Stage history. Work-order IDs are resolved by order number, not hard-coded.
INSERT INTO production_stage_logs
    (work_order_id, stage, status, quantity, assigned_to, remarks, updated_at)
SELECT w.id, x.stage, x.status, x.quantity, x.assigned_to, x.remarks, CURRENT_TIMESTAMP - (x.hours_ago * INTERVAL '1 hour')
FROM (VALUES
    ('DEMO-WO-002', 'Material Planning', 'Completed', 4, 'Stores Team', '[SAMPLE] Material issue confirmed.', 30),
    ('DEMO-WO-002', 'Cutting', 'In Progress', 2, 'Cutting Team A', '[SAMPLE] First two sets cut; balance pending.', 5),
    ('DEMO-WO-003', 'Fabrication', 'Completed', 6, 'Fabrication Team', '[SAMPLE] Main frames fabricated.', 28),
    ('DEMO-WO-003', 'Welding', 'In Progress', 4, 'Welding Team B', '[SAMPLE] Welding underway; two sets remain.', 3),
    ('DEMO-WO-004', 'Final Assembly', 'Completed', 3, 'Assembly Team', '[SAMPLE] Assembly checklist completed.', 8),
    ('DEMO-WO-005', 'Quality Inspection', 'In Progress', 4, 'QC Inspector 1', '[SAMPLE] Checking dimensions, weld quality and fitment.', 2),
    ('DEMO-WO-006', 'Quality Inspection', 'Approved', 2, 'QC Inspector 2', '[SAMPLE] Inspection passed; released to painting.', 12),
    ('DEMO-WO-006', 'Painting', 'In Progress', 2, 'Paint Shop A', '[SAMPLE] Primer applied; top coat in progress.', 1),
    ('DEMO-WO-007', 'Quality Inspection', 'Approved', 5, 'QC Inspector 1', '[SAMPLE] Inspection approved.', 36),
    ('DEMO-WO-007', 'Painting', 'Completed', 5, 'Paint Shop B', '[SAMPLE] HM Agro green top coat completed.', 18),
    ('DEMO-WO-007', 'Tagging', 'In Progress', 3, 'Finishing Team', '[SAMPLE] Three of five units tagged.', 1),
    ('DEMO-WO-008', 'Painting', 'Completed', 2, 'Paint Shop A', '[SAMPLE] Painting completed.', 72),
    ('DEMO-WO-008', 'Tagging', 'Completed', 2, 'Finishing Team', '[SAMPLE] Serial tags fixed and checked.', 60),
    ('DEMO-WO-008', 'Finished Goods', 'Completed', 2, 'Stores Team', '[SAMPLE] Moved to finished goods area.', 48)
) AS x(order_no, stage, status, quantity, assigned_to, remarks, hours_ago)
JOIN work_orders w ON w.order_no = x.order_no
WHERE NOT EXISTS (
    SELECT 1 FROM production_stage_logs l
    WHERE l.work_order_id = w.id
      AND l.stage = x.stage
      AND l.remarks = x.remarks
);

-- 4) Helpful indexes for common lookups and work-order history.
CREATE INDEX IF NOT EXISTS idx_parts_part_name ON parts (part_name);
CREATE INDEX IF NOT EXISTS idx_parts_part_no ON parts (part_no);
CREATE INDEX IF NOT EXISTS idx_work_orders_current_stage ON work_orders (current_stage);
CREATE INDEX IF NOT EXISTS idx_work_orders_status ON work_orders (status);
CREATE INDEX IF NOT EXISTS idx_stage_logs_work_order_updated ON production_stage_logs (work_order_id, updated_at DESC);



-- 5) Sample product BOMs. Component lines are linked to the imported Parts Master by Part No.
INSERT INTO product_boms (product_model, product_name, version, notes)
VALUES
 ('HM-HRMB-2B', 'Hydraulic Reversible MB Plough', '1.0', '[SAMPLE] Demonstration BOM; verify quantities against your engineering drawing.'),
 ('HM-RP-2B', 'Rigid Plough', '1.0', '[SAMPLE] Demonstration BOM; verify quantities against your engineering drawing.')
ON CONFLICT (product_model) DO NOTHING;

-- DEMO quantities only: replace with approved production quantities before using for actual manufacturing.
INSERT INTO bom_items (bom_id, part_id, part_no, part_name, quantity_per_unit, unit, notes)
SELECT b.id, p.id, p.part_no, p.part_name, v.qty, 'Nos', '[SAMPLE] Verify quantity before production.'
FROM (VALUES
 ('HM-HRMB-2B','HM-PL-0001',2.000),
 ('HM-HRMB-2B','HM-PL-0003',2.000),
 ('HM-HRMB-2B','HM-PL-0006',1.000),
 ('HM-HRMB-2B','HM-PL-0017',1.000),
 ('HM-RP-2B','HM-PL-0159',4.000),
 ('HM-RP-2B','HM-PL-0165',4.000),
 ('HM-RP-2B','HM-PL-0168',8.000),
 ('HM-RP-2B','HM-PL-0170',4.000)
) AS v(model, part_no, qty)
JOIN product_boms b ON b.product_model = v.model
JOIN parts p ON p.part_no = v.part_no
WHERE NOT EXISTS (
 SELECT 1 FROM bom_items bi WHERE bi.bom_id=b.id AND bi.part_id=p.id
);

COMMIT;

-- Quick validation checks:
-- SELECT count(*) AS raw_material_count FROM raw_materials;
-- SELECT count(*) AS demo_order_count FROM work_orders WHERE order_no LIKE 'DEMO-WO-%';
-- SELECT current_stage, count(*) FROM work_orders GROUP BY current_stage ORDER BY current_stage;
-- SELECT count(*) AS demo_stage_updates FROM production_stage_logs WHERE remarks LIKE '[SAMPLE]%';
