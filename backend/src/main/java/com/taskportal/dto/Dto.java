package com.taskportal.dto;

import com.taskportal.entity.Task;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Dto {

    // Auth
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RegisterRequest {
        @NotBlank @Size(min = 3, max = 50)
        private String username;
        @NotBlank @Email
        private String email;
        @NotBlank @Size(min = 6)
        private String password;
        private String fullName;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LoginRequest {
        @NotBlank private String usernameOrEmail;
        @NotBlank private String password;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AuthResponse {
        private String token;
        private String tokenType;
        private Long userId;
        private String username;
        private String email;
        private String fullName;
        private String role;
    }

    // Task
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TaskRequest {
        @NotBlank @Size(max = 200)
        private String title;
        private String description;
        private Task.Priority priority;
        private Task.Status status;
        private LocalDate dueDate;
        private Double estimatedHours;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TaskResponse {
        private Long id;
        private String title;
        private String description;
        private Task.Priority priority;
        private Task.Status status;
        private LocalDate dueDate;
        private Double estimatedHours;
        private Boolean aiGenerated;
        private String blockchainHash;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Long userId;
        private String username;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TaskSummaryResponse {
        private long totalTasks;
        private long todoTasks;
        private long inProgressTasks;
        private long doneTasks;
    }

    // AI
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AiGenerateRequest {
        @NotBlank private String title;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AiGenerateResponse {
        private String description;
        private Task.Priority priority;
        private Double estimatedHours;
        private boolean aiPowered;
    }

    // Generic
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;

        public static <T> ApiResponse<T> success(T data, String message) {
            return ApiResponse.<T>builder().success(true).message(message).data(data).build();
        }
        public static <T> ApiResponse<T> error(String message) {
            return ApiResponse.<T>builder().success(false).message(message).build();
        }
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PageResponse<T> {
        private List<T> content;
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;
        private boolean last;
    }
}
