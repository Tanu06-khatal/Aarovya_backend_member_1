
-- 1. Users Table

CREATE TABLE users (

    user_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    email_verified BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_user_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED')),

    CONSTRAINT chk_email_normalized
        CHECK (email = LOWER(TRIM(email)))
);

CREATE UNIQUE INDEX uq_users_email
ON users (LOWER(email));


-- 2. Roles Table

CREATE TABLE roles (

    role_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    role_name VARCHAR(30) NOT NULL UNIQUE,
    description TEXT NOT NULL,

    CONSTRAINT chk_role_name
        CHECK (role_name IN ('PATIENT', 'DOCTOR', 'LAB', 'ADMIN'))
);


-- 3. User Roles Table

CREATE TABLE "userRoles" (

    user_role_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,

    assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_user_role_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),

    CONSTRAINT fk_user_role_role
        FOREIGN KEY (role_id) REFERENCES roles(role_id),

    CONSTRAINT uq_user_role
        UNIQUE (user_id, role_id)
);

CREATE INDEX idx_user_roles_role
ON "userRoles"(role_id);


-- 4. Authentication Sessions Table

CREATE TABLE "authSessions" (

    session_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    user_id BIGINT NOT NULL,

    token_hash VARCHAR(255) NOT NULL UNIQUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,

    CONSTRAINT fk_session_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),

    CONSTRAINT chk_session_expiry
        CHECK (expires_at > created_at)
);

CREATE INDEX idx_sessions_user
ON "authSessions"(user_id);

CREATE INDEX idx_sessions_expiry
ON "authSessions"(expires_at);


-- 5. Authentication Factors Table

CREATE TABLE "authFactors" (

    factor_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    user_id BIGINT NOT NULL,

    factor_type VARCHAR(30) NOT NULL,

    secret_encrypted TEXT,
    challenge_hash TEXT,

    expires_at TIMESTAMPTZ,
    verified_at TIMESTAMPTZ,

    attempt_count INTEGER NOT NULL DEFAULT 0,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_factor_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),

    CONSTRAINT chk_factor_type
        CHECK (factor_type IN (
            'EMAIL_VERIFICATION',
            'PASSWORD_RESET',
            'TOTP_ENROLLMENT',
            'TOTP_LOGIN'
        )),

    CONSTRAINT chk_factor_status
        CHECK (status IN (
            'PENDING',
            'VERIFIED',
            'EXPIRED',
            'REVOKED'
        )),

    CONSTRAINT chk_factor_attempts
        CHECK (attempt_count >= 0),

    CONSTRAINT chk_factor_expiry
        CHECK (expires_at IS NULL OR expires_at > created_at)
);

CREATE INDEX idx_factors_user_type
ON "authFactors"(user_id, factor_type, status);


-- Insert Application Roles

INSERT INTO roles (role_name, description)
VALUES
    ('PATIENT', 'Patient account'),
    ('DOCTOR', 'Verified doctor account'),
    ('LAB', 'Verified laboratory account'),
    ('ADMIN', 'Administrator account');
