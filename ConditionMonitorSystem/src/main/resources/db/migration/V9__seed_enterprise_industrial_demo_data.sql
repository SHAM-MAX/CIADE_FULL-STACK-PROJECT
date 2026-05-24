WITH demo_companies(name, code) AS (
    VALUES
        ('Atlas Automotive Components', 'ATLAS_AUTO'),
        ('Northwind Food Processing', 'NORTHWIND_FOOD'),
        ('HelioSteel Energy Systems', 'HELIOSTEEL')
)
INSERT INTO monitoring.companies (name, code, active)
SELECT name, code, TRUE
FROM demo_companies
ON CONFLICT (code) DO UPDATE
SET name = EXCLUDED.name,
    active = EXCLUDED.active,
    updated_at = CURRENT_TIMESTAMP;

WITH demo_users(username, name, email, bio, role_name, company_code) AS (
    VALUES
        ('platform.admin@cbm.local', 'Priya Raman', 'platform.admin@cbm.local', 'Platform operations lead for the CBM demo estate', 'SUPER_ADMIN', 'ATLAS_AUTO'),
        ('atlas.admin@cbm.local', 'Marcus Chen', 'atlas.admin@cbm.local', 'Reliability manager for Atlas Automotive', 'ADMIN', 'ATLAS_AUTO'),
        ('atlas.engineer@cbm.local', 'Elena Petrova', 'atlas.engineer@cbm.local', 'Rotating equipment engineer for stamping and assembly lines', 'ENGINEER', 'ATLAS_AUTO'),
        ('atlas.operator@cbm.local', 'Jamal Brooks', 'atlas.operator@cbm.local', 'Shift operator for the Detroit body shop', 'OPERATOR', 'ATLAS_AUTO'),
        ('atlas.customer@cbm.local', 'Sofia Alvarez', 'atlas.customer@cbm.local', 'Customer portal user assigned to priority Atlas assets', 'CUSTOMER_USER', 'ATLAS_AUTO'),
        ('northwind.admin@cbm.local', 'Ananya Iyer', 'northwind.admin@cbm.local', 'Plant maintenance lead for Northwind Food Processing', 'ADMIN', 'NORTHWIND_FOOD'),
        ('northwind.engineer@cbm.local', 'Owen Miller', 'northwind.engineer@cbm.local', 'Condition monitoring engineer for packaging and cold-chain lines', 'ENGINEER', 'NORTHWIND_FOOD'),
        ('northwind.operator@cbm.local', 'Maya Singh', 'northwind.operator@cbm.local', 'Line operator for filling and cooling assets', 'OPERATOR', 'NORTHWIND_FOOD'),
        ('northwind.customer@cbm.local', 'Luca Romano', 'northwind.customer@cbm.local', 'Customer portal user for Northwind assigned machines', 'CUSTOMER_USER', 'NORTHWIND_FOOD'),
        ('heliosteel.admin@cbm.local', 'Grace Kim', 'heliosteel.admin@cbm.local', 'Operations director for turbine and compressor assets', 'ADMIN', 'HELIOSTEEL'),
        ('heliosteel.engineer@cbm.local', 'Nikhil Shah', 'heliosteel.engineer@cbm.local', 'Predictive maintenance engineer for heavy industrial drives', 'ENGINEER', 'HELIOSTEEL'),
        ('heliosteel.operator@cbm.local', 'Hannah Weber', 'heliosteel.operator@cbm.local', 'Control room operator for rolling and generation systems', 'OPERATOR', 'HELIOSTEEL'),
        ('heliosteel.customer@cbm.local', 'Diego Torres', 'heliosteel.customer@cbm.local', 'Customer portal user for HelioSteel contracted assets', 'CUSTOMER_USER', 'HELIOSTEEL')
),
inserted_users AS (
    INSERT INTO monitoring.users (username, name, email, bio, password, password_changed_at, company_id)
    SELECT
        u.username,
        u.name,
        u.email,
        u.bio,
        '$2a$10$Ld4u9Ti5U1ohkoSFmFi0b.Oe.AuDRCxBwXw0isvdKK6DjL.54RrdC',
        CURRENT_TIMESTAMP,
        c.id
    FROM demo_users u
    JOIN monitoring.companies c ON c.code = u.company_code
    ON CONFLICT (email) DO UPDATE
    SET username = EXCLUDED.username,
        name = EXCLUDED.name,
        bio = EXCLUDED.bio,
        company_id = EXCLUDED.company_id,
        updated_at = CURRENT_TIMESTAMP
    RETURNING id, email
)
INSERT INTO monitoring.user_roles (user_id, role_id)
SELECT usr.id, role.id
FROM demo_users du
JOIN monitoring.users usr ON usr.email = du.email
JOIN monitoring.roles role ON role.name = du.role_name
ON CONFLICT (user_id, role_id) DO NOTHING;

