ALTER TABLE patients 
MODIFY COLUMN consultant_id BIGINT NULL;
 
ALTER TABLE patients 
MODIFY COLUMN team_id BIGINT NULL;
 
ALTER TABLE patients 
MODIFY COLUMN ward_id BIGINT NULL;
 
ALTER TABLE patients 
MODIFY COLUMN admission_date DATE NULL;
 
ALTER TABLE patients 
MODIFY COLUMN diagnosis VARCHAR(255) NULL;

ALTER TABLE patients 
MODIFY COLUMN consultant_id BIGINT NULL;

ALTER TABLE patients 
MODIFY COLUMN team_id BIGINT NULL;

ALTER TABLE patients 
MODIFY COLUMN ward_id BIGINT NULL;

ALTER TABLE patients 
MODIFY COLUMN admission_date DATE NULL;

ALTER TABLE patients 
MODIFY COLUMN diagnosis VARCHAR(255) NULL;

ALTER TABLE patients 
MODIFY COLUMN status ENUM('ADMITTED', 'DISCHARGED', 'SELF_REGISTERED') NOT NULL DEFAULT 'ADMITTED';

ALTER TABLE wards
MODIFY COLUMN gender ENUM('MALE', 'FEMALE', 'MIXED') NOT NULL;

ALTER TABLE treatments
ADD COLUMN IF NOT EXISTS medications VARCHAR(500) NULL;

ALTER TABLE treatments
ADD COLUMN IF NOT EXISTS additional_instructions VARCHAR(500) NULL;

ALTER TABLE users
ADD COLUMN IF NOT EXISTS first_login BOOLEAN DEFAULT FALSE;

-- Fix patients with null team_id by linking them 
-- through their consultant doctor
UPDATE patients p
JOIN treatments t ON t.patient_id = p.id
JOIN doctors d ON t.doctor_id = d.id
JOIN teams tm ON tm.consultant_id = d.id
SET p.team_id = tm.id
WHERE p.status = 'ADMITTED' 
AND p.team_id IS NULL;

ALTER TABLE patients 
MODIFY status VARCHAR(50) NOT NULL;