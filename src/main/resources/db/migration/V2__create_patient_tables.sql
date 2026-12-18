
-- 6. Patient Profiles Table

CREATE TABLE "patientProfiles" (

    patient_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    user_id BIGINT UNIQUE,

    full_name VARCHAR(150) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(30),
    blood_group VARCHAR(10),
    address TEXT,

    preferred_language VARCHAR(10) NOT NULL DEFAULT 'en',

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    version INTEGER NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_patient_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),

    CONSTRAINT chk_patient_language
        CHECK (preferred_language IN ('en', 'hi', 'mr')),

    CONSTRAINT chk_patient_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),

    CONSTRAINT chk_patient_blood_group
        CHECK (blood_group IN (
            'A+', 'A-', 'B+', 'B-',
            'AB+', 'AB-', 'O+', 'O-'
        )),

    CONSTRAINT chk_patient_version
        CHECK (version >= 0)
);


-- 7. Patient History Table

CREATE TABLE "patientHistory" (

    history_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    patient_id BIGINT NOT NULL,
    previous_history_id BIGINT,

    history_type VARCHAR(30) NOT NULL,

    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,

    event_date DATE,

    created_by BIGINT NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_history_patient
        FOREIGN KEY (patient_id)
        REFERENCES "patientProfiles"(patient_id),

    CONSTRAINT fk_history_creator
        FOREIGN KEY (created_by)
        REFERENCES users(user_id),

    CONSTRAINT uq_history_patient
        UNIQUE (history_id, patient_id),

    CONSTRAINT fk_previous_history
        FOREIGN KEY (previous_history_id, patient_id)
        REFERENCES "patientHistory"(history_id, patient_id)
);

CREATE INDEX idx_history_patient_date
ON "patientHistory"(patient_id, event_date);

CREATE INDEX idx_history_previous
ON "patientHistory"(previous_history_id);

CREATE INDEX idx_history_creator
ON "patientHistory"(created_by);


-- 8. Patient Relationships Table

CREATE TABLE "patientRelationships" (

    relationship_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    patient_id BIGINT NOT NULL,
    guardian_id BIGINT NOT NULL,

    relationship_type VARCHAR(30) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    verified_by BIGINT,
    verified_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_relationship_patient
        FOREIGN KEY (patient_id)
        REFERENCES "patientProfiles"(patient_id),

    CONSTRAINT fk_relationship_guardian
        FOREIGN KEY (guardian_id)
        REFERENCES users(user_id),

    CONSTRAINT fk_relationship_verifier
        FOREIGN KEY (verified_by)
        REFERENCES users(user_id),

    CONSTRAINT uq_patient_guardian
        UNIQUE (patient_id, guardian_id),

    CONSTRAINT chk_relationship_status
        CHECK (status IN (
            'PENDING',
            'VERIFIED',
            'REJECTED',
            'REVOKED'
        )),

    CONSTRAINT chk_relationship_verification
        CHECK (
            status <> 'VERIFIED'
            OR (
                verified_by IS NOT NULL
                AND verified_at IS NOT NULL
                AND verified_by <> guardian_id
            )
        )
);

CREATE INDEX idx_relationship_guardian
ON "patientRelationships"(guardian_id);

CREATE INDEX idx_relationship_verifier
ON "patientRelationships"(verified_by);


-- 9. Emergency Contacts Table

CREATE TABLE "emergencyContacts" (

    contact_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    patient_id BIGINT NOT NULL,

    contact_name VARCHAR(150) NOT NULL,
    relationship VARCHAR(50) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,

    priority INTEGER NOT NULL DEFAULT 1,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_contact_patient
        FOREIGN KEY (patient_id)
        REFERENCES "patientProfiles"(patient_id),

    CONSTRAINT chk_contact_priority
        CHECK (priority > 0)
);

CREATE INDEX idx_contacts_patient
ON "emergencyContacts"(patient_id);
