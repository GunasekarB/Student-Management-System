package com.school.sms.repository;

import com.school.sms.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SectionRepository extends JpaRepository<Section, Long> {
    List<Section> findBySchoolClass_Id(Long classId);
    boolean existsBySchoolClass_IdAndNameIgnoreCase(Long classId, String name);
    boolean existsBySchoolClass_IdAndNameIgnoreCaseAndIdNot(Long classId, String name, Long id);
}
