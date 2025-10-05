-- liquibase formatted sql

-- changeset fsalyakhov:1
CREATE TABLE notification_task (
    id BIGSERIAL PRIMARY KEY,
    chatId BIGINT NOT NULL,
    message VARCHAR(100) NOT NULL,
    notificationDateTime TIMESTAMP NOT NULL
);