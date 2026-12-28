package com.pouya.task_management_api.task.controller;

import com.pouya.task_management_api.ApiErrorResponse;
import com.pouya.task_management_api.task.TaskPriority;
import com.pouya.task_management_api.task.TaskService;
import com.pouya.task_management_api.task.TaskStatus;
import com.pouya.task_management_api.task.dto.CreateTaskRequest;
import com.pouya.task_management_api.task.dto.TaskResponse;
import com.pouya.task_management_api.task.dto.UpdateTaskRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@Tag(name = "Tasks", description = "Manage tasks with pagination, sorting and filtering")
@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "title",
            "dueDate",
            "createdAt",
            "priority",
            "status"
    );

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Operation(summary = "Create a task")
    @ApiResponse(responseCode = "201", description = "Task created", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request body",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "User not found",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(
            @Valid @RequestBody CreateTaskRequest request
    ) {
        return taskService.createTask(request);
    }

    @Operation(summary = "Get a task by ID")
    @ApiResponse(responseCode = "200", description = "Task found", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid ID",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Task not found",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @GetMapping("/{id}")
    public TaskResponse getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    @Operation(summary = "Update a task")
    @ApiResponse(responseCode = "200", description = "Task updated", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid ID or request body",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Task or user not found",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @PutMapping("/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request
    ) {
        return taskService.updateTask(id, request);
    }

    @Operation(summary = "Delete a task")
    @ApiResponse(responseCode = "204", description = "Task deleted")
    @ApiResponse(responseCode = "400", description = "Invalid ID",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Task not found",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

    @Operation(summary = "Get tasks", description = "Returns a page of tasks, optionally filtered and sorted")
    @ApiResponse(responseCode = "200", description = "Tasks returned", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid query parameter",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @GetMapping
    public Page<TaskResponse> getTasks(
            @Parameter(description = "Filter by status")
            @RequestParam(required = false) TaskStatus status,
            @Parameter(description = "Filter by priority")
            @RequestParam(required = false) TaskPriority priority,
            @Parameter(description = "Page number, starting at 0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size, 1 to 100")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field: id, title, dueDate, createdAt, priority or status")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction: asc or desc")
            @RequestParam(defaultValue = "desc") String direction
    ) {
        if (page < 0) {
            throw new IllegalArgumentException("Page must be greater than or equal to 0");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort field: " + sortBy);
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException("Direction must be 'asc' or 'desc'");
        }

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);

        Sort sort = sortBy.equals("priority")
                ? Sort.by(sortDirection, "priorityRank").and(Sort.by("id"))
                : Sort.by(sortDirection, sortBy);

        Pageable pageable = PageRequest.of(page, size, sort);

        if (status != null && priority != null) {
            return taskService.getTasksByStatusAndPriority(
                    status, priority, pageable
            );
        }

        if (status != null) {
            return taskService.getTasksByStatus(status, pageable);
        }

        if (priority != null) {
            return taskService.getTasksByPriority(priority, pageable);
        }

        return taskService.getAllTasks(pageable);
    }
}