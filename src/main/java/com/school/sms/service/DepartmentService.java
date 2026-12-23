package com.school.sms.service;

import com.school.sms.dto.DepartmentRequest;
import com.school.sms.dto.DepartmentResponse;
import com.school.sms.entity.Department;
import com.school.sms.exception.DuplicateResourceException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository repository;

    
    public DepartmentService(DepartmentRepository repository) {
		super();
		this.repository = repository;
	}

	@Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return repository.findAll().stream().map(EntityMapper::toDepartmentResponse).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findById(Long id) {
        return EntityMapper.toDepartmentResponse(getEntity(id));
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest r) {
        if (repository.existsByNameIgnoreCase(r.name().trim())) {
            throw new DuplicateResourceException("Department already exists: " + r.name());
        }
        Department d = new Department();
        apply(d, r);
        return EntityMapper.toDepartmentResponse(repository.save(d));
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest r) {
        Department d = getEntity(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(r.name().trim(), id)) {
            throw new DuplicateResourceException("Department already exists: " + r.name());
        }
        apply(d, r);
        return EntityMapper.toDepartmentResponse(repository.save(d));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getEntity(id));
        repository.flush();
    }

    public Department getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + id));
    }

    private void apply(Department d, DepartmentRequest r) {
        d.setName(r.name().trim());
        d.setDescription(r.description());
    }
}
