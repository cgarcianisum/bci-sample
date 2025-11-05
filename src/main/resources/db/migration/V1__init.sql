-- Flyway Migration: Initialize User and Phone tables (simple version)

-- Users table
CREATE TABLE IF NOT EXISTS users
(
    id CHAR
(
    36
) NOT NULL,
    name VARCHAR
(
    120
) NOT NULL,
    email VARCHAR
(
    190
) NOT NULL,
    password VARCHAR
(
    120
) NOT NULL,
    token VARCHAR
(
    512
) NULL,
    is_active TINYINT
(
    1
) NOT NULL DEFAULT 1,
    created_at DATETIME
(
    6
) NOT NULL DEFAULT CURRENT_TIMESTAMP
(
    6
),
    modified_at DATETIME
(
    6
) NULL DEFAULT CURRENT_TIMESTAMP
(
    6
) ON UPDATE CURRENT_TIMESTAMP
(
    6
),
    last_login DATETIME
(
    6
) NULL DEFAULT CURRENT_TIMESTAMP
(
    6
),
    CONSTRAINT pk_users PRIMARY KEY
(
    id
),
    CONSTRAINT uq_users_email UNIQUE
(
    email
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci;

-- Phones table
CREATE TABLE IF NOT EXISTS phones
(
    id
    BIGINT
    NOT
    NULL
    AUTO_INCREMENT,
    user_id
    CHAR
(
    36
) NOT NULL,
    number VARCHAR
(
    20
) NOT NULL,
    citycode VARCHAR
(
    10
) NOT NULL,
    contrycode VARCHAR
(
    10
) NOT NULL,
    CONSTRAINT pk_phones PRIMARY KEY
(
    id
),
    CONSTRAINT fk_phones_user FOREIGN KEY
(
    user_id
)
    REFERENCES users
(
    id
) ON DELETE CASCADE
  ON UPDATE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci;
