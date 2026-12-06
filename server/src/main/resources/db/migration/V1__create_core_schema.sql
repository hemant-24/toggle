-- Projects: an application that uses Toggle (e.g. "Shopping App")
CREATE TABLE project (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    key         VARCHAR(64)  NOT NULL UNIQUE,
    name        VARCHAR(100) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Environments: stages of a project (dev, staging, prod), each with its own API key
CREATE TABLE environment (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id  UUID         NOT NULL REFERENCES project (id) ON DELETE CASCADE,
    key         VARCHAR(64)  NOT NULL,
    name        VARCHAR(100) NOT NULL,
    api_key     VARCHAR(64)  NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (project_id, key)
);

-- Flags: the definition, shared across all environments
CREATE TABLE flag (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id  UUID         NOT NULL REFERENCES project (id) ON DELETE CASCADE,
    key         VARCHAR(64)  NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (project_id, key)
);

-- Flag configs: the state of one flag in one environment
CREATE TABLE flag_config (
    id                 UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    flag_id            UUID        NOT NULL REFERENCES flag (id) ON DELETE CASCADE,
    environment_id     UUID        NOT NULL REFERENCES environment (id) ON DELETE CASCADE,
    enabled            BOOLEAN     NOT NULL DEFAULT FALSE,
    rollout_percentage SMALLINT    NOT NULL DEFAULT 100
                       CHECK (rollout_percentage BETWEEN 0 AND 100),
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (flag_id, environment_id)
);

CREATE INDEX idx_flag_config_environment ON flag_config (environment_id);

-- Targeting rules: evaluated in priority order; the first match decides the result
CREATE TABLE targeting_rule (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    flag_config_id  UUID        NOT NULL REFERENCES flag_config (id) ON DELETE CASCADE,
    priority        INT         NOT NULL,
    attribute       VARCHAR(64) NOT NULL,
    operator        VARCHAR(32) NOT NULL
                    CHECK (operator IN ('EQUALS', 'IN', 'NOT_IN', 'STARTS_WITH', 'ENDS_WITH', 'CONTAINS')),
    rule_values     TEXT[]      NOT NULL,
    serve           BOOLEAN     NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (flag_config_id, priority)
);