WITH demo_machines(company_code, code, name, location, rpm_rated, temperature_limit, vibration_limit, status) AS (
    VALUES
        ('ATLAS_AUTO', 'ATL-DET-CNV-101', 'Detroit Body Shop Conveyor Motor 101', 'Detroit Assembly Plant - Body Shop Line 1', 1780, 82.0, 5.6, 'OPTIMAL'),
        ('ATLAS_AUTO', 'ATL-DET-HYD-204', 'Detroit Press Hydraulic Motor 204', 'Detroit Assembly Plant - Stamping Press 2', 1450, 88.0, 6.2, 'WARNING'),
        ('ATLAS_AUTO', 'ATL-DET-CNC-310', 'Detroit CNC Spindle System 310', 'Detroit Assembly Plant - CNC Cell A', 3600, 74.0, 4.8, 'OPTIMAL'),
        ('ATLAS_AUTO', 'ATL-DET-FAN-415', 'Detroit Paint Booth Exhaust Fan 415', 'Detroit Assembly Plant - Paint Booth', 1200, 76.0, 5.0, 'FAILURE'),
        ('ATLAS_AUTO', 'ATL-TOL-CNV-120', 'Toledo Final Line Conveyor Motor 120', 'Toledo Final Assembly - Trim Line', 1750, 80.0, 5.4, 'OPTIMAL'),
        ('ATLAS_AUTO', 'ATL-TOL-CMP-233', 'Toledo Pneumatic Compressor 233', 'Toledo Final Assembly - Compressor Room', 2950, 86.0, 6.0, 'WARNING'),
        ('ATLAS_AUTO', 'ATL-TOL-PKG-344', 'Toledo Parts Packaging Motor 344', 'Toledo Final Assembly - Kitting Area', 1650, 78.0, 5.1, 'OPTIMAL'),
        ('ATLAS_AUTO', 'ATL-TOL-CLG-451', 'Toledo Servo Cooling Pump 451', 'Toledo Final Assembly - Cooling Loop B', 2100, 72.0, 4.5, 'OPTIMAL'),
        ('NORTHWIND_FOOD', 'NWF-OMA-MIX-101', 'Omaha Mixing Line Gear Motor 101', 'Omaha Processing Plant - Mixing Line 1', 1320, 68.0, 4.6, 'OPTIMAL'),
        ('NORTHWIND_FOOD', 'NWF-OMA-PKG-205', 'Omaha High-Speed Packaging Motor 205', 'Omaha Processing Plant - Packaging Hall', 2400, 72.0, 5.0, 'WARNING'),
        ('NORTHWIND_FOOD', 'NWF-OMA-CLG-318', 'Omaha Ammonia Cooling Compressor 318', 'Omaha Processing Plant - Cold Storage', 3000, 64.0, 4.4, 'FAILURE'),
        ('NORTHWIND_FOOD', 'NWF-OMA-CNV-422', 'Omaha Washdown Conveyor Motor 422', 'Omaha Processing Plant - Washdown Line', 1500, 70.0, 4.8, 'OPTIMAL'),
        ('NORTHWIND_FOOD', 'NWF-FRE-PMP-112', 'Fresno CIP Pump Motor 112', 'Fresno Beverage Plant - CIP Room', 1800, 70.0, 4.9, 'OPTIMAL'),
        ('NORTHWIND_FOOD', 'NWF-FRE-FIL-219', 'Fresno Bottle Filling Servo 219', 'Fresno Beverage Plant - Filling Line 2', 2200, 73.0, 5.2, 'WARNING'),
        ('NORTHWIND_FOOD', 'NWF-FRE-CNV-333', 'Fresno Labeling Conveyor Motor 333', 'Fresno Beverage Plant - Labeling Line', 1600, 71.0, 4.7, 'OPTIMAL'),
        ('NORTHWIND_FOOD', 'NWF-FRE-CMP-447', 'Fresno Air Compressor 447', 'Fresno Beverage Plant - Utility Bay', 2850, 82.0, 5.9, 'OPTIMAL'),
        ('HELIOSTEEL', 'HLS-GRY-TUR-101', 'Gary Turbine Lube Oil Pump 101', 'Gary Energy Works - Turbine Hall', 3600, 90.0, 6.5, 'WARNING'),
        ('HELIOSTEEL', 'HLS-GRY-CMP-214', 'Gary Blast Furnace Compressor 214', 'Gary Energy Works - Furnace Utility Deck', 3200, 94.0, 6.8, 'FAILURE'),
        ('HELIOSTEEL', 'HLS-GRY-CNV-325', 'Gary Slab Transfer Conveyor Motor 325', 'Gary Energy Works - Transfer Bed', 1180, 86.0, 6.1, 'OPTIMAL'),
        ('HELIOSTEEL', 'HLS-GRY-HYD-430', 'Gary Rolling Mill Hydraulic Motor 430', 'Gary Energy Works - Hot Rolling Mill', 1480, 92.0, 6.4, 'WARNING'),
        ('HELIOSTEEL', 'HLS-RNO-CNC-116', 'Reno Precision CNC Axis Drive 116', 'Reno Fabrication Plant - Machining Bay', 4200, 78.0, 5.2, 'OPTIMAL'),
        ('HELIOSTEEL', 'HLS-RNO-PKG-221', 'Reno Crating Packaging Motor 221', 'Reno Fabrication Plant - Dispatch Line', 1500, 76.0, 5.0, 'OPTIMAL'),
        ('HELIOSTEEL', 'HLS-RNO-CLG-337', 'Reno Furnace Cooling Pump 337', 'Reno Fabrication Plant - Cooling Tower', 2250, 84.0, 5.8, 'WARNING'),
        ('HELIOSTEEL', 'HLS-RNO-CMP-449', 'Reno Instrument Air Compressor 449', 'Reno Fabrication Plant - Utility Room', 3000, 88.0, 6.0, 'OPTIMAL')
)
INSERT INTO monitoring.machines (
    code, name, location, rpm_rated, temperature_limit, vibration_limit, status, status_since, last_updated, company_id
)
SELECT
    m.code,
    m.name,
    m.location,
    m.rpm_rated,
    m.temperature_limit,
    m.vibration_limit,
    m.status,
    CURRENT_TIMESTAMP - CASE m.status
        WHEN 'FAILURE' THEN INTERVAL '18 hours'
        WHEN 'WARNING' THEN INTERVAL '2 days'
        ELSE INTERVAL '12 days'
    END,
    CURRENT_TIMESTAMP - INTERVAL '15 minutes',
    c.id
