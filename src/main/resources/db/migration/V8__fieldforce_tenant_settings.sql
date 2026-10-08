-- How a tenant uses Field Force. This does not grant the subscription and does not delete people.
CREATE TABLE IF NOT EXISTS fieldforce_tenant_settings (
    tenant_id BIGINT PRIMARY KEY,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    promoters_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    salesmen_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    default_state_code VARCHAR(10),
    default_city_code VARCHAR(100),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
