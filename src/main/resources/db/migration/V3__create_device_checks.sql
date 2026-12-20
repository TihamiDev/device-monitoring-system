CREATE TABLE device_checks (
    id BIGSERIAL PRIMARY KEY,

    device_id BIGINT NOT NULL,

    checked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    reachable BOOLEAN NOT NULL,

    response_time_ms BIGINT,

    error_message VARCHAR(500),

    CONSTRAINT fk_device_checks_device
        FOREIGN KEY (device_id)
        REFERENCES devices(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_device_checks_device_checked_at
ON device_checks (device_id, checked_at DESC);