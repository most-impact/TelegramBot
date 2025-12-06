-- liquibase formatted sql

-- changeset user:1
CREATE TABLE notification_task (
    id SERIAL PRIMARY KEY,
    chat_id BIGINT NOT NULL,
    message TEXT NOT NULL,
    notification_date_time TIMESTAMP NOT NULL
);

-- changeset user:2
ALTER TABLE notification_task ALTER COLUMN id TYPE BIGINT;
