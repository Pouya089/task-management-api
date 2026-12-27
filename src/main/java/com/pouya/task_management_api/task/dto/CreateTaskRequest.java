package com.pouya.task_management_api.task.dto;

import com.pouya.task_management_api.task.TaskPriority;
import com.pouya.task_management_api.task.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

public class CreateTaskRequest {

    @Schema(example = "Prepare application documents")
    @NotBlank
    private String title;

    @Schema(example = "Update CV and write cover letter")
    private String description;

    @Schema(example = "TODO")
    @NotNull
    private TaskStatus status;

    @Schema(example = "HIGH")
    @NotNull
    private TaskPriority priority;

    @Schema(example = "2027-01-31")
    private LocalDate dueDate;

    @Schema(description = "ID of an existing user", example = "1")
    @NotNull
    private Long userId;

    public CreateTaskRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }




}