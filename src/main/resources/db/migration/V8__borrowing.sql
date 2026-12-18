CREATE TABLE borrowing_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    department_id BIGINT NOT NULL,
    requester BIGINT NOT NULL,
    purpose TEXT NOT NULL,
    remarks TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
    decided_by BIGINT,
    explanation TEXT,
    over_capacity BOOLEAN NOT NULL DEFAULT FALSE,
    CHECK (start_date <= end_date),
    CHECK (decided_by <> requester),
    FOREIGN KEY (event_id,department_id) REFERENCES departments(event_id,id),
    FOREIGN KEY (requester) REFERENCES accounts(id),
    FOREIGN KEY (decided_by) REFERENCES accounts(id)
);

CREATE TABLE borrowing_lines (
    request_id BIGINT NOT NULL,
    type_id BIGINT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (request_id,type_id),
    FOREIGN KEY (request_id) REFERENCES borrowing_requests(id),
    FOREIGN KEY (type_id) REFERENCES equipment_types(id)
);
