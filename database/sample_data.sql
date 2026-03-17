-- Online Eyewear System
-- Sample data for local development
-- Run after database/data.sql

-- Roles
INSERT INTO roles (name, description) VALUES
    ('CUSTOMER', 'Regular customer'),
    ('SALES_STAFF', 'Sales and support staff'),
    ('OPERATIONS_STAFF', 'Operations and fulfillment staff'),
    ('MANAGER', 'Business manager'),
    ('ADMIN', 'System administrator')
ON CONFLICT (name) DO NOTHING;

-- Users (bcrypt hash for password: 123456)
INSERT INTO users (email, password, full_name, phone, status, created_at, updated_at)
VALUES
    ('admin@eyewear.local', '$2a$10$9MJAZqJjXxNZ0tFAGPIEWuDXe75fGLNWJCxpoekM18arqk37Myofm', 'System Admin', '0900000001', 'ACTIVE', NOW(), NOW()),
    ('manager@eyewear.local', '$2a$10$9MJAZqJjXxNZ0tFAGPIEWuDXe75fGLNWJCxpoekM18arqk37Myofm', 'Store Manager', '0900000002', 'ACTIVE', NOW(), NOW()),
    ('staff@eyewear.local', '$2a$10$9MJAZqJjXxNZ0tFAGPIEWuDXe75fGLNWJCxpoekM18arqk37Myofm', 'Sales Staff', '0900000003', 'ACTIVE', NOW(), NOW()),
    ('customer1@eyewear.local', '$2a$10$9MJAZqJjXxNZ0tFAGPIEWuDXe75fGLNWJCxpoekM18arqk37Myofm', 'Customer One', '0900000004', 'ACTIVE', NOW(), NOW())
ON CONFLICT (email) DO NOTHING;

-- User roles mapping
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON (
    (u.email = 'admin@eyewear.local' AND r.name = 'ADMIN') OR
    (u.email = 'manager@eyewear.local' AND r.name = 'MANAGER') OR
    (u.email = 'staff@eyewear.local' AND r.name = 'SALES_STAFF') OR
    (u.email = 'customer1@eyewear.local' AND r.name = 'CUSTOMER')
)
ON CONFLICT DO NOTHING;

-- One address for sample customer
INSERT INTO addresses (user_id, receiver_name, receiver_phone, province, district, ward, detail_address, is_default)
SELECT u.id, 'Customer One', '0900000004', 'Ho Chi Minh', 'District 1', 'Ben Nghe', '123 Le Loi', TRUE
FROM users u
WHERE u.email = 'customer1@eyewear.local'
ON CONFLICT DO NOTHING;

-- Categories
INSERT INTO categories (name, description, status, created_at, updated_at)
VALUES
    ('Eyeglasses', 'Prescription and fashion eyeglasses', 'ACTIVE', NOW(), NOW()),
    ('Sunglasses', 'UV protective sunglasses', 'ACTIVE', NOW(), NOW())
ON CONFLICT DO NOTHING;

-- Products
INSERT INTO products (name, sku, description, brand, gender, frame_material, shape, status, category_id, created_at, updated_at)
SELECT 'Classic Metal Frame', 'GLS-001', 'Simple everyday frame', 'EyewearCo', 'UNISEX', 'Metal', 'Rectangle', 'ACTIVE', c.id, NOW(), NOW()
FROM categories c WHERE c.name = 'Eyeglasses'
ON CONFLICT (sku) DO NOTHING;

INSERT INTO products (name, sku, description, brand, gender, frame_material, shape, status, category_id, created_at, updated_at)
SELECT 'Sport Sun Shield', 'SUN-001', 'Sport-style sunglasses', 'EyewearCo', 'MEN', 'TR90', 'Shield', 'ACTIVE', c.id, NOW(), NOW()
FROM categories c WHERE c.name = 'Sunglasses'
ON CONFLICT (sku) DO NOTHING;

-- Product variants
INSERT INTO product_variants (product_id, color, size, stock_quantity, base_price, sale_price, status)
SELECT p.id, 'Black', 'M', 25, 1200000, 990000, 'ACTIVE'
FROM products p WHERE p.sku = 'GLS-001'
ON CONFLICT DO NOTHING;

INSERT INTO product_variants (product_id, color, size, stock_quantity, base_price, sale_price, status)
SELECT p.id, 'Silver', 'L', 10, 1400000, NULL, 'ACTIVE'
FROM products p WHERE p.sku = 'GLS-001'
ON CONFLICT DO NOTHING;

INSERT INTO product_variants (product_id, color, size, stock_quantity, base_price, sale_price, status)
SELECT p.id, 'Blue', 'L', 18, 1600000, 1390000, 'ACTIVE'
FROM products p WHERE p.sku = 'SUN-001'
ON CONFLICT DO NOTHING;

-- Product images
INSERT INTO product_images (product_id, image_url, alt_text, is_thumbnail, sort_order)
SELECT p.id, 'https://example.com/images/gls-001-1.jpg', 'Classic frame front', TRUE, 0
FROM products p WHERE p.sku = 'GLS-001'
ON CONFLICT DO NOTHING;

INSERT INTO product_images (product_id, image_url, alt_text, is_thumbnail, sort_order)
SELECT p.id, 'https://example.com/images/sun-001-1.jpg', 'Sport sunglasses front', TRUE, 0
FROM products p WHERE p.sku = 'SUN-001'
ON CONFLICT DO NOTHING;

-- Lenses
INSERT INTO lenses (name, lens_type, index_value, coating, base_price, active)
VALUES
    ('Basic Lens 1.56', 'Single Vision', '1.56', 'Hard Coat', 250000, TRUE),
    ('Blue Light Lens 1.60', 'Single Vision', '1.60', 'Blue Light Filter', 450000, TRUE)
ON CONFLICT DO NOTHING;

-- Promotion
INSERT INTO promotions (name, code, discount_type, discount_value, start_date, end_date, min_order_value, status, created_at, updated_at)
VALUES
    ('Launch 10%', 'WELCOME10', 'PERCENT', 10, NOW() - INTERVAL '1 day', NOW() + INTERVAL '30 day', 500000, 'ACTIVE', NOW(), NOW())
ON CONFLICT (code) DO NOTHING;