FROM demo_machines m
JOIN monitoring.companies c ON c.code = m.company_code
ON CONFLICT (code) DO UPDATE
SET name = EXCLUDED.name,
    location = EXCLUDED.location,
    rpm_rated = EXCLUDED.rpm_rated,
    temperature_limit = EXCLUDED.temperature_limit,
    vibration_limit = EXCLUDED.vibration_limit,
    status = EXCLUDED.status,
    status_since = EXCLUDED.status_since,
    last_updated = EXCLUDED.last_updated,
    company_id = EXCLUDED.company_id,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO monitoring.user_machine_access (user_id, machine_id)
SELECT u.id, m.id
FROM monitoring.users u
JOIN monitoring.machines m ON (
    (u.email = 'atlas.customer@cbm.local' AND m.code IN ('ATL-DET-HYD-204', 'ATL-DET-FAN-415', 'ATL-TOL-CMP-233', 'ATL-TOL-CLG-451'))
    OR (u.email = 'northwind.customer@cbm.local' AND m.code IN ('NWF-OMA-PKG-205', 'NWF-OMA-CLG-318', 'NWF-FRE-FIL-219', 'NWF-FRE-CMP-447'))
    OR (u.email = 'heliosteel.customer@cbm.local' AND m.code IN ('HLS-GRY-TUR-101', 'HLS-GRY-CMP-214', 'HLS-GRY-HYD-430', 'HLS-RNO-CLG-337'))
)
ON CONFLICT (user_id, machine_id) DO NOTHING;

