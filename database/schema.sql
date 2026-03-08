-- PostgreSQL Schema for Online Examination System
-- This is optional as the current Java implementation uses ArrayLists.
-- To use this, create a database named 'online_exam', and run this script.

CREATE TABLE students (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE questions (
    id SERIAL PRIMARY KEY,
    text TEXT NOT NULL,
    option_1 VARCHAR(255) NOT NULL,
    option_2 VARCHAR(255) NOT NULL,
    option_3 VARCHAR(255) NOT NULL,
    option_4 VARCHAR(255) NOT NULL,
    correct_option_index INT NOT NULL CHECK (correct_option_index >= 0 AND correct_option_index <= 3)
);

CREATE TABLE results (
    id SERIAL PRIMARY KEY,
    student_id VARCHAR(50) REFERENCES students(id),
    score INT NOT NULL,
    total_questions INT NOT NULL,
    exam_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert Sample Questions
INSERT INTO questions (text, option_1, option_2, option_3, option_4, correct_option_index) VALUES
('What is the size of int variable in Java?', '8 bit', '16 bit', '32 bit', '64 bit', 2),
('What is the default value of local variables in Java?', 'null', '0', 'Depends on data type', 'Not assigned', 3),
('Which of the following is not an OOP concept in Java?', 'Polymorphism', 'Inheritance', 'Compilation', 'Encapsulation', 2),
('Which keyword is used to prevent method overriding?', 'static', 'final', 'abstract', 'volatile', 1),
('What is the parent class of all classes in Java?', 'Object', 'Main', 'System', 'String', 0);
