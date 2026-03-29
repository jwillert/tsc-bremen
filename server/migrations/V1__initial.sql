CREATE TABLE IF NOT EXISTS filling_station (
    id VARCHAR(36) PRIMARY KEY,
    foyer_tank_count INTEGER NOT NULL DEFAULT 0,
    compressor_room_tank_count INTEGER NOT NULL DEFAULT 0,
    compressor_tank_count INTEGER NOT NULL DEFAULT 0,
    storage_tank_pressure INTEGER NOT NULL DEFAULT 0
);

INSERT INTO filling_station (id, foyer_tank_count, compressor_room_tank_count, compressor_tank_count, storage_tank_pressure)
VALUES ('default', 0, 0, 0, 0)
ON CONFLICT (id) DO NOTHING;
