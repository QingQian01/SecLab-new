-- MySQL client, repository root. Only for a NEW local database (includes demo data).
-- CREATE DATABASE intentionally stops a batch import if userservice already exists.
CREATE DATABASE userservice CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE userservice;
-- teaching_class_course references course, and course references user.
-- Only defer checks for this connection during the first file.
SET @previous_fk_checks = @@SESSION.foreign_key_checks;
SET SESSION foreign_key_checks = 0;
SOURCE database/sql/user-service-local-init.sql
SET SESSION foreign_key_checks = @previous_fk_checks;
SOURCE database/sql/experiment-module-service-local-init.sql
SOURCE shujuku/userservice_profile_compat.sql
SELECT COUNT(*) AS orphan_course_links FROM teaching_class_course t
LEFT JOIN course c ON c.id = t.course_id WHERE c.id IS NULL;
