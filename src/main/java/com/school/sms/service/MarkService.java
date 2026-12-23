package com.school.sms.service;

import com.school.sms.dto.*;
import com.school.sms.entity.*;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.DuplicateResourceException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.MarkRepository;
import com.school.sms.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MarkService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final MarkRepository markRepository;
    private final StudentRepository studentRepository;
    private final AssignmentService assignmentService;
    private final CurrentUserService currentUser;

    
    public MarkService(MarkRepository markRepository, StudentRepository studentRepository,
			AssignmentService assignmentService, CurrentUserService currentUser) {
		super();
		this.markRepository = markRepository;
		this.studentRepository = studentRepository;
		this.assignmentService = assignmentService;
		this.currentUser = currentUser;
	}

	// ---------------- read ----------------
    @Transactional(readOnly = true)
    public List<MarkResponse> findAll() {
        return markRepository.findAll().stream().map(EntityMapper::toMarkResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentMarksSummary summaryForStudent(Long studentId) {
        List<Mark> marks = markRepository.findByStudent_Id(studentId);
        BigDecimal total = marks.stream().map(Mark::getMarksObtained).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal max = marks.stream().map(Mark::getMaxMarks).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = marks.isEmpty() ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(marks.size()), 2, RoundingMode.HALF_UP);
        BigDecimal averagePct = max.signum() == 0 ? BigDecimal.ZERO
                : total.multiply(HUNDRED).divide(max, 2, RoundingMode.HALF_UP);
        return new StudentMarksSummary(marks.stream().map(EntityMapper::toMarkResponse).toList(),
                total, max, average, averagePct);
    }

    // ---------------- teacher: create / update ----------------
    @Transactional
    public MarkResponse create(MarkRequest r) {
        Teacher teacher = currentUser.getTeacher();
        TeacherAssignment assignment = assignmentService.getOwnedBy(r.assignmentId(), teacher);
        Student student = studentRepository.findById(r.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + r.studentId()));
        if (!student.getSection().getSchoolClass().getId().equals(assignment.getSchoolClass().getId())) {
            throw new AccessDeniedException("This student is not in the class of your assignment");
        }
        validate(r.marksObtained(), r.maxMarks());
        if (markRepository.existsByStudent_IdAndAssignment_Id(student.getId(), assignment.getId())) {
            throw new DuplicateResourceException("Marks already exist for this student and subject. Update them instead.");
        }
        Mark mark = new Mark();
        mark.setStudent(student);
        mark.setAssignment(assignment);
        mark.setMarksObtained(r.marksObtained());
        mark.setMaxMarks(r.maxMarks());
        mark.setRemarks(r.remarks());
        return EntityMapper.toMarkResponse(markRepository.save(mark));
    }

    @Transactional
    public MarkResponse update(Long id, MarkUpdateRequest r) {
        Mark mark = ownedMark(id);
        validate(r.marksObtained(), r.maxMarks());
        mark.setMarksObtained(r.marksObtained());
        mark.setMaxMarks(r.maxMarks());
        mark.setRemarks(r.remarks());
        mark.setUpdatedDate(LocalDateTime.now());
        return EntityMapper.toMarkResponse(markRepository.save(mark));
    }

    @Transactional
    public MarkResponse patch(Long id, MarkPatchRequest r) {
        Mark mark = ownedMark(id);
        BigDecimal obtained = r.marksObtained() != null ? r.marksObtained() : mark.getMarksObtained();
        BigDecimal max = r.maxMarks() != null ? r.maxMarks() : mark.getMaxMarks();
        validate(obtained, max);
        mark.setMarksObtained(obtained);
        mark.setMaxMarks(max);
        if (r.remarks() != null) mark.setRemarks(r.remarks());
        mark.setUpdatedDate(LocalDateTime.now());
        return EntityMapper.toMarkResponse(markRepository.save(mark));
    }

    // ---------------- helpers ----------------
    private Mark ownedMark(Long id) {
        Teacher teacher = currentUser.getTeacher();
        Mark mark = markRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marks record not found with id " + id));
        if (!mark.getAssignment().getTeacher().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("You can only change marks for your own assignments");
        }
        return mark;
    }

    /** Business rule: marks obtained can never be above maximum marks. */
    private void validate(BigDecimal obtained, BigDecimal max) {
        if (max.signum() <= 0) {
            throw new BadRequestException("Maximum marks must be greater than 0");
        }
        if (obtained.signum() < 0) {
            throw new BadRequestException("Marks obtained cannot be negative");
        }
        if (obtained.compareTo(max) > 0) {
            throw new BadRequestException("Marks obtained (" + obtained.stripTrailingZeros().toPlainString()
                    + ") cannot exceed maximum marks (" + max.stripTrailingZeros().toPlainString() + ")");
        }
    }
}
