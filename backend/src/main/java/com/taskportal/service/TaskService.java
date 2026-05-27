package com.taskportal.service;

import com.taskportal.dto.Dto;
import com.taskportal.entity.Task;
import com.taskportal.entity.User;
import com.taskportal.exception.ResourceNotFoundException;
import com.taskportal.repository.TaskRepository;
import com.taskportal.repository.UserRepository;
import com.taskportal.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final BlockchainService blockchainService;

    private User getCurrentUser() {
        UserPrincipal p = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findByUsername(p.getUsername()).orElseThrow();
    }

    @Transactional
    public Dto.TaskResponse createTask(Dto.TaskRequest req) {
        return createTask(req, null);
    }

    @Transactional
    public Dto.TaskResponse createTask(Dto.TaskRequest req, Dto.AiGenerateResponse ai) {
        User user = getCurrentUser();
        Task task = Task.builder()
                .title(req.getTitle())
                .description(ai != null ? ai.getDescription() : req.getDescription())
                .priority(ai != null ? ai.getPriority() : (req.getPriority() != null ? req.getPriority() : Task.Priority.MEDIUM))
                .status(req.getStatus() != null ? req.getStatus() : Task.Status.TODO)
                .dueDate(req.getDueDate())
                .estimatedHours(ai != null ? ai.getEstimatedHours() : req.getEstimatedHours())
                .aiGenerated(ai != null)
                .user(user)
                .build();
        task.setBlockchainHash(blockchainService.generateHash(task));
        return toResponse(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public Dto.PageResponse<Dto.TaskResponse> getTasks(int page, int size, String sortBy,
                                                        String dir, String search, String status, String priority) {
        User user = getCurrentUser();
        Sort sort = dir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Task> taskPage;
        if (search != null && !search.isBlank()) {
            taskPage = taskRepository.searchByUserAndKeyword(user, search.trim(), pageable);
        } else if (status != null && !status.isBlank()) {
            taskPage = taskRepository.findByUserAndStatus(user, Task.Status.valueOf(status), pageable);
        } else if (priority != null && !priority.isBlank()) {
            taskPage = taskRepository.findByUserAndPriority(user, Task.Priority.valueOf(priority), pageable);
        } else {
            taskPage = taskRepository.findByUser(user, pageable);
        }

        List<Dto.TaskResponse> content = taskPage.getContent().stream().map(this::toResponse).toList();
        return Dto.PageResponse.<Dto.TaskResponse>builder()
                .content(content).page(taskPage.getNumber()).size(taskPage.getSize())
                .totalElements(taskPage.getTotalElements()).totalPages(taskPage.getTotalPages())
                .last(taskPage.isLast()).build();
    }

    @Transactional(readOnly = true)
    public Dto.TaskResponse getTask(Long id) {
        return toResponse(taskRepository.findByIdAndUser(id, getCurrentUser())
                .orElseThrow(() -> new ResourceNotFoundException("Task", id)));
    }

    @Transactional
    public Dto.TaskResponse updateTask(Long id, Dto.TaskRequest req) {
        Task task = taskRepository.findByIdAndUser(id, getCurrentUser())
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        if (req.getTitle() != null) task.setTitle(req.getTitle());
        if (req.getDescription() != null) task.setDescription(req.getDescription());
        if (req.getPriority() != null) task.setPriority(req.getPriority());
        if (req.getStatus() != null) task.setStatus(req.getStatus());
        if (req.getDueDate() != null) task.setDueDate(req.getDueDate());
        if (req.getEstimatedHours() != null) task.setEstimatedHours(req.getEstimatedHours());
        task.setBlockchainHash(blockchainService.generateHash(task));
        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id) {
        Task task = taskRepository.findByIdAndUser(id, getCurrentUser())
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        taskRepository.delete(task);
    }

    @Transactional(readOnly = true)
    public Dto.TaskSummaryResponse getSummary() {
        User user = getCurrentUser();
        return Dto.TaskSummaryResponse.builder()
                .totalTasks(taskRepository.countByUserAndStatus(user, Task.Status.TODO)
                        + taskRepository.countByUserAndStatus(user, Task.Status.IN_PROGRESS)
                        + taskRepository.countByUserAndStatus(user, Task.Status.DONE))
                .todoTasks(taskRepository.countByUserAndStatus(user, Task.Status.TODO))
                .inProgressTasks(taskRepository.countByUserAndStatus(user, Task.Status.IN_PROGRESS))
                .doneTasks(taskRepository.countByUserAndStatus(user, Task.Status.DONE))
                .build();
    }

    private Dto.TaskResponse toResponse(Task t) {
        return Dto.TaskResponse.builder()
                .id(t.getId()).title(t.getTitle()).description(t.getDescription())
                .priority(t.getPriority()).status(t.getStatus()).dueDate(t.getDueDate())
                .estimatedHours(t.getEstimatedHours()).aiGenerated(t.getAiGenerated())
                .blockchainHash(t.getBlockchainHash()).createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt()).userId(t.getUser().getId())
                .username(t.getUser().getUsername()).build();
    }
}
