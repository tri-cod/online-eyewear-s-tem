-- Minimal bootstrap seed for app startup.
-- Moved from backend/src/main/resources/data.sql

INSERT INTO roles (name, description) VALUES
    ('CUSTOMER', 'Regular customer'),
    ('SALES_STAFF', 'Sales and support staff'),
    ('OPERATIONS_STAFF', 'Operations and fulfillment staff'),
    ('MANAGER', 'Business manager'),
    ('ADMIN', 'System administrator')
ON CONFLICT (name) DO NOTHING;

