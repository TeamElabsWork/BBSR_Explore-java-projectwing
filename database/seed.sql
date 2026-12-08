USE bbsr_explore;
-- 1. INSERT USER ROLES
INSERT INTO roles (role_name)
VALUES
('ADMIN'),
('USER');
-- 2. INSERT PLACE CATEGORIES
-- Add the nine approved place categories here.
-- Confirm the category names with your Project Lead
-- before inserting them.

-- Example format:
-- INSERT INTO categories (category_name, description)
-- VALUES
-- ('Category Name', 'Description of the category');