package com.school.sms.service;

import com.school.sms.dto.AdminDashboardResponse;
import com.school.sms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final DepartmentRepository departments;
    private final SchoolClassRepository classes;
    private final SectionRepository sections;
    private final SubjectRepository subjects;
    private final TeacherAssignmentRepository assignments;
    private final MarkRepository marks;
    
    public AdminDashboardService(StudentRepository students, TeacherRepository teachers,
			DepartmentRepository departments, SchoolClassRepository classes, SectionRepository sections,
			SubjectRepository subjects, TeacherAssignmentRepository assignments, MarkRepository marks) {
		super();
		this.students = students;
		this.teachers = teachers;
		this.departments = departments;
		this.classes = classes;
		this.sections = sections;
		this.subjects = subjects;
		this.assignments = assignments;
		this.marks = marks;
	}

	@Transactional(readOnly = true)
    public AdminDashboardResponse stats() {
        return new AdminDashboardResponse(students.count(), teachers.count(), departments.count(), classes.count(),
                sections.count(), subjects.count(), assignments.count(), marks.count());
    }
}
