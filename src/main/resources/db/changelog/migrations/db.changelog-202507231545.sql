--liquibase formatted sql
--changeset bruno:202507231545
--comment: boards_columns table create

CREATE TABLE BOARDS_COLUMNS (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    "order" INT NOT NULL,
    kind VARCHAR(255) NOT NULL,
    board_id BIGINT NOT NULL,
    CONSTRAINT boards_boards_columns_fk FOREIGN KEY (board_id) REFERENCES BOARDS(id) ON DELETE CASCADE,
    CONSTRAINT unique_board_order UNIQUE (board_id, "order")
);

--rollback DROP TABLE BOARDS_COLUMNS