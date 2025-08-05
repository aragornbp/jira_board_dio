--liquibase formatted sql
--changeset bruno:202507231604
--comment: blocks table create

CREATE TABLE BLOCKS(
    id BIGSERIAL PRIMARY KEY,
    block_reason VARCHAR(255) NOT NULL,
    blocked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    unblock_reason VARCHAR(255) NOT NULL,
    unblocked_at TIMESTAMP,
    card_id BIGINT NOT NULL,
    CONSTRAINT cards_blocks_fk FOREIGN KEY (card_id) REFERENCES CARDS(id) ON DELETE CASCADE
);

--rollback DROP TABLE BLOCKS