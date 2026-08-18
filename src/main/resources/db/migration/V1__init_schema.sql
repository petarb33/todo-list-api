CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE tasks (
    id SERIAL PRIMARY KEY,
    title VARCHAR (100) NOT NULL,
    description VARCHAR (255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    user_id BIGINT UNSIGNED,
    CONSTRAINT fk_User
    FOREIGN KEY (user_id)
    REFERENCES users(id)
);