package com.school.sms.repository;

import com.school.sms.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TeacherAssignmentRepository extends JpaRepository<TeacherAssignment, Long> {
    List<TeacherAssignment> findByTeacher_Id(Long teacherId);
    List<TeacherAssignment> findBySchoolClass_Id(Long classId);
    boolean existsByTeacher_Id(Long teacherId);
    boolean existsByTeacher_IdAndSubject_IdAndSchoolClass_Id(Long teacherId, Long subjectId, Long classId);
}
