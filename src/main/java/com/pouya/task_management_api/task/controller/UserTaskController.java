package com.pouya.task_management_api.task.controller;

import com.pouya.task_management_api.ApiErrorResponse;
import com.pouya.task_management_api.task.TaskService;
import com.pouya.task_management_api.task.dto.TaskResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Tasks")
@RestController
@RequestMapping("/users/{userId}/tasks")
public class UserTaskController {

    private final TaskService taskService;

    public UserTaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Operation(summary = "Get all tasks of a user")
    @ApiResponse(responseCode = "200", description = "Tasks returned", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid user ID",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "User not found",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @GetMapping
    public List<TaskResponse> getTasksByUserId(
            @PathVariable Long userId
    ) {
        return taskService.getTasksByUserId(userId);
    }
}