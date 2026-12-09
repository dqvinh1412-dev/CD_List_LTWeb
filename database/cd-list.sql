CREATE DATABASE IF NOT EXISTS cd_list CHARACTER SET utf8mb4;
USE cd_list;

CREATE TABLE IF NOT EXISTS Product (
    Code VARCHAR(10) PRIMARY KEY,
    Description VARCHAR(150) NOT NULL,
    Price DECIMAL(8, 2) NOT NULL,
    DisplayOrder INT NOT NULL
);

INSERT IGNORE INTO Product (Code, Description, Price, DisplayOrder) VALUES
    ('8601', '86 (the band) - True Life Songs and Pictures', 14.95, 1),
    ('pf01', 'Paddlefoot - The first CD', 12.95, 2),
    ('pf02', 'Paddlefoot - The second CD', 14.95, 3),
    ('jr01', 'Joe Rut - Genuine Wood Grained Finish', 14.95, 4);
