-- Usuários da plataforma (CLIENT, PROVIDER ou ADMIN). Papel único por usuário.
CREATE TABLE users (
    id             BIGSERIAL     PRIMARY KEY,
    full_name      VARCHAR(100)  NOT NULL,
    email          VARCHAR(255)  NOT NULL,
    password_hash  VARCHAR(255)  NOT NULL,
    role           VARCHAR(20)   NOT NULL DEFAULT 'CLIENT',
    phone          VARCHAR(20),
    bio            TEXT,
    avatar_url     VARCHAR(500),
    is_active      BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP     NOT NULL DEFAULT NOW(),

    CONSTRAINT uk_users_email      UNIQUE (email),
    CONSTRAINT chk_users_email_low CHECK (email = LOWER(email)),
    CONSTRAINT chk_users_role      CHECK (role IN ('ADMIN', 'PROVIDER', 'CLIENT'))
);
