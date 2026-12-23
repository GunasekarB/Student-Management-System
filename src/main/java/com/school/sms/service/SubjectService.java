package com.school.sms.service;

import com.school.sms.dto.SubjectRequest;
import com.school.sms.dto.SubjectResponse;
import com.school.sms.entity.Subject;
import com.school.sms.exception.DuplicateResourceException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository repository;
    private final DepartmentService departmentService;

    
    public SubjectService(SubjectRepository repository, DepartmentService departmentService) {
		super();
		this.repository = repository;
		this.departmentService = departmentService;
	}

	@Transactional(readOnly = true)
    public List<SubjectResponse> findAll() {
        return repository.findAll().stream().map(EntityMapper::toSubjectResponse).toList();
    }

    @Transactional(readOnly = true)
    public SubjectResponse findById(Long id) {
        return EntityMapper.toSubjectResponse(getEntity(id));
    }

    @Transactional
    public SubjectResponse create(SubjectRequest r) {
        if (repository.existsByCodeIgnoreCase(r.code().trim())) {
            throw new DuplicateResourceException("Subject code already exists: " + r.code());
        }
        Subject s = new Subject();
        apply(s, r);
        return EntityMapper.toSubjectResponse(repository.save(s));
    }

    @Transactional
    public SubjectResponse update(Long id, SubjectRequest r) {
        Subject s = getEntity(id);
        if (repository.existsByCodeIgnoreCaseAndIdNot(r.code().trim(), id)) {
            throw new DuplicateResourceException("Subject code already exists: " + r.code());
        }
        apply(s, r);
        return EntityMapper.toSubjectResponse(repository.save(s));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getEntity(id));
        repository.flush();
    }

    public Subject getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id " + id));
    }

    private void apply(Subject s, SubjectRequest r) {
        s.setName(r.name().trim());
        s.setCode(r.code().trim().toUpperCase());
        s.setDepartment(departmentService.getEntity(r.departmentId()));
    }
}
