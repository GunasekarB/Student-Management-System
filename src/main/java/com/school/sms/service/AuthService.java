package com.school.sms.service;

import com.school.sms.dto.CurrentUserResponse;
import com.school.sms.dto.LoginRequest;
import com.school.sms.entity.User;
import com.school.sms.repository.StudentRepository;
import com.school.sms.repository.TeacherRepository;
import com.school.sms.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    
    public AuthService(AuthenticationManager authenticationManager, UserRepository userRepository,
			TeacherRepository teacherRepository, StudentRepository studentRepository) {
		super();
		this.authenticationManager = authenticationManager;
		this.userRepository = userRepository;
		this.teacherRepository = teacherRepository;
		this.studentRepository = studentRepository;
	}

	public CurrentUserResponse login(LoginRequest r, HttpServletRequest request, HttpServletResponse response) {
        // Throws BadCredentialsException when the username/password (BCrypt check) is wrong
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(r.username().trim(), r.password()));

        if (request.getSession(false) != null) {
            request.changeSessionId();   // protects against session fixation
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);   // keeps the login in the HTTP session
        return describe(auth.getName());
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse describe(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        String display = switch (user.getRole()) {
            case ADMIN -> "Administrator";
            case TEACHER -> teacherRepository.findByUser_Id(user.getId())
                    .map(t -> t.getFirstName() + " " + t.getLastName()).orElse(user.getUsername());
            case STUDENT -> studentRepository.findByUser_Id(user.getId())
                    .map(s -> s.getFirstName() + " " + s.getLastName()).orElse(user.getUsername());
        };
        String home = switch (user.getRole()) {
            case ADMIN -> "/admin/dashboard.html";
            case TEACHER -> "/teacher/dashboard.html";
            case STUDENT -> "/student/dashboard.html";
        };
        return new CurrentUserResponse(user.getId(), user.getUsername(), user.getRole().name(), display, home);
    }
}
