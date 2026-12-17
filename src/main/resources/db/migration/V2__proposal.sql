CREATE TABLE proposals (
    event_id BIGINT PRIMARY KEY,
    director_id BIGINT NOT NULL,
    request_key CHAR(36) NOT NULL,
    digest BINARY(32) NOT NULL,
    content MEDIUMBLOB NOT NULL,
    UNIQUE (director_id, request_key),
    FOREIGN KEY (event_id) REFERENCES events(id),
    FOREIGN KEY (director_id) REFERENCES accounts(id)
);
