package com.school.sms.repository;

import com.school.sms.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser_Id(Long userId);
    boolean existsByAdmissionNumber(String admissionNumber);
    boolean existsByAdmissionNumberAndIdNot(String admissionNumber, Long id);
    List<Student> findBySection_SchoolClass_Id(Long classId);
    long countBySection_SchoolClass_Id(Long classId);
}
