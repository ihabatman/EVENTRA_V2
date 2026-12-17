CREATE TABLE tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    deadline DATE NOT NULL,
    priority ENUM('Low','Medium','High') NOT NULL,
    pic BIGINT NOT NULL,
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (pic) REFERENCES accounts(id)
);

CREATE TABLE task_supporters (
    task_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    PRIMARY KEY (task_id, account_id),
    FOREIGN KEY (task_id) REFERENCES tasks(id),
    FOREIGN KEY (account_id) REFERENCES accounts(id)
);

CREATE TABLE task_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    item_order INT NOT NULL,
    label VARCHAR(255) NOT NULL,
    UNIQUE (task_id, item_order),
    FOREIGN KEY (task_id) REFERENCES tasks(id)
);

CREATE TABLE task_changes (
    sequence_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    actor_id BIGINT NOT NULL,
    changed_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    details TEXT NOT NULL,
    INDEX (task_id, sequence_id),
    FOREIGN KEY (task_id) REFERENCES tasks(id),
    FOREIGN KEY (actor_id) REFERENCES accounts(id)
);