INSERT INTO monitoring.sensor_data (machine_id, temperature, vibration, rpm, recorded_at)
SELECT
    m.id,
    CAST(round(CAST(
        CASE m.status
            WHEN 'FAILURE' THEN m.temperature_limit + 1.5 + (g.step % 8) * 0.55 + sin(g.step / 2.0) * 1.8
            WHEN 'WARNING' THEN m.temperature_limit * 0.84 + (g.step % 10) * 0.33 + sin(g.step / 3.0) * 1.4
            ELSE m.temperature_limit * 0.58 + (g.step % 7) * 0.22 + sin(g.step / 4.0) * 0.9
        END AS numeric), 2) AS double precision),
    CAST(round(CAST(
        CASE m.status
            WHEN 'FAILURE' THEN m.vibration_limit + 0.25 + (g.step % 6) * 0.18 + abs(sin(g.step / 2.0)) * 0.55
            WHEN 'WARNING' THEN m.vibration_limit * 0.80 + (g.step % 8) * 0.08 + abs(sin(g.step / 3.0)) * 0.35
            ELSE m.vibration_limit * 0.42 + (g.step % 5) * 0.05 + abs(sin(g.step / 4.0)) * 0.18
        END AS numeric), 2) AS double precision),
    CASE m.status
        WHEN 'FAILURE' THEN m.rpm_rated + 45 + (g.step % 5) * 18
        WHEN 'WARNING' THEN CAST(m.rpm_rated * 0.88 AS integer) + (g.step % 6) * 12
        ELSE CAST(m.rpm_rated * 0.72 AS integer) + (g.step % 8) * 9
    END,
    CURRENT_TIMESTAMP - INTERVAL '14 days' + (g.step * INTERVAL '6 hours')
FROM monitoring.machines m
CROSS JOIN generate_series(0, 55) AS g(step)
WHERE m.code IN (
    'ATL-DET-CNV-101', 'ATL-DET-HYD-204', 'ATL-DET-CNC-310', 'ATL-DET-FAN-415',
    'ATL-TOL-CNV-120', 'ATL-TOL-CMP-233', 'ATL-TOL-PKG-344', 'ATL-TOL-CLG-451',
    'NWF-OMA-MIX-101', 'NWF-OMA-PKG-205', 'NWF-OMA-CLG-318', 'NWF-OMA-CNV-422',
    'NWF-FRE-PMP-112', 'NWF-FRE-FIL-219', 'NWF-FRE-CNV-333', 'NWF-FRE-CMP-447',
    'HLS-GRY-TUR-101', 'HLS-GRY-CMP-214', 'HLS-GRY-CNV-325', 'HLS-GRY-HYD-430',
    'HLS-RNO-CNC-116', 'HLS-RNO-PKG-221', 'HLS-RNO-CLG-337', 'HLS-RNO-CMP-449'
);

INSERT INTO monitoring.predictions (machine_id, predicted_status, confidence, predicted_at)
SELECT
    m.id,
    CASE
        WHEN n.step = 0 THEN m.status
        WHEN m.status = 'FAILURE' AND n.step IN (1, 2, 3) THEN 'WARNING'
        WHEN m.status = 'WARNING' AND n.step IN (1, 2) THEN 'WARNING'
        ELSE 'OPTIMAL'
    END,
    CAST(round(CAST(
        CASE m.status
            WHEN 'FAILURE' THEN 0.90 - (n.step * 0.025)
            WHEN 'WARNING' THEN 0.84 - (n.step * 0.018)
            ELSE 0.78 + (n.step * 0.012)
        END AS numeric), 3) AS double precision),
    CURRENT_TIMESTAMP - (n.step * INTERVAL '12 hours')
FROM monitoring.machines m
CROSS JOIN generate_series(0, 5) AS n(step)
WHERE m.code LIKE 'ATL-%'
   OR m.code LIKE 'NWF-%'
   OR m.code LIKE 'HLS-%';

