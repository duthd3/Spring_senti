ALTER TABLE members
    ADD COLUMN provider VARCHAR(20) NULL AFTER id,
    ADD COLUMN provider_user_id VARCHAR(255)
        CHARACTER SET ascii COLLATE ascii_bin NULL AFTER provider;

UPDATE members AS member
    INNER JOIN (
        SELECT
            member_id,
            MAX(provider) AS provider,
            MAX(provider_user_id) AS provider_user_id
        FROM social_accounts
        GROUP BY member_id
        HAVING COUNT(*) = 1
    ) AS social_account
        ON social_account.member_id = member.id
SET
    member.provider = social_account.provider,
    member.provider_user_id = social_account.provider_user_id;

ALTER TABLE members
    MODIFY COLUMN provider VARCHAR(20) NOT NULL,
    MODIFY COLUMN provider_user_id VARCHAR(255)
        CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    ADD CONSTRAINT uk_members_provider_user_id
        UNIQUE (provider, provider_user_id),
    ADD CONSTRAINT chk_members_provider
        CHECK (provider IN ('KAKAO', 'GOOGLE', 'APPLE'));

DROP TABLE social_accounts;
