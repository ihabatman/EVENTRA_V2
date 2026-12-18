CREATE TABLE reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    department_id BIGINT,
    scope_id BIGINT GENERATED ALWAYS AS (COALESCE(department_id,0)) STORED,
    author_id BIGINT NOT NULL,
    duties TEXT NOT NULL,
    achievements TEXT NOT NULL,
    challenges TEXT NOT NULL,
    recommendations TEXT NOT NULL,
    evidence JSON NOT NULL,
    attachment MEDIUMBLOB,
    version BIGINT NOT NULL DEFAULT 1,
    UNIQUE (event_id,scope_id),
    FOREIGN KEY (event_id) REFERENCES events(id),
    FOREIGN KEY (event_id,department_id) REFERENCES departments(event_id,id),
    FOREIGN KEY (author_id) REFERENCES accounts(id)
);
