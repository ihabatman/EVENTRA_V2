CREATE TABLE visitor_windows (
    event_id BIGINT PRIMARY KEY,
    code VARCHAR(43) CHARACTER SET ascii COLLATE ascii_bin UNIQUE,
    opens_at DATETIME(6) NOT NULL,
    closes_at DATETIME(6) NOT NULL,
    CHECK (opens_at < closes_at),
    FOREIGN KEY (event_id) REFERENCES events(id)
);

CREATE TABLE visitor_submissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    submitted_on DATE NOT NULL,
    INDEX (event_id, submitted_on),
    FOREIGN KEY (event_id) REFERENCES visitor_windows(event_id)
);

CREATE TABLE visitor_daily (
    event_id BIGINT NOT NULL,
    submitted_on DATE NOT NULL,
    submissions BIGINT NOT NULL,
    PRIMARY KEY (event_id, submitted_on),
    FOREIGN KEY (event_id) REFERENCES visitor_windows(event_id)
);
