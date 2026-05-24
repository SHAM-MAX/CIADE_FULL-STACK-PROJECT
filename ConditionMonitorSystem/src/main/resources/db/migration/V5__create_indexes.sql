CREATE INDEX IF NOT EXISTS idx_user_roles_user_id
    ON monitoring.user_roles (user_id);

CREATE INDEX IF NOT EXISTS idx_user_roles_role_id
    ON monitoring.user_roles (role_id);

CREATE INDEX IF NOT EXISTS idx_machines_status
    ON monitoring.machines (status);

CREATE INDEX IF NOT EXISTS idx_machines_status_since
    ON monitoring.machines (status_since);

CREATE INDEX IF NOT EXISTS idx_machines_last_updated
    ON monitoring.machines (last_updated);

CREATE INDEX IF NOT EXISTS idx_sensor_data_machine_recorded_at
    ON monitoring.sensor_data (machine_id, recorded_at DESC);

CREATE INDEX IF NOT EXISTS idx_predictions_machine_predicted_at
    ON monitoring.predictions (machine_id, predicted_at DESC);

CREATE INDEX IF NOT EXISTS idx_predictions_predicted_status
    ON monitoring.predictions (predicted_status);

CREATE INDEX IF NOT EXISTS idx_alerts_machine_status
    ON monitoring.alerts (machine_id, status);

CREATE INDEX IF NOT EXISTS idx_alerts_triggered_at
    ON monitoring.alerts (triggered_at DESC);

CREATE INDEX IF NOT EXISTS idx_maintenance_records_machine_scheduled_at
    ON monitoring.maintenance_records (machine_id, scheduled_at DESC);

CREATE INDEX IF NOT EXISTS idx_audit_logs_timestamp
    ON monitoring.audit_logs (timestamp DESC);
