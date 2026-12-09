CREATE TABLE IF NOT EXISTS users (
    email VARCHAR(254) PRIMARY KEY,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL
);

INSERT INTO users (email, first_name, last_name) VALUES
    ('do.vinh@example.com', 'Vinh', 'Do'),
    ('nguyen.viet@example.com', 'Viet', 'Nguyen')
ON CONFLICT (email) DO NOTHING;
