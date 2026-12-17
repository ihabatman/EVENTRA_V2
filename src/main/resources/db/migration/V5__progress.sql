ALTER TABLE tasks ADD COLUMN status ENUM('Open','In progress','Completed') NOT NULL DEFAULT 'Open';
ALTER TABLE task_items ADD COLUMN checked BOOLEAN NOT NULL DEFAULT FALSE;
