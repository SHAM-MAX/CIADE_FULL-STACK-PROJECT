CREATE OR REPLACE FUNCTION monitoring.set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_roles_updated_at') THEN
        CREATE TRIGGER trg_roles_updated_at
        BEFORE UPDATE ON monitoring.roles
        FOR EACH ROW
        EXECUTE FUNCTION monitoring.set_updated_at();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_users_updated_at') THEN
        CREATE TRIGGER trg_users_updated_at
        BEFORE UPDATE ON monitoring.users
        FOR EACH ROW
        EXECUTE FUNCTION monitoring.set_updated_at();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_machines_updated_at') THEN
        CREATE TRIGGER trg_machines_updated_at
        BEFORE UPDATE ON monitoring.machines
        FOR EACH ROW
        EXECUTE FUNCTION monitoring.set_updated_at();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_sensor_data_updated_at') THEN
        CREATE TRIGGER trg_sensor_data_updated_at
        BEFORE UPDATE ON monitoring.sensor_data
        FOR EACH ROW
        EXECUTE FUNCTION monitoring.set_updated_at();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_predictions_updated_at') THEN
        CREATE TRIGGER trg_predictions_updated_at
        BEFORE UPDATE ON monitoring.predictions
        FOR EACH ROW
        EXECUTE FUNCTION monitoring.set_updated_at();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_alerts_updated_at') THEN
        CREATE TRIGGER trg_alerts_updated_at
        BEFORE UPDATE ON monitoring.alerts
        FOR EACH ROW
        EXECUTE FUNCTION monitoring.set_updated_at();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_maintenance_records_updated_at') THEN
        CREATE TRIGGER trg_maintenance_records_updated_at
        BEFORE UPDATE ON monitoring.maintenance_records
        FOR EACH ROW
        EXECUTE FUNCTION monitoring.set_updated_at();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_audit_logs_updated_at') THEN
        CREATE TRIGGER trg_audit_logs_updated_at
        BEFORE UPDATE ON monitoring.audit_logs
        FOR EACH ROW
        EXECUTE FUNCTION monitoring.set_updated_at();
    END IF;
END;
$$;
