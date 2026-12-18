
-- 11. Audit Logs Table

CREATE TABLE "auditLogs" (

    audit_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    actor_id BIGINT,
    patient_id BIGINT,

    resource_type VARCHAR(50) NOT NULL,
    resource_id BIGINT,

    action VARCHAR(50) NOT NULL,
    outcome VARCHAR(20) NOT NULL,

    reason TEXT,

    request_id VARCHAR(100) NOT NULL,

    ip_address INET,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_audit_actor
        FOREIGN KEY (actor_id)
        REFERENCES users(user_id),

    CONSTRAINT fk_audit_patient
        FOREIGN KEY (patient_id)
        REFERENCES "patientProfiles"(patient_id),

    CONSTRAINT chk_audit_outcome
        CHECK (outcome IN (
            'SUCCESS',
            'DENIED',
            'FAILURE'
        ))
);

CREATE INDEX idx_audit_actor
ON "auditLogs"(actor_id);

CREATE INDEX idx_audit_patient_date
ON "auditLogs"(patient_id, created_at);

CREATE INDEX idx_audit_resource
ON "auditLogs"(resource_type, resource_id);

CREATE INDEX idx_audit_request
ON "auditLogs"(request_id);

CREATE INDEX idx_audit_action
ON "auditLogs"(action, outcome);


-- Prevent normal updates and deletes of audit entries

CREATE FUNCTION prevent_audit_modification()
RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION 'Audit logs cannot be modified or deleted';
END;
$$ LANGUAGE plpgsql;


CREATE TRIGGER trg_protect_audit_logs
BEFORE UPDATE OR DELETE OR TRUNCATE
ON "auditLogs"
FOR EACH STATEMENT
EXECUTE FUNCTION prevent_audit_modification();
