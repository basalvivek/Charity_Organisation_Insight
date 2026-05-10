package com.temple.trust.service;

import com.temple.trust.entity.*;
import com.temple.trust.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskAssignmentRepository assignmentRepository;
    private final TaskProgressRepository progressRepository;
    private final MemberRepository memberRepository;

    public Page<Task> findAll(String status, String priority, String q, Pageable pageable) {
        Task.TaskStatus ts = (status != null && !status.isBlank()) ? Task.TaskStatus.valueOf(status) : null;
        Task.Priority tp = (priority != null && !priority.isBlank()) ? Task.Priority.valueOf(priority) : null;
        String search = (q != null && !q.isBlank()) ? q.trim() : ""; // empty string = no filter
        return taskRepository.filter(ts, tp, search, pageable);
    }

    public Task findById(Long id) {
        return taskRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
    }

    public List<TaskAssignment> getAssignments(Long taskId) {
        return assignmentRepository.findByTaskId(taskId);
    }

    public List<TaskProgress> getProgress(Long taskId) {
        return progressRepository.findByTaskIdOrderByUpdatedAtDesc(taskId);
    }

    // EC and Volunteer members only
    public List<Member> getAssignableMembers() {
        return memberRepository.findAll().stream()
            .filter(m -> m.getStatus() == Member.MemberStatus.ACTIVE &&
                         (m.getMemberType() == Member.MemberType.EC_MEMBER ||
                          m.getMemberType() == Member.MemberType.VOLUNTEER))
            .toList();
    }

    @Transactional
    public Task save(Task task) {
        Task saved = taskRepository.save(task);
        log.info("Task saved: {}", saved.getTitle());
        return saved;
    }

    @Transactional
    public void update(Long id, Task form) {
        Task t = findById(id);
        t.setTitle(form.getTitle());
        t.setDescription(form.getDescription());
        t.setPriority(form.getPriority());
        t.setStatus(form.getStatus());
        t.setTargetDate(form.getTargetDate());
        taskRepository.save(t);
        log.info("Task updated: {}", id);
    }

    @Transactional
    public void addAssignment(Long taskId, Long memberId, TaskAssignment form) {
        Task task = findById(taskId);
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        form.setTask(task);
        form.setMember(member);
        assignmentRepository.save(form);
        log.info("Task {} assigned to {}", taskId, member.getFullName());
    }

    @Transactional
    public void deleteAssignment(Long assignmentId) {
        assignmentRepository.deleteById(assignmentId);
    }

    @Transactional
    public void addProgress(Long taskId, TaskProgress form, String username) {
        Task task = findById(taskId);
        form.setTask(task);
        form.setUpdatedBy(username);
        progressRepository.save(form);
        log.info("Progress added to task {}: {}%", taskId, form.getProgressPercent());
    }

    @Transactional
    public void delete(Long id) {
        progressRepository.deleteByTaskId(id);
        assignmentRepository.deleteByTaskId(id);
        taskRepository.deleteById(id);
        log.info("Task deleted: {}", id);
    }
}
