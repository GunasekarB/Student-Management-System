package com.school.sms.service;

import com.school.sms.dto.*;
import com.school.sms.entity.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Converts entities into response DTOs. Call it inside a @Transactional method (lazy relations). */
public final class EntityMapper {

    private EntityMapper() {}

    public static DepartmentResponse toDepartmentResponse(Department d) {
        return new DepartmentResponse(d.getId(), d.getName(), d.getDescription());
    }

    public static AcademicYearResponse toAcademicYearResponse(AcademicYear y) {
        return new AcademicYearResponse(y.getId(), y.getName(), y.getStartDate(), y.getEndDate(), y.isCurrent());
    }

    public static ClassResponse toClassResponse(SchoolClass c) {
        return new ClassResponse(c.getId(), c.getName(), c.getDescription());
    }

    public static SectionResponse toSectionResponse(Section s) {
        return new SectionResponse(s.getId(), s.getName(), s.getSchoolClass().getId(), s.getSchoolClass().getName());
    }

    public static SubjectResponse toSubjectResponse(Subject s) {
        return new SubjectResponse(s.getId(), s.getName(), s.getCode(), s.getDepartment().getId(), s.getDepartment().getName());
    }

    public static StudentResponse toStudentResponse(Student s) {
        Section sec = s.getSection();
        SchoolClass cls = sec.getSchoolClass();
        AcademicYear year = s.getAcademicYear();
        return new StudentResponse(s.getId(), s.getUser().getUsername(), s.getAdmissionNumber(), s.getFirstName(),
                s.getLastName(), s.getEmail(), s.getPhone(), s.getDateOfBirth(),
                sec.getId(), sec.getName(), cls.getId(), cls.getName(), year.getId(), year.getName());
    }

    public static StudentSummaryResponse toStudentSummary(Student s) {
        return new StudentSummaryResponse(s.getId(), s.getAdmissionNumber(), s.getFirstName() + " " + s.getLastName(),
                s.getSection().getSchoolClass().getName(), s.getSection().getName());
    }

    public static TeacherResponse toTeacherResponse(Teacher t) {
        return new TeacherResponse(t.getId(), t.getUser().getUsername(), t.getEmployeeNumber(), t.getFirstName(),
                t.getLastName(), t.getEmail(), t.getPhone(), t.getDepartment().getId(), t.getDepartment().getName());
    }

    public static AssignmentResponse toAssignmentResponse(TeacherAssignment a) {
        Teacher t = a.getTeacher();
        return new AssignmentResponse(a.getId(), t.getId(), t.getFirstName() + " " + t.getLastName(),
                a.getSubject().getId(), a.getSubject().getName(), a.getSubject().getCode(),
                a.getSchoolClass().getId(), a.getSchoolClass().getName());
    }

    public static MarkResponse toMarkResponse(Mark m) {
        Student s = m.getStudent();
        TeacherAssignment a = m.getAssignment();
        Teacher t = a.getTeacher();
        BigDecimal percentage = m.getMarksObtained().multiply(BigDecimal.valueOf(100))
                .divide(m.getMaxMarks(), 2, RoundingMode.HALF_UP);
        return new MarkResponse(m.getId(), s.getId(), s.getFirstName() + " " + s.getLastName(), s.getAdmissionNumber(),
                a.getId(), t.getFirstName() + " " + t.getLastName(), a.getSubject().getName(), a.getSubject().getCode(),
                a.getSchoolClass().getName(), s.getSection().getName(),
                m.getMarksObtained(), m.getMaxMarks(), percentage, m.getRemarks(), m.getUpdatedDate());
    }
}
