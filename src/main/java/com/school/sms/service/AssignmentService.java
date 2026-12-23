package com.school.sms.service;

import com.school.sms.dto.AssignmentRequest;
import com.school.sms.dto.AssignmentResponse;
import com.school.sms.entity.Teacher;
import com.school.sms.entity.TeacherAssignment;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.DuplicateResourceException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.MarkRepository;
import com.school.sms.repository.TeacherAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final TeacherAssignmentRepository repository;
    private final MarkRepository markRepository;
    private final TeacherService teacherService;
    private final SubjectService subjectService;
    private final ClassService classService;

    
    public AssignmentService(TeacherAssignmentRepository repository, MarkRepository markRepository,
			TeacherService teacherService, SubjectService subjectService, ClassService classService) {
		super();
		this.repository = repository;
		this.markRepository = markRepository;
		this.teacherService = teacherService;
		this.subjectService = subjectService;
		this.classService = classService;
	}

	@Transactional(readOnly = true)
    public List<AssignmentResponse> findAll() {
        return repository.findAll().stream().map(EntityMapper::toAssignmentResponse).toList();
    }

    @Transactional(readOnly = true)
    public AssignmentResponse findById(Long id) {
        return EntityMapper.toAssignmentResponse(getEntity(id));
    }

    @Transactional
    public AssignmentResponse create(AssignmentRequest r) {
        Teacher teacher = teacherService.getEntity(r.teacherId());
        var subject = subjectService.getEntity(r.subjectId());
        var cls = classService.getEntity(r.classId());
        if (repository.existsByTeacher_IdAndSubject_IdAndSchoolClass_Id(teacher.getId(), subject.getId(), cls.getId())) {
            throw new DuplicateResourceException("This teacher is already assigned to this subject and class");
        }
        TeacherAssignment a = new TeacherAssignment();
        a.setTeacher(teacher);
        a.setSubject(subject);
        a.setSchoolClass(cls);
        return EntityMapper.toAssignmentResponse(repository.save(a));
    }

    @Transactional
    public void delete(Long id) {
        TeacherAssignment a = getEntity(id);
        if (markRepository.existsByAssignment_Id(id)) {
            throw new BadRequestException("Marks have already been entered for this assignment, so it cannot be removed");
        }
        repository.delete(a);
        repository.flush();
    }

    public TeacherAssignment getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id " + id));
    }

    /** Teachers may only touch assignments that belong to them. */
    public TeacherAssignment getOwnedBy(Long assignmentId, Teacher teacher) {
        TeacherAssignment a = getEntity(assignmentId);
        if (!a.getTeacher().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("This assignment does not belong to you");
        }
        return a;
    }
}
