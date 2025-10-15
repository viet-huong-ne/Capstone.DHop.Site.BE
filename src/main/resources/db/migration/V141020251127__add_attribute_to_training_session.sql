-- Add new columns for check-in tracking
ALTER TABLE training_session
ADD COLUMN customer_checked BOOLEAN DEFAULT FALSE,
ADD COLUMN choreographer_checked BOOLEAN DEFAULT FALSE;
