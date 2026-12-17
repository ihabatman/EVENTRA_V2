-- V1 already enforces unique department names and one role per account per scope.
CREATE UNIQUE INDEX department_leader ON appointments
    ((CASE WHEN role='LEADER' THEN department_id ELSE NULL END));
