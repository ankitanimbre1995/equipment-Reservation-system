INSERT INTO users (username, mail_id, password, role, enabled, created_at)
VALUES
    (
        'default User',
        'user@example.com',
        '$2a$10$REPLACE_WITH_USER_BCRYPT_HASH',
        'USER',
        TRUE,
        CURRENT_TIMESTAMP
    )
    ON DUPLICATE KEY UPDATE mail_id = mail_id;

INSERT INTO users (username, mail_id, password, role, enabled, created_at)
VALUES
    (
        'manager User',
        'manager@example.com',
        '$2a$10$REPLACE_WITH_USER_BCRYPT_HASH',
        'MANAGER',
        TRUE,
        CURRENT_TIMESTAMP
    )
    ON DUPLICATE KEY UPDATE mail_id = mail_id;