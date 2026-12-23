package com.school.sms.service;

import com.school.sms.dto.TeacherRequest;
import com.school.sms.dto.TeacherResponse;
import com.school.sms.entity.Role;
import com.school.sms.entity.Teacher;
import com.school.sms.entity.User;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.DuplicateResourceException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.TeacherAssignmentRepository;
import com.school.sms.repository.TeacherRepository;
import com.school.sms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final TeacherAssignmentRepository assignmentRepository;
    private final DepartmentService departmentService;
    private final PasswordEncoder passwordEncoder;

    
    public TeacherService(TeacherRepository teacherRepository, UserRepository userRepository,
			TeacherAssignmentRepository assignmentRepository, DepartmentService departmentService,
			PasswordEncoder passwordEncoder) {
		super();
		this.teacherRepository = teacherRepository;
		this.userRepository = userRepository;
		this.assignmentRepository = assignmentRepository;
		this.departmentService = departmentService;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional(readOnly = true)
    public List<TeacherResponse> findAll() {
        return teacherRepository.findAll().stream().map(EntityMapper::toTeacherResponse).toList();
    }

    @Transactional(readOnly = true)
    public TeacherResponse findById(Long id) {
        return EntityMapper.toTeacherResponse(getEntity(id));
    }

    @Transactional
    public TeacherResponse create(TeacherRequest r) {
        if (isBlank(r.username())) throw new BadRequestException("Username is required for a new teacher");
        if (isBlank(r.password())) throw new BadRequestException("Password is required for a new teacher");
        String username = r.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username already taken: " + username);
        }
        if (teacherRepository.existsByEmployeeNumber(r.employeeNumber().trim())) {
            throw new DuplicateResourceException("Employee number already exists: " + r.employeeNumber());
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(r.password()));
        user.setRole(Role.TEACHER);

        Teacher t = new Teacher();
        t.setUser(user);
        apply(t, r);
        return EntityMapper.toTeacherResponse(teacherRepository.save(t));
    }

    @Transactional
    public TeacherResponse update(Long id, TeacherRequest r) {
        Teacher t = getEntity(id);
        if (teacherRepository.existsByEmployeeNumberAndIdNot(r.employeeNumber().trim(), id)) {
            throw new DuplicateResourceException("Employee number already exists: " + r.employeeNumber());
        }
        User user = t.getUser();
        if (!isBlank(r.username()) && !r.username().trim().equals(user.getUsername())) {
            if (userRepository.existsByUsernameAndIdNot(r.username().trim(), user.getId())) {
                throw new DuplicateResourceException("Username already taken: " + r.username());
            }
            user.setUsername(r.username().trim());
        }
        if (!isBlank(r.password())) {
            user.setPassword(passwordEncoder.encode(r.password()));
        }
        apply(t, r);
        return EntityMapper.toTeacherResponse(teacherRepository.save(t));
    }

    @Transactional
    public void delete(Long id) {
        Teacher t = getEntity(id);
        if (assignmentRepository.existsByTeacher_Id(id)) {
            throw new BadRequestException("Remove this teacher's class/subject assignments before deleting the teacher");
        }
        teacherRepository.delete(t);
        teacherRepository.flush();
    }

    public Teacher getEntity(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id " + id));
    }

    private void apply(Teacher t, TeacherRequest r) {
        t.setEmployeeNumber(r.employeeNumber().trim());
        t.setFirstName(r.firstName().trim());
        t.setLastName(r.lastName().trim());
        t.setEmail(r.email());
        t.setPhone(r.phone());
        t.setDepartment(departmentService.getEntity(r.departmentId()));
    }

    private boolean isBlank(String v) {
        return v == null || v.isBlank();
    }
}
