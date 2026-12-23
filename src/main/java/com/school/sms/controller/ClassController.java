package com.school.sms.controller;

import com.school.sms.dto.ClassRequest;
import com.school.sms.dto.ClassResponse;
import com.school.sms.service.ClassService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/classes")
@RequiredArgsConstructor
public class ClassController {

    private final ClassService service;
  
    public ClassController(ClassService service) {
		super();
		this.service = service;
	}

	@GetMapping
    public List<ClassResponse> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ClassResponse getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClassResponse create(@Valid @RequestBody ClassRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ClassResponse update(@PathVariable Long id, @Valid @RequestBody ClassRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
