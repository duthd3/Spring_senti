ALTER TABLE members
    ADD COLUMN nickname VARCHAR(30) NOT NULL AFTER provider_user_id;
