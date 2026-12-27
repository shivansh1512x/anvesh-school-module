-- Run once against the shared ANVESH MySQL database if required.
-- The schools.status column already exists in the Java school entity.
-- Existing schools are treated as approved to preserve existing installations.
UPDATE schools SET status = 'APPROVED' WHERE status IS NULL;

-- New school registrations are created with PENDING_APPROVAL by the Java service.
