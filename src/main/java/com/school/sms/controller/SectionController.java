package com.school.sms.controller;

import com.school.sms.dto.SectionRequest;
import com.school.sms.dto.SectionResponse;
import com.school.sms.service.SectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/sections")
@RequiredArgsConstructor
public class SectionController {

    private final SectionService service;

    
    public SectionController(SectionService service) {
		super();
		this.service = service;
	}

	@GetMapping
    public List<SectionResponse> getAll(@RequestParam(required = false) Long classId) {
        return service.findAll(classId);
    }

    @GetMapping("/{id}")
    public SectionResponse getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SectionResponse create(@Valid @RequestBody SectionRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public SectionResponse update(@PathVariable Long id, @Valid @RequestBody SectionRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
