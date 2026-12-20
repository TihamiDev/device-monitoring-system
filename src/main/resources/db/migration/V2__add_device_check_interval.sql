ALTER TABLE devices
ADD COLUMN check_interval_seconds INTEGER NOT NULL DEFAULT 3600;

ALTER TABLE devices
ADD CONSTRAINT chk_device_check_interval
CHECK (check_interval_seconds > 0);