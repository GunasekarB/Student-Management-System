package com.school.sms.service;

import com.school.sms.entity.Student;
import com.school.sms.entity.Teacher;
import com.school.sms.entity.User;
import com.school.sms.repository.StudentRepository;
import com.school.sms.repository.TeacherRepository;
import com.school.sms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/** Finds the logged-in user. The identity always comes from the session, never from the request. */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;

    
    public CurrentUserService(UserRepository userRepository, TeacherRepository teacherRepository,
			StudentRepository studentRepository) {
		super();
		this.userRepository = userRepository;
		this.teacherRepository = teacherRepository;
		this.studentRepository = studentRepository;
	}

	public User getUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("Not authenticated");
        }
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("Account no longer exists"));
    }

    public Teacher getTeacher() {
        return teacherRepository.findByUser_Id(getUser().getId())
                .orElseThrow(() -> new AccessDeniedException("No teacher profile for this account"));
    }

    public Student getStudent() {
        return studentRepository.findByUser_Id(getUser().getId())
                .orElseThrow(() -> new AccessDeniedException("No student profile for this account"));
    }
}
