-- ...existing file...

-- Seed 10 customers
INSERT INTO customer (name, email, mobile_number, created_at, created_by, updated_at, updated_by) VALUES
('Alice Johnson', 'alice.johnson@example.com', '+15550000001', '2025-12-01', 'Admin', '2025-12-01', 'Admin'),
('Bob Smith', 'bob.smith@example.com', '+15550000002', '2025-12-01', 'Admin', '2025-12-01', 'Admin'),
('Carol Williams', 'carol.williams@example.com', '+15550000003', '2025-12-01', 'Admin', '2025-12-01', 'Admin'),
('David Brown', 'david.brown@example.com', '+15550000004', '2025-12-01', 'Admin', '2025-12-01', 'Admin'),
('Eve Davis', 'eve.davis@example.com', '+15550000005', '2025-12-01', 'Admin', '2025-12-01', 'Admin'),
('Frank Miller', 'frank.miller@example.com', '+15550000006', '2025-12-01', 'Admin', '2025-12-01', 'Admin'),
('Grace Wilson', 'grace.wilson@example.com', '+15550000007', '2025-12-01', 'Admin', '2025-12-01', 'Admin'),
('Hank Moore', 'hank.moore@example.com', '+15550000008', '2025-12-01', 'Admin', '2025-12-01', 'Admin'),
('Ivy Taylor', 'ivy.taylor@example.com', '+15550000009', '2025-12-01', 'Admin', '2025-12-01', 'Admin'),
('Jack Anderson', 'jack.anderson@example.com', '+15550000010', '2025-12-01', 'Admin', '2025-12-01', 'Admin');

-- Seed 10 accounts (one account per customer)
INSERT INTO accounts (customer_id, account_type, branch_address, created_at, created_by, updated_at, updated_by) VALUES
(1, 'SAVINGS', '100 Main St, Springfield', '2025-12-02', 'Admin', '2025-12-02', 'Admin'),
(2, 'CURRENT', '200 Oak Ave, Springfield', '2025-12-02', 'Admin', '2025-12-02', 'Admin'),
(3, 'SAVINGS', '300 Pine Rd, Springfield', '2025-12-02', 'Admin', '2025-12-02', 'Admin'),
(4, 'CURRENT', '400 Elm St, Springfield', '2025-12-02', 'Admin', '2025-12-02', 'Admin'),
(5, 'SAVINGS', '500 Maple Ave, Springfield', '2025-12-02', 'Admin', '2025-12-02', 'Admin'),
(6, 'CURRENT', '600 Cedar Rd, Springfield', '2025-12-02', 'Admin', '2025-12-02', 'Admin'),
(7, 'SAVINGS', '700 Birch St, Springfield', '2025-12-02', 'Admin', '2025-12-02', 'Admin'),
(8, 'CURRENT', '800 Walnut Ave, Springfield', '2025-12-02', 'Admin', '2025-12-02', 'Admin'),
(9, 'SAVINGS', '900 Chestnut Rd, Springfield', '2025-12-02', 'Admin', '2025-12-02', 'Admin'),
(10, 'CURRENT', '1000 Poplar St, Springfield', '2025-12-02', 'Admin', '2025-12-02', 'Admin');

-- ...existing file...

