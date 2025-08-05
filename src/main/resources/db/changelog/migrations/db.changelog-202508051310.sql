--liquibase formatted sql
--changeset bruno:202508051310
--comment: set unblock reason nullable

ALTER TABLE public.blocks ALTER COLUMN unblock_reason DROP NOT NULL;

--rollback ALTER TABLE public.blocks ALTER COLUMN unblock_reason NOT NULL;