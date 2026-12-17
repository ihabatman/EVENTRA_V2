CREATE TABLE accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    can_create BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    venue VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    archived BOOLEAN NOT NULL DEFAULT FALSE,
    CHECK (start_date <= end_date)
);

CREATE TABLE departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    UNIQUE (event_id, id),
    UNIQUE (event_id, name),
    FOREIGN KEY (event_id) REFERENCES events(id)
);

CREATE TABLE appointments (
    event_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    department_id BIGINT,
    role ENUM('DIRECTOR','HICOM','LEADER','MEMBER') NOT NULL,
    scope_id BIGINT GENERATED ALWAYS AS (COALESCE(department_id, 0)) STORED,
    UNIQUE (event_id, account_id, scope_id),
    FOREIGN KEY (event_id) REFERENCES events(id),
    FOREIGN KEY (account_id) REFERENCES accounts(id),
    FOREIGN KEY (event_id, department_id) REFERENCES departments(event_id, id),
    CHECK ((department_id IS NULL) = (role IN ('DIRECTOR','HICOM')))
);