WITH demo_alerts(machine_code, severity, status, message, triggered_offset, resolved_offset) AS (
    VALUES
        ('ATL-DET-FAN-415', 'CRITICAL', 'OPEN', 'Paint booth exhaust fan is overheating above threshold with sustained vibration spike', INTERVAL '16 hours', NULL),
        ('ATL-DET-HYD-204', 'WARNING', 'ACKNOWLEDGED', 'Hydraulic motor bearing vibration is trending upward', INTERVAL '2 days 4 hours', NULL),
        ('ATL-TOL-CMP-233', 'WARNING', 'OPEN', 'Compressor discharge temperature is approaching maintenance threshold', INTERVAL '1 day 6 hours', NULL),
        ('ATL-TOL-CLG-451', 'INFO', 'RESOLVED', 'Cooling pump returned to nominal flow after inspection', INTERVAL '7 days', INTERVAL '6 days 20 hours'),
        ('NWF-OMA-CLG-318', 'CRITICAL', 'OPEN', 'Ammonia cooling compressor has excessive vibration and high casing temperature', INTERVAL '10 hours', NULL),
        ('NWF-OMA-PKG-205', 'WARNING', 'ACKNOWLEDGED', 'Packaging servo load variation indicates belt tension drift', INTERVAL '2 days', NULL),
        ('NWF-FRE-FIL-219', 'WARNING', 'OPEN', 'Filling servo motor temperature is above normal operating envelope', INTERVAL '1 day 2 hours', NULL),
        ('NWF-FRE-CMP-447', 'INFO', 'RESOLVED', 'Utility compressor oil temperature normalized after filter replacement', INTERVAL '9 days', INTERVAL '8 days 18 hours'),
        ('HLS-GRY-CMP-214', 'CRITICAL', 'OPEN', 'Blast furnace compressor vibration exceeds shutdown advisory threshold', INTERVAL '12 hours', NULL),
        ('HLS-GRY-TUR-101', 'WARNING', 'ACKNOWLEDGED', 'Turbine lube oil pump shows early bearing degradation signature', INTERVAL '3 days', NULL),
        ('HLS-GRY-HYD-430', 'WARNING', 'OPEN', 'Rolling mill hydraulic motor load is cycling outside expected band', INTERVAL '1 day 15 hours', NULL),
        ('HLS-RNO-CLG-337', 'WARNING', 'OPEN', 'Furnace cooling pump temperature rise suggests fouled heat exchanger', INTERVAL '22 hours', NULL)
)
INSERT INTO monitoring.alerts (machine_id, severity, status, message, triggered_at, resolved_at)
SELECT
    m.id,
    a.severity,
    a.status,
    a.message,
    CURRENT_TIMESTAMP - a.triggered_offset,
    CASE WHEN a.resolved_offset IS NULL THEN NULL ELSE CURRENT_TIMESTAMP - a.resolved_offset END
FROM demo_alerts a
JOIN monitoring.machines m ON m.code = a.machine_code;

WITH demo_maintenance(machine_code, title, description, status, scheduled_offset, completed_offset) AS (
    VALUES
        ('ATL-DET-FAN-415', 'Emergency fan motor inspection', 'Inspect paint booth exhaust fan windings, coupling alignment, and bearing lubrication.', 'IN_PROGRESS', INTERVAL '-6 hours', NULL),
        ('ATL-DET-HYD-204', 'Hydraulic motor bearing service', 'Replace drive-end bearing and validate hydraulic load profile.', 'SCHEDULED', INTERVAL '-2 days', NULL),
        ('NWF-OMA-CLG-318', 'Cooling compressor shutdown maintenance', 'Inspect compressor bearing assembly and refrigerant-side operating conditions.', 'SCHEDULED', INTERVAL '-1 day', NULL),
        ('NWF-FRE-CMP-447', 'Compressor filter replacement', 'Completed inlet filter replacement and oil temperature validation.', 'COMPLETED', INTERVAL '8 days', INTERVAL '7 days 20 hours'),
        ('HLS-GRY-CMP-214', 'Blast furnace compressor vibration triage', 'Balance rotor train, check foundation bolts, and review vibration spectrum.', 'IN_PROGRESS', INTERVAL '-4 hours', NULL),
        ('HLS-GRY-TUR-101', 'Turbine pump bearing analysis', 'Collect bearing envelope data and schedule lubrication analysis.', 'SCHEDULED', INTERVAL '-3 days', NULL)
)
INSERT INTO monitoring.maintenance_records (machine_id, title, description, status, scheduled_at, completed_at)
SELECT
    m.id,
    r.title,
    r.description,
    r.status,
    CASE
        WHEN r.scheduled_offset < INTERVAL '0' THEN CURRENT_TIMESTAMP - r.scheduled_offset
        ELSE CURRENT_TIMESTAMP - r.scheduled_offset
    END,
    CASE WHEN r.completed_offset IS NULL THEN NULL ELSE CURRENT_TIMESTAMP - r.completed_offset END
