CREATE DATABASE IF NOT EXISTS student_management_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE student_management_db;

-- 1. users: one login account per admin / teacher / student
CREATE TABLE users (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL,
    password    VARCHAR(255) NOT NULL,                  -- BCrypt hash, never plain text
    role        VARCHAR(20)  NOT NULL,
    enabled     BIT(1)       NOT NULL DEFAULT b'1',
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'TEACHER', 'STUDENT'))
) ENGINE=InnoDB;

-- 2. departments
CREATE TABLE departments (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT uk_departments_name UNIQUE (name)
) ENGINE=InnoDB;

-- 3. academic_years
CREATE TABLE academic_years (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(20) NOT NULL,
    start_date  DATE        NOT NULL,
    end_date    DATE        NOT NULL,
    is_current  BIT(1)      NOT NULL DEFAULT b'0',
    PRIMARY KEY (id),
    CONSTRAINT uk_academic_years_name UNIQUE (name),
    CONSTRAINT chk_academic_years_dates CHECK (end_date >= start_date)
) ENGINE=InnoDB;

-- 4. classes
CREATE TABLE classes (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT uk_classes_name UNIQUE (name)
) ENGINE=InnoDB;

-- 5. sections (many sections -> one class)
CREATE TABLE sections (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    name      VARCHAR(20) NOT NULL,
    class_id  BIGINT      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_section_class_name UNIQUE (class_id, name),
    CONSTRAINT fk_sections_class FOREIGN KEY (class_id) REFERENCES classes (id)
) ENGINE=InnoDB;

-- 6. teachers (one-to-one with users, many teachers -> one department)
CREATE TABLE teachers (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    user_id         BIGINT       NOT NULL,
    employee_number VARCHAR(30)  NOT NULL,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    email           VARCHAR(100),
    phone           VARCHAR(20),
    department_id   BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_teachers_user UNIQUE (user_id),
    CONSTRAINT uk_teachers_employee_number UNIQUE (employee_number),
    CONSTRAINT fk_teachers_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_teachers_department FOREIGN KEY (department_id) REFERENCES departments (id)
) ENGINE=InnoDB;

-- 7. students (one-to-one with users, many students -> one section, many students -> one academic year)
CREATE TABLE students (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    user_id           BIGINT       NOT NULL,
    admission_number  VARCHAR(30)  NOT NULL,
    first_name        VARCHAR(50)  NOT NULL,
    last_name         VARCHAR(50)  NOT NULL,
    email             VARCHAR(100),
    phone             VARCHAR(20),
    date_of_birth     DATE,
    section_id        BIGINT       NOT NULL,
    academic_year_id  BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_students_user UNIQUE (user_id),
    CONSTRAINT uk_students_admission_number UNIQUE (admission_number),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_students_section FOREIGN KEY (section_id) REFERENCES sections (id),
    CONSTRAINT fk_students_academic_year FOREIGN KEY (academic_year_id) REFERENCES academic_years (id)
) ENGINE=InnoDB;

-- 8. subjects (many subjects -> one department)
CREATE TABLE subjects (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    name          VARCHAR(100) NOT NULL,
    code          VARCHAR(20)  NOT NULL,
    department_id BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_subjects_code UNIQUE (code),
    CONSTRAINT fk_subjects_department FOREIGN KEY (department_id) REFERENCES departments (id)
) ENGINE=InnoDB;

-- 9. teacher_assignments: "teacher X teaches subject Y to class Z"
CREATE TABLE teacher_assignments (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    teacher_id  BIGINT NOT NULL,
    subject_id  BIGINT NOT NULL,
    class_id    BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_assignment UNIQUE (teacher_id, subject_id, class_id),
    CONSTRAINT fk_assignments_teacher FOREIGN KEY (teacher_id) REFERENCES teachers (id),
    CONSTRAINT fk_assignments_subject FOREIGN KEY (subject_id) REFERENCES subjects (id),
    CONSTRAINT fk_assignments_class FOREIGN KEY (class_id) REFERENCES classes (id)
) ENGINE=InnoDB;

-- 10. marks: one row per student per assignment
CREATE TABLE marks (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    student_id            BIGINT       NOT NULL,
    teacher_assignment_id BIGINT       NOT NULL,
    marks_obtained        DECIMAL(6,2) NOT NULL,
    max_marks             DECIMAL(6,2) NOT NULL,
    remarks               VARCHAR(255),
    updated_date          DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_mark_student_assignment UNIQUE (student_id, teacher_assignment_id),   -- no duplicate marks
    CONSTRAINT fk_marks_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_marks_assignment FOREIGN KEY (teacher_assignment_id) REFERENCES teacher_assignments (id),
    CONSTRAINT chk_marks_range CHECK (marks_obtained >= 0 AND max_marks > 0 AND marks_obtained <= max_marks)
) ENGINE=InnoDB;

-- Handy queries --------------------------------------------------------------
-- A student's marks with subject names:
-- SELECT s.admission_number, sub.name AS subject, m.marks_obtained, m.max_marks
-- FROM marks m
-- JOIN students s ON s.id = m.student_id
-- JOIN teacher_assignments ta ON ta.id = m.teacher_assignment_id
-- JOIN subjects sub ON sub.id = ta.subject_id
-- WHERE s.admission_number = 'S001';
