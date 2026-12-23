package com.school.sms.service;

import com.school.sms.dto.StudentRequest;
import com.school.sms.dto.StudentResponse;
import com.school.sms.entity.Role;
import com.school.sms.entity.Student;
import com.school.sms.entity.User;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.DuplicateResourceException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.MarkRepository;
import com.school.sms.repository.StudentRepository;
import com.school.sms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final MarkRepository markRepository;
    private final SectionService sectionService;
    private final AcademicYearService academicYearService;
    private final PasswordEncoder passwordEncoder;

    
    public StudentService(StudentRepository studentRepository, UserRepository userRepository,
			MarkRepository markRepository, SectionService sectionService, AcademicYearService academicYearService,
			PasswordEncoder passwordEncoder) {
		super();
		this.studentRepository = studentRepository;
		this.userRepository = userRepository;
		this.markRepository = markRepository;
		this.sectionService = sectionService;
		this.academicYearService = academicYearService;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return studentRepository.findAll().stream().map(EntityMapper::toStudentResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        return EntityMapper.toStudentResponse(getEntity(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest r) {
        if (isBlank(r.username())) throw new BadRequestException("Username is required for a new student");
        if (isBlank(r.password())) throw new BadRequestException("Password is required for a new student");
        String username = r.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username already taken: " + username);
        }
        if (studentRepository.existsByAdmissionNumber(r.admissionNumber().trim())) {
            throw new DuplicateResourceException("Admission number already exists: " + r.admissionNumber());
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(r.password()));
        user.setRole(Role.STUDENT);

        Student s = new Student();
        s.setUser(user);
        apply(s, r);
        return EntityMapper.toStudentResponse(studentRepository.save(s));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest r) {
        Student s = getEntity(id);
        if (studentRepository.existsByAdmissionNumberAndIdNot(r.admissionNumber().trim(), id)) {
            throw new DuplicateResourceException("Admission number already exists: " + r.admissionNumber());
        }
        User user = s.getUser();
        if (!isBlank(r.username()) && !r.username().trim().equals(user.getUsername())) {
            if (userRepository.existsByUsernameAndIdNot(r.username().trim(), user.getId())) {
                throw new DuplicateResourceException("Username already taken: " + r.username());
            }
            user.setUsername(r.username().trim());
        }
        if (!isBlank(r.password())) {
            user.setPassword(passwordEncoder.encode(r.password()));
        }
        apply(s, r);
        return EntityMapper.toStudentResponse(studentRepository.save(s));
    }

    @Transactional
    public void delete(Long id) {
        Student s = getEntity(id);
        markRepository.deleteAllByStudentId(id);   // a student's marks go with the student
        studentRepository.delete(s);               // cascade also removes the login account
        studentRepository.flush();
    }

    public Student getEntity(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + id));
    }

    private void apply(Student s, StudentRequest r) {
        s.setAdmissionNumber(r.admissionNumber().trim());
        s.setFirstName(r.firstName().trim());
        s.setLastName(r.lastName().trim());
        s.setEmail(r.email());
        s.setPhone(r.phone());
        s.setDateOfBirth(r.dateOfBirth());
        s.setSection(sectionService.getEntity(r.sectionId()));
        s.setAcademicYear(academicYearService.getEntity(r.academicYearId()));
    }

    private boolean isBlank(String v) {
        return v == null || v.isBlank();
    }
}
