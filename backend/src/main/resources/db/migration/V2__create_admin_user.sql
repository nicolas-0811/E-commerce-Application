-- Create admin user with Argon2 hash for 'adminpwd'
-- This migration runs after the baseline schema is created
INSERT INTO users (username, email, password, first_name, last_name, role, created_at, updated_at)
SELECT 'admin', 'admin@company.com', '$argon2id$v=19$m=64,t=3,p=1$0le+7TTFL4b13tt/H+RhQw==$T69SVvaGyMsG2jSm6ZvlzWgqTjkr4TGA4wnjmlL5ay8=', 'System', 'Administrator', 'ADMIN', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');
