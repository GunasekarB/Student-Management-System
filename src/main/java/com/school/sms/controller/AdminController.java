package com.school.sms.controller;

import com.school.sms.dto.AdminDashboardResponse;
import com.school.sms.dto.MarkResponse;
import com.school.sms.service.AdminDashboardService;
import com.school.sms.service.MarkService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminDashboardService dashboardService;
    private final MarkService markService;

    
    public AdminController(AdminDashboardService dashboardService, MarkService markService) {
		super();
		this.dashboardService = dashboardService;
		this.markService = markService;
	}

	@GetMapping("/dashboard")
    public AdminDashboardResponse dashboard() {
        return dashboardService.stats();
    }

    /** Admin can view every student's marks (read-only). */
    @GetMapping("/marks")
    public List<MarkResponse> allMarks() {
        return markService.findAll();
    }
}
