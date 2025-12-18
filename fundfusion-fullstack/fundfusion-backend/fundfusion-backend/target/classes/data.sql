INSERT INTO USERS (id, email, password, name) VALUES (1, 'alice@example.com', 'pass', 'Alice');
INSERT INTO USERS (id, email, password, name) VALUES (2, 'bob@example.com', 'pass', 'Bob');

INSERT INTO PROJECTS (id, title, description, target_amount, raised_amount, created_at, owner_id) VALUES
(1, 'Clean Water for Village', 'Building wells and water purification systems', 50000, 12000, PARSEDATETIME('2023-11-01 10:00:00','yyyy-MM-dd HH:mm:ss'), 1);

INSERT INTO PROJECTS (id, title, description, target_amount, raised_amount, created_at, owner_id) VALUES
(2, 'School Supplies for Kids', 'Providing books and stationery', 10000, 8000, PARSEDATETIME('2024-01-15 09:00:00','yyyy-MM-dd HH:mm:ss'), 2);
