package com.school.sms.service;

import com.school.sms.dto.AcademicYearRequest;
import com.school.sms.dto.AcademicYearResponse;
import com.school.sms.entity.AcademicYear;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.DuplicateResourceException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.AcademicYearRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AcademicYearService {

    private final AcademicYearRepository repository;
    
    public AcademicYearService(AcademicYearRepository repository) {
		super();
		this.repository = repository;
	}

	@Transactional(readOnly = true)
    public List<AcademicYearResponse> findAll() {
        return repository.findAll().stream().map(EntityMapper::toAcademicYearResponse).toList();
    }

    @Transactional(readOnly = true)
    public AcademicYearResponse findById(Long id) {
        return EntityMapper.toAcademicYearResponse(getEntity(id));
    }

    @Transactional
    public AcademicYearResponse create(AcademicYearRequest r) {
        if (repository.existsByNameIgnoreCase(r.name().trim())) {
            throw new DuplicateResourceException("Academic year already exists: " + r.name());
        }
        AcademicYear y = new AcademicYear();
        apply(y, r);
        return EntityMapper.toAcademicYearResponse(repository.save(y));
    }

    @Transactional
    public AcademicYearResponse update(Long id, AcademicYearRequest r) {
        AcademicYear y = getEntity(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(r.name().trim(), id)) {
            throw new DuplicateResourceException("Academic year already exists: " + r.name());
        }
        apply(y, r);
        return EntityMapper.toAcademicYearResponse(repository.save(y));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getEntity(id));
        repository.flush();
    }

    public AcademicYear getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found with id " + id));
    }

    private void apply(AcademicYear y, AcademicYearRequest r) {
        if (r.endDate().isBefore(r.startDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }
        y.setName(r.name().trim());
        y.setStartDate(r.startDate());
        y.setEndDate(r.endDate());
        boolean makeCurrent = Boolean.TRUE.equals(r.current());
        if (makeCurrent) {
            // only one academic year can be current
            repository.findAll().forEach(other -> other.setCurrent(false));
        }
        y.setCurrent(makeCurrent);
    }
}
