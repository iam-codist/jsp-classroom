-- Shared by seed.sh and seed.bat. Create the schema only when it is missing.
CREATE DATABASE IF NOT EXISTS jsp_classroom CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;
USE jsp_classroom;

-- One credential row per username, with a binary salt and derived password hash.
CREATE TABLE IF NOT EXISTS classroom_users (
    username VARCHAR(20) PRIMARY KEY,
    salt BINARY(16) NOT NULL,
    password_hash BINARY(32) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- A profile belongs to an existing account. Some registered accounts have no profile yet.
CREATE TABLE IF NOT EXISTS classroom_students (
    username VARCHAR(20) PRIMARY KEY,
    student_number VARCHAR(20) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    programme VARCHAR(100) NOT NULL,
    semester TINYINT UNSIGNED NOT NULL,
    cgpa DECIMAL(4,2) NOT NULL,
    FOREIGN KEY (username) REFERENCES classroom_users (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- The composite key gives each student one attendance row per class date.
-- MySQL stores the present flag as 1 or 0, so StudentStore can sum it.
CREATE TABLE IF NOT EXISTS classroom_attendance (
    username VARCHAR(20) NOT NULL,
    class_date DATE NOT NULL,
    present BOOLEAN NOT NULL,
    PRIMARY KEY (username, class_date),
    FOREIGN KEY (username) REFERENCES classroom_students (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- Insert the demo accounts, profiles and attendance together once the tables exist.
START TRANSACTION;

-- These values are hex-encoded PBKDF2 salts and hashes for the classroom demo passwords.
-- The duplicate-key clauses preserve existing values when the seed is run again.
INSERT INTO classroom_users (username, salt, password_hash)
VALUES
    ('ananya_rao', UNHEX('a869ae0903bd4412e3a04e5dfebb8c2a'),
        UNHEX('cd7ddcfa4447c1f7b882a55aa84728d9afdc8baa7c28543b49c726942107ebcb')),
    ('arjun_nair', UNHEX('870ba78d24fc4259d09c2eba23d2ceda'),
        UNHEX('9ab5cf9914ba9d59efab9aa2127a7861796015efea271114cf1922f7e0c6f817'))
ON DUPLICATE KEY UPDATE username = classroom_users.username;

INSERT INTO classroom_students (username, student_number, full_name, programme, semester, cgpa)
VALUES
    ('ananya_rao', 'DEMO001', 'Ananya Rao', 'B.Sc. Computer Science', 3, 8.40),
    ('arjun_nair', 'DEMO002', 'Arjun Nair', 'B.Sc. Computer Science', 3, 8.75)
ON DUPLICATE KEY UPDATE username = classroom_students.username;

-- These records give Ananya 4 / 5 attended and Arjun 5 / 6 attended.
INSERT INTO classroom_attendance (username, class_date, present)
VALUES
    ('ananya_rao', '2026-12-01', TRUE),
    ('ananya_rao', '2026-12-02', TRUE),
    ('ananya_rao', '2026-12-03', FALSE),
    ('ananya_rao', '2026-12-04', TRUE),
    ('ananya_rao', '2026-12-07', TRUE),
    ('arjun_nair', '2026-12-01', TRUE),
    ('arjun_nair', '2026-12-02', FALSE),
    ('arjun_nair', '2026-12-03', TRUE),
    ('arjun_nair', '2026-12-04', TRUE),
    ('arjun_nair', '2026-12-07', TRUE),
    ('arjun_nair', '2026-12-08', TRUE)
ON DUPLICATE KEY UPDATE present = classroom_attendance.present;

COMMIT;
