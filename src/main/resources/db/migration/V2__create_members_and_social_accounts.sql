CREATE TABLE members
(
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_members PRIMARY KEY (id)
);

CREATE TABLE social_accounts
(
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    member_id        BIGINT UNSIGNED NOT NULL,
    provider         VARCHAR(20)     NOT NULL,
    provider_user_id VARCHAR(255) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    created_at       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_social_accounts PRIMARY KEY (id),
    CONSTRAINT uk_social_accounts_provider_user_id
        UNIQUE (provider, provider_user_id),
    CONSTRAINT uk_social_accounts_member_provider
        UNIQUE (member_id, provider),
    CONSTRAINT chk_social_accounts_provider
        CHECK (provider IN ('KAKAO', 'GOOGLE', 'APPLE')),
    CONSTRAINT fk_social_accounts_member
        FOREIGN KEY (member_id) REFERENCES members (id)
            ON DELETE CASCADE
);
