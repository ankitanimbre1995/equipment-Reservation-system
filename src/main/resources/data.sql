INSERT INTO users (username, mail_id, password, role, enabled, created_at)
VALUES
    (
        'defaultUser',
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
        'managerUser',
        'manager@example.com',
        '$2a$10$REPLACE_WITH_USER_BCRYPT_HASH',
        'MANAGER',
        TRUE,
        CURRENT_TIMESTAMP
    )
    ON DUPLICATE KEY UPDATE mail_id = mail_id;

INSERT INTO equipment_pools (
    created_at,
    description,
    name,
    status
)
VALUES
    (
                CURRENT_TIMESTAMP,
                'Pool of standard construction hammers',
                'Hammers',
                'ACTIVE'
    ),
    (
                CURRENT_TIMESTAMP,
                'Pool of cordless electric drills',
                'Drills',
                'ACTIVE'
    )
    ON DUPLICATE KEY UPDATE
                         name = VALUES(name);

INSERT INTO equipment_instances (
    name,
    status,
    pool_id
)
VALUES
('hammer1', 'ACTIVE', 1),
('hammer2', 'ACTIVE', 1),
('drill1', 'ACTIVE', 2),
('drill2', 'ACTIVE', 2)

    ON DUPLICATE KEY UPDATE
                         name = VALUES(name);