package com.temple.trust.repository;

import com.temple.trust.entity.TaskProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskProgressRepository extends JpaRepository<TaskProgress, Long> {

    List<TaskProgress> findByTaskIdOrderByUpdatedAtDesc(Long taskId);

    void deleteByTaskId(Long taskId);
}
