package com.school.sms.service;

import com.school.sms.dto.SectionRequest;
import com.school.sms.dto.SectionResponse;
import com.school.sms.entity.SchoolClass;
import com.school.sms.entity.Section;
import com.school.sms.exception.DuplicateResourceException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SectionService {

    private final SectionRepository repository;
    private final ClassService classService;

    
    public SectionService(SectionRepository repository, ClassService classService) {
		super();
		this.repository = repository;
		this.classService = classService;
	}

	@Transactional(readOnly = true)
    public List<SectionResponse> findAll(Long classId) {
        List<Section> sections = classId == null ? repository.findAll() : repository.findBySchoolClass_Id(classId);
        return sections.stream().map(EntityMapper::toSectionResponse).toList();
    }

    @Transactional(readOnly = true)
    public SectionResponse findById(Long id) {
        return EntityMapper.toSectionResponse(getEntity(id));
    }

    @Transactional
    public SectionResponse create(SectionRequest r) {
        SchoolClass cls = classService.getEntity(r.classId());
        if (repository.existsBySchoolClass_IdAndNameIgnoreCase(cls.getId(), r.name().trim())) {
            throw new DuplicateResourceException("Section " + r.name() + " already exists in " + cls.getName());
        }
        Section s = new Section();
        s.setName(r.name().trim());
        s.setSchoolClass(cls);
        return EntityMapper.toSectionResponse(repository.save(s));
    }

    @Transactional
    public SectionResponse update(Long id, SectionRequest r) {
        Section s = getEntity(id);
        SchoolClass cls = classService.getEntity(r.classId());
        if (repository.existsBySchoolClass_IdAndNameIgnoreCaseAndIdNot(cls.getId(), r.name().trim(), id)) {
            throw new DuplicateResourceException("Section " + r.name() + " already exists in " + cls.getName());
        }
        s.setName(r.name().trim());
        s.setSchoolClass(cls);
        return EntityMapper.toSectionResponse(repository.save(s));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getEntity(id));
        repository.flush();
    }

    public Section getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found with id " + id));
    }
}
