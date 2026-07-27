CREATE TABLE oauth_login_states
(
    state_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    provider   VARCHAR(20)     NOT NULL,
    expires_at DATETIME(6)     NOT NULL,
    created_at DATETIME(6)     NOT NULL,

    CONSTRAINT pk_oauth_login_states PRIMARY KEY (state_hash),
    CONSTRAINT chk_oauth_login_states_provider
        CHECK (provider IN ('KAKAO', 'GOOGLE', 'APPLE')),

    INDEX idx_oauth_login_states_expires_at (expires_at)
);

CREATE TABLE login_tickets
(
    code_hash  CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    member_id  BIGINT UNSIGNED NOT NULL,
    expires_at DATETIME(6)     NOT NULL,
    created_at DATETIME(6)     NOT NULL,

    CONSTRAINT pk_login_tickets PRIMARY KEY (code_hash),
    CONSTRAINT fk_login_tickets_member
        FOREIGN KEY (member_id) REFERENCES members (id)
            ON DELETE CASCADE,

    INDEX idx_login_tickets_expires_at (expires_at)
);

CREATE TABLE refresh_tokens
(
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    member_id  BIGINT UNSIGNED NOT NULL,
    token_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    expires_at DATETIME(6)     NOT NULL,
    revoked_at DATETIME(6)     NULL,
    created_at DATETIME(6)     NOT NULL,

    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id),
    CONSTRAINT uk_refresh_tokens_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_refresh_tokens_member
        FOREIGN KEY (member_id) REFERENCES members (id)
            ON DELETE CASCADE,

    INDEX idx_refresh_tokens_member_revoked_at (member_id, revoked_at),
    INDEX idx_refresh_tokens_expires_at (expires_at)
);
