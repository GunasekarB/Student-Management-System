package com.school.sms.config;

import com.school.sms.entity.*;
import com.school.sms.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

/** Creates demo data the first time the app starts on an empty database. */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository users, PasswordEncoder encoder, DepartmentRepository departments,
                               AcademicYearRepository years, SchoolClassRepository classes, SectionRepository sections,
                               SubjectRepository subjects, TeacherRepository teachers, StudentRepository students,
                               TeacherAssignmentRepository assignments) {
        return args -> {
            if (users.count() > 0) return;

            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(encoder.encode("test123"));
            admin.setRole(Role.ADMIN);
            users.save(admin);

            Department science = new Department();
            science.setName("Science");
            science.setDescription("Mathematics and science subjects");
            departments.save(science);

            AcademicYear year = new AcademicYear();
            year.setName("2025-2026");
            year.setStartDate(LocalDate.of(2025, 6, 1));
            year.setEndDate(LocalDate.of(2026, 5, 31));
            year.setCurrent(true);
            years.save(year);

            SchoolClass grade10 = new SchoolClass();
            grade10.setName("Grade 10");
            grade10.setDescription("Tenth grade");
            classes.save(grade10);

            Section sectionA = new Section();
            sectionA.setName("A");
            sectionA.setSchoolClass(grade10);
            sections.save(sectionA);

            Subject math = subject("Mathematics", "MATH101", science);
            Subject physics = subject("Physics", "PHY101", science);
            subjects.save(math);
            subjects.save(physics);

            Teacher teacher = new Teacher();
            teacher.setUser(user("teacher1", "test123", Role.TEACHER, encoder));
            teacher.setEmployeeNumber("T001");
            teacher.setFirstName("Anita");
            teacher.setLastName("Sharma");
            teacher.setEmail("anita.sharma@gmail.com");
            teacher.setDepartment(science);
            teachers.save(teacher);

            students.save(student("student01", "test123", "S001", "Rahul", "Verma", sectionA, year, encoder));
            students.save(student("student02", "test123", "S002", "Priya", "Nair", sectionA, year, encoder));

            assignments.save(assignment(teacher, math, grade10));
            assignments.save(assignment(teacher, physics, grade10));
        };
    }

    private User user(String username, String rawPassword, Role role, PasswordEncoder encoder) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(encoder.encode(rawPassword));
        u.setRole(role);
        return u;
    }

    private Subject subject(String name, String code, Department department) {
        Subject s = new Subject();
        s.setName(name);
        s.setCode(code);
        s.setDepartment(department);
        return s;
    }

    private Student student(String username, String password, String admissionNo, String first, String last,
                            Section section, AcademicYear year, PasswordEncoder encoder) {
        Student s = new Student();
        s.setUser(user(username, password, Role.STUDENT, encoder));
        s.setAdmissionNumber(admissionNo);
        s.setFirstName(first);
        s.setLastName(last);
        s.setEmail(username + "@gmail.com");
        s.setSection(section);
        s.setAcademicYear(year);
        return s;
    }

    private TeacherAssignment assignment(Teacher t, Subject s, SchoolClass c) {
        TeacherAssignment a = new TeacherAssignment();
        a.setTeacher(t);
        a.setSubject(s);
        a.setSchoolClass(c);
        return a;
    }
}
