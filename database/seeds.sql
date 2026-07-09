-- Seed Data for Dairy Management System Testing

-- 1. Insert sample cows
INSERT INTO cows (tag_number, breed, dob, weight, purchase_price, status) VALUES
('COW-001', 'Holstein Friesian', '2022-03-15', 650.00, 1500.00, 'ACTIVE'),
('COW-002', 'Jersey', '2023-01-10', 480.00, 1200.00, 'ACTIVE'),
('COW-003', 'Guernsey', '2021-11-05', 520.00, 1350.00, 'ACTIVE'),
('COW-004', 'Holstein Friesian', '2022-08-20', 610.00, 1450.00, 'ACTIVE'),
('COW-005', 'Jersey', '2023-05-14', 450.00, 1100.00, 'ACTIVE'),
('COW-006', 'Ayrshire', '2020-05-10', 580.00, 1600.00, 'SOLD'),
('COW-007', 'Brown Swiss', '2021-02-18', 630.00, 1700.00, 'DECEASED');

-- 2. Insert sample milk records (yield in liters)
INSERT INTO milk_records (cow_id, date, morning_milk, evening_milk) VALUES
(1, '2026-06-01', 14.50, 11.20),
(1, '2026-06-02', 15.00, 12.00),
(1, '2026-06-03', 14.80, 11.50),
(2, '2026-06-01', 9.20, 8.50),
(2, '2026-06-02', 10.00, 9.00),
(2, '2026-06-03', 9.50, 8.80),
(3, '2026-06-01', 11.00, 10.20),
(3, '2026-06-02', 12.10, 10.50),
(3, '2026-06-03', 11.50, 10.00),
(4, '2026-06-01', 13.00, 11.00),
(4, '2026-06-02', 13.50, 11.50),
(4, '2026-06-03', 12.80, 10.90),
(5, '2026-06-01', 8.50, 7.80),
(5, '2026-06-02', 9.00, 8.20),
(5, '2026-06-03', 8.80, 8.00);

-- 3. Insert vaccination records
INSERT INTO vaccinations (cow_id, vaccine_name, date_given, next_due) VALUES
(1, 'Foot-and-Mouth Disease (FMD)', '2026-01-15', '2026-07-15'),
(2, 'Foot-and-Mouth Disease (FMD)', '2026-01-15', '2026-07-15'),
(3, 'Foot-and-Mouth Disease (FMD)', '2026-02-10', '2026-08-10'),
(4, 'Foot-and-Mouth Disease (FMD)', '2026-02-10', '2026-08-10'),
(5, 'Foot-and-Mouth Disease (FMD)', '2026-02-10', '2026-08-10'),
(1, 'Brucellosis Vaccine', '2025-08-20', NULL),
(2, 'Brucellosis Vaccine', '2025-08-20', NULL),
(3, 'Anthrax Spore Vaccine', '2026-03-01', '2027-03-01'),
(4, 'Anthrax Spore Vaccine', '2026-03-01', '2027-03-01');

-- 4. Insert farm operational expenses
INSERT INTO expenses (type, amount, date, description) VALUES
('FEED', 1850.00, '2026-06-01', 'Bulk purchase of concentrated feed pellets'),
('FEED', 900.00, '2026-06-15', 'Alfalfa hay supply shipment'),
('MEDICAL', 350.00, '2026-06-10', 'Vet consultation fee and routine checkup medications'),
('UTILITIES', 420.00, '2026-06-25', 'Water supply and electricity costs for milking machines'),
('MAINTENANCE', 150.00, '2026-06-12', 'Repairs to milking bay stall gates');

-- 5. Insert profit statistics (Historical data)
-- Shows monthly totals for income, expenses, and calculated net profit.
INSERT INTO profits (month, income, expenses) VALUES
('2026-03-01', 8200.00, 3100.00), -- Net Profit will compute as 5100.00
('2026-04-01', 9100.00, 2800.00), -- Net Profit will compute as 6300.00
('2026-05-01', 8850.00, 3670.00); -- Net Profit will compute as 5180.00
