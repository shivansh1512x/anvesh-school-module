-- Java School module owns this table. Run against the shared ANVESH MySQL database
-- after the existing `users` and `schools` tables have been created.
CREATE TABLE IF NOT EXISTS student_join_requests (
  request_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  school_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  requested_at DATETIME NOT NULL,
  reviewed_at DATETIME NULL,
  reviewed_by_user_id BIGINT NULL,
  INDEX idx_student_join_school_status (school_id, status),
  INDEX idx_student_join_user_status (user_id, status),
  CONSTRAINT fk_student_join_request_user FOREIGN KEY (user_id) REFERENCES users(user_id),
  CONSTRAINT fk_student_join_request_school FOREIGN KEY (school_id) REFERENCES schools(school_id),
  CONSTRAINT fk_student_join_request_reviewer FOREIGN KEY (reviewed_by_user_id) REFERENCES users(user_id)
) ENGINE=InnoDB;

-- `schools.school_code` is marked UNIQUE in the Java school entity. If schema
-- auto-update is disabled, add a unique index once after checking existing values.
