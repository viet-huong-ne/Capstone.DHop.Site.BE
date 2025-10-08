ALTER TABLE payment
    ADD COLUMN status_id BIGINT NOT NULL,
    ADD COLUMN user_id BIGINT NOT NULL;

CREATE INDEX idx_payment_order_code ON payment (order_code);
CREATE INDEX idx_payment_user_id ON payment (user_id);
CREATE INDEX idx_payment_status_id ON payment (status_id);

ALTER TABLE payment
    ADD CONSTRAINT fk_payment_status
        FOREIGN KEY (status_id) REFERENCES status (id),
    ADD CONSTRAINT fk_payment_user
        FOREIGN KEY (user_id) REFERENCES users(id);


ALTER TABLE dancer
    ADD COLUMN business_license VARCHAR(255) NOT NULL;