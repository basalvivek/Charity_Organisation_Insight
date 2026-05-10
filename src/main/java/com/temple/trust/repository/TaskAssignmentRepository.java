package com.temple.trust.repository;

import com.temple.trust.entity.TaskAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskAssignmentRepository extends JpaRepository<TaskAssignment, Long> {

    @Query("SELECT a FROM TaskAssignment a JOIN FETCH a.member WHERE a.task.id = :taskId")
    List<TaskAssignment> findByTaskId(@Param("taskId") Long taskId);

    void deleteByTaskId(Long taskId);
}
