package com.taskportal.controller;

import com.taskportal.dto.Dto;
import com.taskportal.service.AiService;
import com.taskportal.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;
    private final AiService aiService;

    @GetMapping
    @Operation(summary = "Get all tasks (paginated, filterable)")
    public ResponseEntity<Dto.ApiResponse<Dto.PageResponse<Dto.TaskResponse>>> getTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority) {
        return ResponseEntity.ok(Dto.ApiResponse.success(
                taskService.getTasks(page, size, sortBy, direction, search, status, priority), "OK"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<Dto.ApiResponse<Dto.TaskResponse>> getTask(@PathVariable Long id) {
        return ResponseEntity.ok(Dto.ApiResponse.success(taskService.getTask(id), "OK"));
    }

    @PostMapping
    @Operation(summary = "Create a task manually")
    public ResponseEntity<Dto.ApiResponse<Dto.TaskResponse>> createTask(
            @Valid @RequestBody Dto.TaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Dto.ApiResponse.success(taskService.createTask(request), "Task created"));
    }

    @PostMapping("/ai-create")
    @Operation(summary = "Create a task with AI-generated details")
    public ResponseEntity<Dto.ApiResponse<Dto.TaskResponse>> createTaskWithAi(
            @Valid @RequestBody Dto.AiGenerateRequest request) {
        Dto.AiGenerateResponse aiResponse = aiService.generateTaskDetails(request.getTitle());
        Dto.TaskRequest taskReq = Dto.TaskRequest.builder().title(request.getTitle()).build();
        Dto.TaskResponse task = taskService.createTask(taskReq, aiResponse);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Dto.ApiResponse.success(task, "Task created with AI assistance"));
    }

    @PostMapping("/ai-suggest")
    @Operation(summary = "Get AI suggestions for a task title (preview, don't save)")
    public ResponseEntity<Dto.ApiResponse<Dto.AiGenerateResponse>> getAiSuggestion(
            @Valid @RequestBody Dto.AiGenerateRequest request) {
        Dto.AiGenerateResponse suggestion = aiService.generateTaskDetails(request.getTitle());
        return ResponseEntity.ok(Dto.ApiResponse.success(suggestion, "AI suggestion generated"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a task")
    public ResponseEntity<Dto.ApiResponse<Dto.TaskResponse>> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody Dto.TaskRequest request) {
        return ResponseEntity.ok(Dto.ApiResponse.success(taskService.updateTask(id, request), "Task updated"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<Dto.ApiResponse<Void>> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(Dto.ApiResponse.success(null, "Task deleted"));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get task count summary for dashboard")
    public ResponseEntity<Dto.ApiResponse<Dto.TaskSummaryResponse>> getSummary() {
        return ResponseEntity.ok(Dto.ApiResponse.success(taskService.getSummary(), "OK"));
    }
}
