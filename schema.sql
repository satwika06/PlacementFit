CREATE DATABASE IF NOT EXISTS placementfit;
USE placementfit;

CREATE TABLE IF NOT EXISTS applications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    role VARCHAR(100),
    jd_text TEXT,
    resume_version VARCHAR(50),
    stage VARCHAR(20) DEFAULT 'Applied',
    matched_skills VARCHAR(255),
    missing_skills VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS prep_checklist (
    id INT AUTO_INCREMENT PRIMARY KEY,
    application_id INT NOT NULL,
    skill_name VARCHAR(100) NOT NULL,
    is_prepped BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE
);
