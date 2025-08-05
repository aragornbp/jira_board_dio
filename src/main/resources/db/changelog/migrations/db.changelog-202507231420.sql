--liquibase formatted sql
--changeset bruno:202507231420
--comment: boards table create

CREATE TABLE BOARDS(
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

--rollback DROP TABLE BOARDS