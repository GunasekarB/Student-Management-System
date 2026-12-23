package com.school.sms.repository;

import com.school.sms.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MarkRepository extends JpaRepository<Mark, Long> {
    List<Mark> findByStudent_Id(Long studentId);
    List<Mark> findByAssignment_Id(Long assignmentId);
    List<Mark> findByAssignment_Teacher_Id(Long teacherId);
    boolean existsByAssignment_Id(Long assignmentId);
    boolean existsByStudent_IdAndAssignment_Id(Long studentId, Long assignmentId);
    long countByAssignment_Teacher_Id(Long teacherId);
    long countByStudent_Id(Long studentId);

    @Modifying
    @Query("delete from Mark m where m.student.id = :studentId")
    void deleteAllByStudentId(@Param("studentId") Long studentId);
}
