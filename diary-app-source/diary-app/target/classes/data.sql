-- =====================================================
-- Boston City Campus Diary App - Sample Data
-- =====================================================

INSERT INTO diary_entry (entry_date, semester, title, description, future_tasks, created_at) VALUES
('2025-02-10', 'SEMESTER_1_2025', 'Introduction to Java Streams',
 'Today I explored how to use Java Streams and Lambda expressions. Streams allow functional-style operations on collections. The filter, map, and collect pipeline is very powerful.',
 'Practice more stream operations. Read about parallel streams.',
 '2025-02-10 09:00:00'),

('2025-03-15', 'SEMESTER_1_2025', 'Spring Boot First Steps',
 'Set up my first Spring Boot application with Maven. Learned about auto-configuration and how Spring Boot eliminates boilerplate. The embedded Tomcat server makes deployment simple.',
 'Explore Spring Data JPA. Build a REST API endpoint.',
 '2025-03-15 10:30:00'),

('2025-07-20', 'SEMESTER_2_2025', 'Database Design Principles',
 'Studied normalisation up to 3NF. Designed an ER diagram for a library system. Understanding foreign keys and referential integrity is critical for solid relational design.',
 'Practice SQL joins. Implement the library schema in H2.',
 '2025-07-20 14:00:00'),

('2025-08-05', 'SEMESTER_2_2025', 'REST API Design',
 'Covered REST principles: statelessness, resource identification via URIs, and the correct use of HTTP verbs (GET, POST, PUT, DELETE). Built a sample CRUD API using Spring Boot.',
 'Add pagination and sorting to the list endpoint. Explore HATEOAS.',
 '2025-08-05 11:15:00'),

('2026-02-12', 'SEMESTER_1_2026', 'Systems Development Project Kickoff',
 'Began the semester project for HSYD201-1. Planned the diary application architecture: enum-based semester handling, JDBC repository, service layer with streams, and Thymeleaf front end.',
 'Complete Question 1 backend. Write JUnit tests. Deploy as executable JAR.',
 '2026-02-12 08:45:00');
