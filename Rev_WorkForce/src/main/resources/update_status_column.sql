-- Fix for "Data truncated for column 'status'" error
-- The current status column likely doesn't support 'REVOKED' or 'CANCELLED' (probably an ENUM or short VARCHAR).
-- We will change it to VARCHAR(50) to allow all status values.

ALTER TABLE leave_requests MODIFY COLUMN status VARCHAR(50) DEFAULT 'PENDING';
