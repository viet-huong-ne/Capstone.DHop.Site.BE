ALTER TABLE subscription_permission
    ADD COLUMN IF NOT EXISTS value INT;
ALTER TABLE user_subscription
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN;