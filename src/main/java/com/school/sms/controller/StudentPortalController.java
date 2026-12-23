package com.school.sms.controller;

import com.school.sms.dto.*;
import com.school.sms.service.StudentPortalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentPortalController {

    private final StudentPortalService portalService;

    
    public StudentPortalController(StudentPortalService portalService) {
		super();
		this.portalService = portalService;
	}

	@GetMapping("/dashboard")
    public StudentDashboardResponse dashboard() {
        return portalService.dashboard();
    }

    @GetMapping("/profile")
    public StudentResponse profile() {
        return portalService.profile();
    }

    @GetMapping("/subjects")
    public List<AssignmentResponse> subjects() {
        return portalService.subjects();
    }

    @GetMapping("/marks")
    public StudentMarksSummary marks() {
        return portalService.marks();
    }
}
