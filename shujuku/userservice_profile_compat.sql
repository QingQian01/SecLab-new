-- Existing Kotlin ProfileService stores its own events and snapshots in userservice.
-- Keep these separate from the Python agent's seclab_profile tables.
-- user_id references user.user_id logically. Preserve nullable legacy fields.
USE userservice;
CREATE TABLE IF NOT EXISTS learning_event (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT, event_type VARCHAR(255), course_id BIGINT, module_id BIGINT,
  lab_id BIGINT, question_id BIGINT, success BIT(1), score INT, duration_seconds INT,
  command TEXT, error_message TEXT, ai_message TEXT, metadata JSON,
  occurred_at DATETIME(6), created_at DATETIME(6),
  PRIMARY KEY (id),
  KEY idx_event_user_time (user_id, occurred_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS student_profile_snapshot (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT, overall_score DOUBLE, knowledge_mastery DOUBLE,
  troubleshooting DOUBLE, exploration DOUBLE, ai_collaboration DOUBLE, engagement DOUBLE,
  badges JSON, weaknesses JSON, recommendations JSON, summary TEXT, evidence JSON,
  updated_at DATETIME(6), created_at DATETIME(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_snapshot_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
