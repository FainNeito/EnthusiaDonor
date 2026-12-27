-- Review and provision separately; never executed automatically by this work-in-progress.
CREATE TABLE enthusiadonors_glorious_control (
    source_id VARCHAR(64) PRIMARY KEY,
    activated_at BIGINT NOT NULL,
    timezone VARCHAR(80) NOT NULL
) ENGINE=InnoDB;
-- The publisher needs SELECT only here. Each row requires a separate reviewer signature outside SQL.
CREATE TABLE enthusiadonors_glorious_accounts (
    source_id VARCHAR(64) NOT NULL,
    store_uuid CHAR(36) NOT NULL,
    minecraft_uuid CHAR(36) NOT NULL,
    reviewer_uuid CHAR(36) NOT NULL,
    evidence_digest CHAR(64) NOT NULL,
    PRIMARY KEY (source_id, store_uuid),
    UNIQUE (source_id, minecraft_uuid)
) ENGINE=InnoDB;
CREATE TABLE enthusiadonors_glorious_awards (
    source_id VARCHAR(64) NOT NULL,
    month_key CHAR(7) NOT NULL,
    store_uuid CHAR(36),
    winner_uuid CHAR(36),
    state VARCHAR(16) NOT NULL,
    PRIMARY KEY (source_id, month_key)
) ENGINE=InnoDB;
CREATE TABLE enthusiadonors_glorious_recoveries (
    source_id VARCHAR(64) NOT NULL,
    month_key CHAR(7) NOT NULL,
    winner_uuid CHAR(36) NOT NULL,
    reviewer_uuid CHAR(36) NOT NULL,
    evidence_digest CHAR(64) NOT NULL,
    resolved_at BIGINT NOT NULL,
    PRIMARY KEY (source_id, month_key)
) ENGINE=InnoDB;
