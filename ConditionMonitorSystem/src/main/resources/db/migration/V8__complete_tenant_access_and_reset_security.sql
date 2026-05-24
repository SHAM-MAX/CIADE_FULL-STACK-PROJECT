ALTER TABLE monitoring.users
    ADD COLUMN IF NOT EXISTS password_changed_at TIMESTAMP(6);

UPDATE monitoring.users
SET password_changed_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP)
WHERE password_changed_at IS NULL;

ALTER TABLE monitoring.audit_logs
    ADD COLUMN IF NOT EXISTS company_id BIGINT;

ALTER TABLE monitoring.audit_logs
    DROP CONSTRAINT IF EXISTS fk_audit_logs_company;

ALTER TABLE monitoring.audit_logs
    ADD CONSTRAINT fk_audit_logs_company
        FOREIGN KEY (company_id)
        REFERENCES monitoring.companies (id)
        ON DELETE SET NULL;

CREATE TABLE IF NOT EXISTS monitoring.user_machine_access (
    user_id BIGINT NOT NULL,
    machine_id BIGINT NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, machine_id),
    CONSTRAINT fk_user_machine_access_user
        FOREIGN KEY (user_id)
        REFERENCES monitoring.users (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_user_machine_access_machine
        FOREIGN KEY (machine_id)
        REFERENCES monitoring.machines (id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_audit_logs_company_id
    ON monitoring.audit_logs (company_id);

CREATE INDEX IF NOT EXISTS idx_user_machine_access_machine_id
    ON monitoring.user_machine_access (machine_id);
