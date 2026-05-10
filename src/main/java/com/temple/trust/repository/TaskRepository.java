package com.temple.trust.repository;

import com.temple.trust.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("SELECT t FROM Task t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:q = '' OR LOWER(t.title) LIKE LOWER(CONCAT('%',:q,'%')))")
    Page<Task> filter(@Param("status") Task.TaskStatus status,
                      @Param("priority") Task.Priority priority,
                      @Param("q") String q,
                      Pageable pageable);
}