FROM demo_maintenance r
JOIN monitoring.machines m ON m.code = r.machine_code;

WITH demo_audit(action, username, company_code, details, occurred_offset) AS (
    VALUES
        ('USER_LOGIN', 'platform.admin@cbm.local', 'ATLAS_AUTO', 'Platform administrator signed in to review enterprise health dashboard', INTERVAL '2 hours'),
        ('USER_LOGIN', 'atlas.admin@cbm.local', 'ATLAS_AUTO', 'Atlas reliability manager opened dashboard summary', INTERVAL '1 hour 45 minutes'),
        ('MACHINE_CREATED', 'atlas.admin@cbm.local', 'ATLAS_AUTO', 'Registered Toledo Servo Cooling Pump 451 in the Atlas tenant', INTERVAL '12 days'),
        ('SENSOR_DATA_UPLOAD', 'atlas.engineer@cbm.local', 'ATLAS_AUTO', 'Uploaded 448 historical sensor readings for Atlas plants', INTERVAL '2 days'),
        ('ALERT_ACKNOWLEDGED', 'atlas.engineer@cbm.local', 'ATLAS_AUTO', 'Acknowledged vibration warning for ATL-DET-HYD-204', INTERVAL '1 day 20 hours'),
        ('USER_MACHINE_ACCESS_UPDATED', 'atlas.admin@cbm.local', 'ATLAS_AUTO', 'Assigned Atlas customer account to four contracted machines', INTERVAL '1 day'),
        ('USER_LOGIN', 'northwind.admin@cbm.local', 'NORTHWIND_FOOD', 'Northwind admin reviewed cooling compressor failure alert', INTERVAL '3 hours'),
        ('SENSOR_DATA_UPLOAD', 'northwind.engineer@cbm.local', 'NORTHWIND_FOOD', 'Uploaded 448 sensor readings for Northwind processing and beverage lines', INTERVAL '2 days 3 hours'),
        ('PREDICTION_REVIEWED', 'northwind.engineer@cbm.local', 'NORTHWIND_FOOD', 'Reviewed predicted maintenance window for NWF-OMA-CLG-318', INTERVAL '1 day 3 hours'),
        ('USER_MACHINE_ACCESS_UPDATED', 'northwind.admin@cbm.local', 'NORTHWIND_FOOD', 'Assigned Northwind customer account to packaging, cooling, and compressor assets', INTERVAL '1 day 2 hours'),
        ('USER_LOGIN', 'heliosteel.admin@cbm.local', 'HELIOSTEEL', 'HelioSteel admin opened critical compressor dashboard', INTERVAL '2 hours 20 minutes'),
        ('SENSOR_DATA_UPLOAD', 'heliosteel.engineer@cbm.local', 'HELIOSTEEL', 'Uploaded 448 sensor readings for turbine, rolling, and compressor systems', INTERVAL '2 days 5 hours'),
        ('ALERT_ACKNOWLEDGED', 'heliosteel.engineer@cbm.local', 'HELIOSTEEL', 'Acknowledged bearing degradation signature on HLS-GRY-TUR-101', INTERVAL '1 day 18 hours'),
        ('REPORT_GENERATED', 'platform.admin@cbm.local', 'HELIOSTEEL', 'Generated enterprise prediction CSV for demo reporting workspace', INTERVAL '40 minutes')
)
INSERT INTO monitoring.audit_logs (action, username, company_id, details, timestamp)
SELECT
    a.action,
    a.username,
    c.id,
    a.details,
    CURRENT_TIMESTAMP - a.occurred_offset
FROM demo_audit a
JOIN monitoring.companies c ON c.code = a.company_code;
