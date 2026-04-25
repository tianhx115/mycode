CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL,
    real_name VARCHAR(64) NOT NULL,
    role VARCHAR(16) NOT NULL
);

CREATE TABLE IF NOT EXISTS sys_class (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    teacher_id BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS user_class (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    INDEX idx_user_id(user_id),
    INDEX idx_class_id(class_id)
);

CREATE TABLE IF NOT EXISTS assignment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(128) NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(16) NOT NULL,
    class_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    deadline VARCHAR(32) NOT NULL,
    attachment_url VARCHAR(255),
    created_at VARCHAR(32) NOT NULL,
    INDEX idx_assignment_class(class_id),
    INDEX idx_assignment_teacher(teacher_id)
);

CREATE TABLE IF NOT EXISTS submission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    assignment_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    content TEXT,
    file_url VARCHAR(255),
    submitted_at VARCHAR(32) NOT NULL,
    score DOUBLE,
    feedback TEXT,
    plagiarism_rate DOUBLE,
    report_json TEXT,
    INDEX idx_submission_assignment(assignment_id),
    INDEX idx_submission_student(student_id)
);

CREATE TABLE IF NOT EXISTS notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    title VARCHAR(64) NOT NULL,
    message TEXT NOT NULL,
    created_at VARCHAR(32) NOT NULL,
    INDEX idx_notice_student(student_id)
);
