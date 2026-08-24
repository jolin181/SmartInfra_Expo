-- Seed infrastructure assets with coordinates for Chennai, Tamil Nadu
INSERT INTO infrastructureassets (id, asset_id, type, location, zone, latitude, longitude, condition, status, complaint_count, priority_level, priority_score, last_maintenance_date, created_at, updated_at)
VALUES
('a1', 'ASSET-001', 'Road', 'Anna Salai Main Road', 'Zone 1 - Central', 13.0604, 80.2496, 'Good', 'Active', 0, 'Low', 1, '2024-06-15T10:00:00Z', NOW(), NOW()),
('a2', 'ASSET-002', 'Bridge', 'Napier Bridge', 'Zone 2 - South', 13.0569, 80.2838, 'Moderate', 'Active', 2, 'Medium', 6, '2024-05-20T10:00:00Z', NOW(), NOW()),
('a3', 'ASSET-003', 'Streetlight', 'T Nagar Main Street', 'Zone 3 - West', 13.0418, 80.2341, 'Poor', 'Under Maintenance', 5, 'High', 13, '2024-03-10T10:00:00Z', NOW(), NOW()),
('a4', 'ASSET-004', 'Water Supply', 'Adyar Water Station', 'Zone 2 - South', 13.0012, 80.2565, 'Good', 'Active', 1, 'Low', 3, '2024-07-01T10:00:00Z', NOW(), NOW()),
('a5', 'ASSET-005', 'Hospital', 'Government General Hospital', 'Zone 1 - Central', 13.0791, 80.2751, 'Moderate', 'Active', 3, 'Medium', 8, '2024-04-25T10:00:00Z', NOW(), NOW()),
('a6', 'ASSET-006', 'Road', 'ECR Beach Road', 'Zone 4 - East', 12.9855, 80.2508, 'Good', 'Active', 0, 'Low', 1, '2024-08-01T10:00:00Z', NOW(), NOW()),
('a7', 'ASSET-007', 'Streetlight', 'Marina Beach Promenade', 'Zone 4 - East', 13.0500, 80.2824, 'Poor', 'Under Maintenance', 4, 'High', 11, '2024-02-18T10:00:00Z', NOW(), NOW()),
('a8', 'ASSET-008', 'Bridge', 'Gemini Flyover', 'Zone 1 - Central', 13.0617, 80.2494, 'Moderate', 'Active', 1, 'Medium', 4, '2024-06-30T10:00:00Z', NOW(), NOW()),
('a9', 'ASSET-009', 'Water Supply', 'Porur Lake Pipeline', 'Zone 3 - West', 13.0358, 80.1567, 'Poor', 'Under Maintenance', 6, 'High', 15, '2024-01-05T10:00:00Z', NOW(), NOW()),
('a10', 'ASSET-010', 'Road', 'OMR Toll Road', 'Zone 4 - East', 12.9516, 80.2279, 'Good', 'Active', 0, 'Low', 1, '2024-07-20T10:00:00Z', NOW(), NOW());
