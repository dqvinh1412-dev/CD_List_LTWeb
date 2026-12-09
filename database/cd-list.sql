CREATE TABLE IF NOT EXISTS product (
    code VARCHAR(10) PRIMARY KEY,
    description VARCHAR(150) NOT NULL,
    price NUMERIC(8, 2) NOT NULL,
    displayorder INTEGER NOT NULL
);

INSERT INTO product (code, description, price, displayorder) VALUES
    ('8601', '86 (the band) - True Life Songs and Pictures', 14.95, 1),
    ('pf01', 'Paddlefoot - The first CD', 12.95, 2),
    ('pf02', 'Paddlefoot - The second CD', 14.95, 3),
    ('jr01', 'Joe Rut - Genuine Wood Grained Finish', 14.95, 4)
ON CONFLICT (code) DO NOTHING;
