CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    slug VARCHAR(120) NOT NULL UNIQUE
);

CREATE INDEX idx_categories_slug ON categories(slug);
