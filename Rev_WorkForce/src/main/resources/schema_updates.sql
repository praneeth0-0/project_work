-- System Configuration Tables
CREATE TABLE IF NOT EXISTS departments (
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS designations (
    designation_id INT AUTO_INCREMENT PRIMARY KEY,
    designation_name VARCHAR(100) NOT NULL UNIQUE
);

-- Performance Management Tables
CREATE TABLE IF NOT EXISTS performance_reviews (
    review_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_id INT NOT NULL,
    review_cycle VARCHAR(50), 
    achievements TEXT,
    areas_of_improvement TEXT,
    self_rating INT CHECK (self_rating BETWEEN 1 AND 5),
    manager_feedback TEXT,
    manager_rating INT CHECK (manager_rating BETWEEN 1 AND 5),
    status ENUM('SUBMITTED', 'REVIEWED') DEFAULT 'SUBMITTED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (emp_id) REFERENCES employees(emp_id)
);

CREATE TABLE IF NOT EXISTS goals (
    goal_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_id INT NOT NULL,
    description TEXT NOT NULL,
    deadline DATE,
    priority ENUM('HIGH', 'MEDIUM', 'LOW') DEFAULT 'MEDIUM',
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED') DEFAULT 'PENDING',
    progress_percentage INT DEFAULT 0 CHECK (progress_percentage BETWEEN 0 AND 100),
    manager_comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (emp_id) REFERENCES employees(emp_id)
);

-- Gap Features: Audit Logs & Announcements

CREATE TABLE IF NOT EXISTS audit_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    action_by_emp_id INT, -- NULL if system action
    action_type VARCHAR(50), -- e.g., "ADD_USER", "DELETE_LEAVE"
    details TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS announcements (
    announcement_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    posted_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (posted_by) REFERENCES employees(emp_id)
);

-- Insert some default data if empty
INSERT IGNORE INTO departments (department_name) VALUES ('HR'), ('IT'), ('Finance'), ('Sales');
INSERT IGNORE INTO designations (designation_name) VALUES ('Manager'), ('Developer'), ('Analyst'), ('Intern');
