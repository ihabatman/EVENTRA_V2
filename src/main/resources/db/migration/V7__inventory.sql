ALTER TABLE accounts ADD COLUMN is_src BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE equipment_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    category VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(200) NOT NULL,
    total INT NOT NULL,
    damaged INT NOT NULL,
    image MEDIUMBLOB NOT NULL,
    media_type ENUM('image/png','image/jpeg') NOT NULL,
    code CHAR(36) NOT NULL UNIQUE,
    CHECK (damaged >= 0 AND damaged <= total)
);
