CREATE DATABASE IF NOT EXISTS sql_gateway CHARACTER SET utf8mb4;
USE sql_gateway;

CREATE TABLE IF NOT EXISTS User (
    Email VARCHAR(254) PRIMARY KEY,
    FirstName VARCHAR(60) NOT NULL,
    LastName VARCHAR(60) NOT NULL
);

INSERT IGNORE INTO User (Email, FirstName, LastName) VALUES
    ('an@example.com', 'An', 'Nguyen'),
    ('linh@example.com', 'Linh', 'Tran');
