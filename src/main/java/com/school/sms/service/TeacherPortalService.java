package com.school.sms.service;

import com.school.sms.dto.*;
import com.school.sms.entity.Teacher;
import com.school.sms.entity.TeacherAssignment;
import com.school.sms.repository.MarkRepository;
import com.school.sms.repository.StudentRepository;
import com.school.sms.repository.TeacherAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Everything a teacher can see. Each query is limited to the logged-in teacher's own assignments. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TeacherPortalService {

    private final CurrentUserService currentUser;
    private final AssignmentService assignmentService;
    private final TeacherAssignmentRepository assignmentRepository;
    private final StudentRepository studentRepository;
    private final MarkRepository markRepository;

    
    public TeacherPortalService(CurrentUserService currentUser, AssignmentService assignmentService,
			TeacherAssignmentRepository assignmentRepository, StudentRepository studentRepository,
			MarkRepository markRepository) {
		super();
		this.currentUser = currentUser;
		this.assignmentService = assignmentService;
		this.assignmentRepository = assignmentRepository;
		this.studentRepository = studentRepository;
		this.markRepository = markRepository;
	}

	public TeacherDashboardResponse dashboard() {
        Teacher t = currentUser.getTeacher();
        List<TeacherAssignment> list = assignmentRepository.findByTeacher_Id(t.getId());
        Set<Long> classIds = new HashSet<>();
        Set<Long> subjectIds = new HashSet<>();
        list.forEach(a -> {
            classIds.add(a.getSchoolClass().getId());
            subjectIds.add(a.getSubject().getId());
        });
        long students = classIds.stream().mapToLong(studentRepository::countBySection_SchoolClass_Id).sum();
        return new TeacherDashboardResponse(t.getFirstName() + " " + t.getLastName(), t.getDepartment().getName(),
                list.size(), classIds.size(), subjectIds.size(), students,
                markRepository.countByAssignment_Teacher_Id(t.getId()));
    }

    public List<AssignmentResponse> myAssignments() {
        Teacher t = currentUser.getTeacher();
        return assignmentRepository.findByTeacher_Id(t.getId()).stream().map(EntityMapper::toAssignmentResponse).toList();
    }

    public List<StudentSummaryResponse> studentsOf(Long assignmentId) {
        TeacherAssignment a = assignmentService.getOwnedBy(assignmentId, currentUser.getTeacher());
        return studentRepository.findBySection_SchoolClass_Id(a.getSchoolClass().getId())
                .stream().map(EntityMapper::toStudentSummary).toList();
    }

    public List<MarkResponse> marksOf(Long assignmentId) {
        TeacherAssignment a = assignmentService.getOwnedBy(assignmentId, currentUser.getTeacher());
        return markRepository.findByAssignment_Id(a.getId()).stream().map(EntityMapper::toMarkResponse).toList();
    }

    public List<MarkResponse> myMarks() {
        Teacher t = currentUser.getTeacher();
        return markRepository.findByAssignment_Teacher_Id(t.getId()).stream().map(EntityMapper::toMarkResponse).toList();
    }
}
