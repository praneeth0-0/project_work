-- 1. Fix Performance Reviews Table
-- We DROP and RECREATE it to ensuring all columns (achievements, status, etc.) are present and correct.
DROP TABLE IF EXISTS performance_reviews;

CREATE TABLE performance_reviews (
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
    FOREIGN KEY (emp_id) REFERENCES employees(emp_id) -- Remove this line if 'employees' table doesn't exist yet or has different ID name
);

-- 2. Create Goals Table if missing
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

-- 3. Create Audit Logs if missing
CREATE TABLE IF NOT EXISTS audit_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    action_by_emp_id INT, -- NULL if system action
    action_type VARCHAR(50), -- e.g., "ADD_USER", "DELETE_LEAVE"
    details TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (action_by_emp_id) REFERENCES employees(emp_id)
);

-- 3. Create Announcements if missing
CREATE TABLE IF NOT EXISTS announcements (
    announcement_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    posted_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (posted_by) REFERENCES employees(emp_id)
);

-- 4. Create Leave Types if missing
CREATE TABLE IF NOT EXISTS leave_types (
    leave_type_id INT AUTO_INCREMENT PRIMARY KEY,
    leave_name VARCHAR(50) NOT NULL, -- CL, SL, PL
    max_days INT NOT NULL
);

-- Insert default leave types if empty
INSERT IGNORE INTO leave_types (leave_name, max_days) VALUES
('Casual Leave', 12),
('Sick Leave', 10),
('Privilege Leave', 15);

-- 5. Create Leave Balance with constraints
CREATE TABLE IF NOT EXISTS leave_balance (
    emp_id INT,
    leave_type_id INT,
    available_days INT DEFAULT 0 CHECK (available_days >= 0),
    PRIMARY KEY (emp_id, leave_type_id),
    FOREIGN KEY (emp_id) REFERENCES employees(emp_id) ON DELETE CASCADE,
    FOREIGN KEY (leave_type_id) REFERENCES leave_types(leave_type_id)
);

-- 6. Fix leave_requests status column (Prevent Truncation Error)
-- This limits status to ENUM usually, we need to widen it for 'REVOKED'/'CANCELLED'
ALTER TABLE leave_requests MODIFY COLUMN status VARCHAR(50) DEFAULT 'PENDING';
