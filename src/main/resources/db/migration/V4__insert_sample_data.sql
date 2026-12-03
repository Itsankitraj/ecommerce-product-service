-- Insert sample categories
INSERT INTO categories (name, description, slug) VALUES
('Electronics', 'Electronic devices and gadgets', 'electronics'),
('Clothing', 'Apparel and fashion items', 'clothing'),
('Books', 'Books and educational materials', 'books'),
('Home & Garden', 'Home improvement and garden supplies', 'home-garden'),
('Sports', 'Sports equipment and accessories', 'sports');

-- Insert sample products
INSERT INTO products (name, description, price, category_id, sku, stock_quantity, image_url, active) VALUES
('Wireless Bluetooth Headphones', 'High-quality wireless headphones with noise cancellation', 79.99, 1, 'ELEC-WBH-001', 150, 'https://example.com/images/headphones.jpg', TRUE),
('Smartphone Case', 'Durable protective smartphone case', 19.99, 1, 'ELEC-SC-002', 500, 'https://example.com/images/phone-case.jpg', TRUE),
('USB-C Charging Cable', 'Fast charging USB-C cable, 6ft', 12.99, 1, 'ELEC-USB-003', 1000, 'https://example.com/images/usb-cable.jpg', TRUE),
('Cotton T-Shirt', 'Premium cotton crew neck t-shirt', 24.99, 2, 'CLTH-TS-001', 300, 'https://example.com/images/tshirt.jpg', TRUE),
('Denim Jeans', 'Classic fit denim jeans', 49.99, 2, 'CLTH-DJ-002', 200, 'https://example.com/images/jeans.jpg', TRUE),
('Running Sneakers', 'Lightweight running shoes with cushioned sole', 89.99, 2, 'CLTH-RS-003', 100, 'https://example.com/images/sneakers.jpg', TRUE),
('Java Programming Guide', 'Comprehensive guide to Java programming', 39.99, 3, 'BOOK-JP-001', 75, 'https://example.com/images/java-book.jpg', TRUE),
('Spring Boot in Action', 'Practical guide to building Spring Boot applications', 44.99, 3, 'BOOK-SB-002', 60, 'https://example.com/images/spring-book.jpg', TRUE),
('Garden Tool Set', 'Complete 10-piece garden tool set', 34.99, 4, 'HOME-GT-001', 80, 'https://example.com/images/garden-tools.jpg', TRUE),
('Yoga Mat', 'Non-slip premium yoga mat', 29.99, 5, 'SPRT-YM-001', 250, 'https://example.com/images/yoga-mat.jpg', TRUE);

-- Insert admin user (password: admin123 - BCrypt encoded)
INSERT INTO users (username, email, password, role) VALUES
('admin', 'admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN');
