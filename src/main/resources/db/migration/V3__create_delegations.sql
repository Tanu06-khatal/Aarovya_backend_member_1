
-- 10. Delegations Table

CREATE TABLE delegations (

    delegation_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    patient_id BIGINT NOT NULL,
    delegate_id BIGINT NOT NULL,

    permissions JSONB NOT NULL,

    valid_from TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMPTZ NOT NULL,

    revoked_at TIMESTAMPTZ,

    created_by BIGINT NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    CONSTRAINT fk_delegation_patient
        FOREIGN KEY (patient_id)
        REFERENCES "patientProfiles"(patient_id),

    CONSTRAINT fk_delegation_delegate
        FOREIGN KEY (delegate_id)
        REFERENCES users(user_id),

    CONSTRAINT fk_delegation_creator
        FOREIGN KEY (created_by)
        REFERENCES users(user_id),

    CONSTRAINT chk_delegation_status
        CHECK (status IN (
            'ACTIVE',
            'EXPIRED',
            'REVOKED'
        )),

    CONSTRAINT chk_delegation_expiry
        CHECK (expires_at > valid_from),

    CONSTRAINT chk_delegation_permissions
        CHECK (
            CASE
                WHEN jsonb_typeof(permissions) = 'array'
                THEN jsonb_array_length(permissions) > 0
                ELSE FALSE
            END
        ),

    CONSTRAINT chk_delegation_revocation
        CHECK (
            (status = 'REVOKED' AND revoked_at IS NOT NULL)
            OR
            (status <> 'REVOKED' AND revoked_at IS NULL)
        )
);

CREATE INDEX idx_delegation_patient
ON delegations(patient_id);

CREATE INDEX idx_delegation_delegate
ON delegations(delegate_id, status);

CREATE INDEX idx_delegation_expiry
ON delegations(expires_at);

CREATE INDEX idx_delegation_creator
ON delegations(created_by);
