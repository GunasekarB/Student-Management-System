package com.school.sms.controller;

import com.school.sms.dto.*;
import com.school.sms.service.MarkService;
import com.school.sms.service.TeacherPortalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherPortalController {

    private final TeacherPortalService portalService;
    private final MarkService markService;

    public TeacherPortalController(TeacherPortalService portalService, MarkService markService) {
		super();
		this.portalService = portalService;
		this.markService = markService;
	}

	@GetMapping("/dashboard")
    public TeacherDashboardResponse dashboard() {
        return portalService.dashboard();
    }

    @GetMapping("/assignments")
    public List<AssignmentResponse> myAssignments() {
        return portalService.myAssignments();
    }

    @GetMapping("/assignments/{assignmentId}/students")
    public List<StudentSummaryResponse> students(@PathVariable Long assignmentId) {
        return portalService.studentsOf(assignmentId);
    }

    @GetMapping("/assignments/{assignmentId}/marks")
    public List<MarkResponse> marksOfAssignment(@PathVariable Long assignmentId) {
        return portalService.marksOf(assignmentId);
    }

    @GetMapping("/marks")
    public List<MarkResponse> myMarks() {
        return portalService.myMarks();
    }

    @PostMapping("/marks")
    @ResponseStatus(HttpStatus.CREATED)
    public MarkResponse enterMarks(@Valid @RequestBody MarkRequest request) {
        return markService.create(request);
    }

    @PutMapping("/marks/{id}")
    public MarkResponse updateMarks(@PathVariable Long id, @Valid @RequestBody MarkUpdateRequest request) {
        return markService.update(id, request);
    }

    @PatchMapping("/marks/{id}")
    public MarkResponse patchMarks(@PathVariable Long id, @Valid @RequestBody MarkPatchRequest request) {
        return markService.patch(id, request);
    }
}
