package com.school.sms.service;

import com.school.sms.dto.*;
import com.school.sms.entity.Student;
import com.school.sms.repository.TeacherAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Everything a student can see. The student is taken from the session, so nobody can ask for another student's data. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentPortalService {

    private final CurrentUserService currentUser;
    private final TeacherAssignmentRepository assignmentRepository;
    private final MarkService markService;

    
    public StudentPortalService(CurrentUserService currentUser, TeacherAssignmentRepository assignmentRepository,
			MarkService markService) {
		super();
		this.currentUser = currentUser;
		this.assignmentRepository = assignmentRepository;
		this.markService = markService;
	}

	public StudentResponse profile() {
        return EntityMapper.toStudentResponse(currentUser.getStudent());
    }

    public List<AssignmentResponse> subjects() {
        Student s = currentUser.getStudent();
        return assignmentRepository.findBySchoolClass_Id(s.getSection().getSchoolClass().getId())
                .stream().map(EntityMapper::toAssignmentResponse).toList();
    }

    public StudentMarksSummary marks() {
        return markService.summaryForStudent(currentUser.getStudent().getId());
    }

    public StudentDashboardResponse dashboard() {
        Student s = currentUser.getStudent();
        StudentMarksSummary summary = markService.summaryForStudent(s.getId());
        long subjects = assignmentRepository.findBySchoolClass_Id(s.getSection().getSchoolClass().getId()).size();
        return new StudentDashboardResponse(s.getFirstName() + " " + s.getLastName(), s.getAdmissionNumber(),
                s.getSection().getSchoolClass().getName(), s.getSection().getName(), s.getAcademicYear().getName(),
                subjects, summary.marks().size(), summary.totalMarksObtained(), summary.averageMarks());
    }
}
