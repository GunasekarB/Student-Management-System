package com.school.sms.service;

import com.school.sms.dto.ClassRequest;
import com.school.sms.dto.ClassResponse;
import com.school.sms.entity.SchoolClass;
import com.school.sms.exception.DuplicateResourceException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.SchoolClassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassService {

    private final SchoolClassRepository repository;

    
    public ClassService(SchoolClassRepository repository) {
		super();
		this.repository = repository;
	}

	@Transactional(readOnly = true)
    public List<ClassResponse> findAll() {
        return repository.findAll().stream().map(EntityMapper::toClassResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClassResponse findById(Long id) {
        return EntityMapper.toClassResponse(getEntity(id));
    }

    @Transactional
    public ClassResponse create(ClassRequest r) {
        if (repository.existsByNameIgnoreCase(r.name().trim())) {
            throw new DuplicateResourceException("Class already exists: " + r.name());
        }
        SchoolClass c = new SchoolClass();
        apply(c, r);
        return EntityMapper.toClassResponse(repository.save(c));
    }

    @Transactional
    public ClassResponse update(Long id, ClassRequest r) {
        SchoolClass c = getEntity(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(r.name().trim(), id)) {
            throw new DuplicateResourceException("Class already exists: " + r.name());
        }
        apply(c, r);
        return EntityMapper.toClassResponse(repository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getEntity(id));
        repository.flush();
    }

    public SchoolClass getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id " + id));
    }

    private void apply(SchoolClass c, ClassRequest r) {
        c.setName(r.name().trim());
        c.setDescription(r.description());
    }
}
