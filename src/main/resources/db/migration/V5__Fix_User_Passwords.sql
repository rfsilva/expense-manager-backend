-- V5__Fix_User_Passwords.sql
-- Flyway migration script to fix user passwords with correctly generated BCrypt hashes

-- Update passwords for all users
-- The hash below is for the password "password" generated with BCryptPasswordEncoder with default strength (10)
UPDATE users SET password = '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG' WHERE email LIKE '%@tenant01.com';
UPDATE users SET password = '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG' WHERE email LIKE '%@tenant02.com';
UPDATE users SET password = '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG' WHERE email LIKE '%@tenant03.com';

-- Log message for verification
-- SELECT 'Password update completed successfully' as message;