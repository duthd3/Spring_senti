CREATE TABLE trade_records
(
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id         BIGINT UNSIGNED NOT NULL,
    recorded_at     DATETIME(6)     NOT NULL,
    trade_type      VARCHAR(10)     NOT NULL,
    symbol          VARCHAR(30)     NOT NULL,
    company_name    VARCHAR(150)    NOT NULL,
    quantity        DECIMAL(24, 8)  NULL,
    price           DECIMAL(24, 8)  NULL,
    currency_code   CHAR(3)         NOT NULL DEFAULT 'USD',
    emotion         VARCHAR(20)     NOT NULL,
    confidence      TINYINT UNSIGNED NOT NULL,
    reason          VARCHAR(300)    NOT NULL,
    is_bookmarked   BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at      DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at      DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                                               ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_trade_records PRIMARY KEY (id),
    CONSTRAINT chk_trade_records_trade_type
        CHECK (trade_type IN ('BUY', 'SELL')),
    CONSTRAINT chk_trade_records_emotion
        CHECK (
            emotion IN (
                'CALM',
                'HOPEFUL',
                'CONVINCED',
                'ANXIOUS',
                'EXCITED',
                'REVENGEFUL'
            )
        ),
    CONSTRAINT chk_trade_records_confidence
        CHECK (confidence BETWEEN 1 AND 5),
    CONSTRAINT chk_trade_records_quantity
        CHECK (quantity IS NULL OR quantity > 0),
    CONSTRAINT chk_trade_records_price
        CHECK (price IS NULL OR price > 0),

    INDEX idx_trade_records_user_recorded_at (user_id, recorded_at)
);
