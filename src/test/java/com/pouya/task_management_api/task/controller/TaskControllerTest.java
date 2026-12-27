package com.pouya.task_management_api.task.controller;
import com.pouya.task_management_api.task.TaskNotFoundException;
import com.pouya.task_management_api.task.dto.CreateTaskRequest;
import com.pouya.task_management_api.task.dto.TaskResponse;
import com.pouya.task_management_api.task.TaskStatus;
import com.pouya.task_management_api.task.TaskPriority;
import org.springframework.context.annotation.Import;
import com.pouya.task_management_api.PaginationConfig;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import com.pouya.task_management_api.task.TaskService;
import com.pouya.task_management_api.task.dto.UpdateTaskRequest;
import com.pouya.task_management_api.user.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        TaskController.class,
        UserTaskController.class
})

class TaskControllerTest {


    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;


    @Test
    void createTask_shouldReturnCreatedTask() throws Exception {

        // Arrange
        TaskResponse response = new TaskResponse(
                10L,
                "Spring Boot lernen",
                "REST API entwickeln",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 20),
                LocalDateTime.of(2026, 12, 16, 10, 0),
                1L
        );

        when(taskService.createTask(any(CreateTaskRequest.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/tasks")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "title": "Spring Boot lernen",
                                "description": "REST API entwickeln",
                                "status": "TODO",
                                "priority": "HIGH",
                                "dueDate": "2026-12-20",
                                "userId": 1
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Spring Boot lernen"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.userId").value(1));
    }

    @Test
    void createTask_shouldReturnBadRequest_whenTitleIsBlank() throws Exception {

        // Arrange & Act
        mockMvc.perform(post("/tasks")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "title": "",
                                "description": "REST API entwickeln",
                                "status": "TODO",
                                "priority": "HIGH",
                                "dueDate": "2026-12-20",
                                "userId": 1
                            }
                            """))

                // Assert
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());

        verifyNoInteractions(taskService);
    }

    @Test
    void getAllTasks_shouldReturnListOfTasks() throws Exception {

        // Arrange
        TaskResponse task1 = new TaskResponse(
                1L,
                "Java lernen",
                null,
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null,
                null,
                1L
        );

        TaskResponse task2 = new TaskResponse(
                2L,
                "Spring Boot lernen",
                null,
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                null,
                null,
                1L
        );

        Page<TaskResponse> taskPage = new PageImpl<>(
                List.of(task1, task2),
                PageRequest.of(0, 10),
                2
        );

        when(taskService.getAllTasks(any(Pageable.class)))
                .thenReturn(taskPage);

        // Act & Assert
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Java lernen"))
                .andExpect(jsonPath("$.content[1].title").value("Spring Boot lernen"))
                .andExpect(jsonPath("$.totalElements").value(2));

        verify(taskService).getAllTasks(any(Pageable.class));
    }

    @Test
    void getTaskById_shouldReturnTask_whenTaskExists() throws Exception {

        // Arrange
        TaskResponse response = new TaskResponse(
                10L,
                "Spring Boot lernen",
                "REST API entwickeln",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null,
                null,
                1L
        );

        when(taskService.getTaskById(10L))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/tasks/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Spring Boot lernen"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.userId").value(1));

        verify(taskService).getTaskById(10L);
    }

    @Test
    void getTaskById_shouldReturnNotFound_whenTaskDoesNotExist() throws Exception {

        // Arrange
        when(taskService.getTaskById(999L))
                .thenThrow(new TaskNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(get("/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Task with id 999 not found"))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(taskService).getTaskById(999L);
    }

    @Test
    void updateTask_shouldReturnUpdatedTask() throws Exception {

        // Arrange
        TaskResponse response = new TaskResponse(
                10L,
                "Spring Boot intensiv lernen",
                "REST API und Testing",
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                null,
                null,
                1L
        );

        when(taskService.updateTask(
                eq(10L),
                any(UpdateTaskRequest.class)
        )).thenReturn(response);

        // Act & Assert
        mockMvc.perform(put("/tasks/10")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "title": "Spring Boot intensiv lernen",
                                "description": "REST API und Testing",
                                "status": "IN_PROGRESS",
                                "priority": "HIGH",
                                "userId": 1
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title")
                        .value("Spring Boot intensiv lernen"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.priority").value("HIGH"));

        verify(taskService).updateTask(
                eq(10L),
                any(UpdateTaskRequest.class)
        );
    }

    @Test
    void updateTask_shouldReturnNotFound_whenTaskDoesNotExist() throws Exception {

        // Arrange
        when(taskService.updateTask(
                eq(999L),
                any(UpdateTaskRequest.class)
        )).thenThrow(new TaskNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(put("/tasks/999")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "title": "Neue Task",
                                "status": "TODO",
                                "priority": "HIGH",
                                "userId": 1
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void deleteTask_shouldReturnNoContent_whenTaskExists() throws Exception {

        // Arrange
        doNothing().when(taskService).deleteTask(10L);

        // Act & Assert
        mockMvc.perform(delete("/tasks/10"))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(10L);
    }

    @Test
    void deleteTask_shouldReturnNotFound_whenTaskDoesNotExist() throws Exception {

        // Arrange
        doThrow(new TaskNotFoundException(999L))
                .when(taskService).deleteTask(999L);

        // Act & Assert
        mockMvc.perform(delete("/tasks/999"))
                .andExpect(status().isNotFound())
                //.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
        verify(taskService).deleteTask(999L);
    }

    @Test
    void getTasksByUserId_shouldReturnTasks() throws Exception {

        // Arrange
        TaskResponse task1 = new TaskResponse(
                1L,
                "Java lernen",
                null,
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null,
                null,
                1L
        );

        TaskResponse task2 = new TaskResponse(
                2L,
                "Spring Boot lernen",
                null,
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                null,
                null,
                1L
        );

        when(taskService.getTasksByUserId(1L))
                .thenReturn(List.of(task1, task2));

        // Act & Assert
        mockMvc.perform(get("/users/1/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Java lernen"))
                .andExpect(jsonPath("$[1].title").value("Spring Boot lernen"));

        verify(taskService).getTasksByUserId(1L);
    }

    @Test
    void getTasksByUserId_shouldReturnNotFound_whenUserDoesNotExist() throws Exception {

        // Arrange
        when(taskService.getTasksByUserId(999L))
                .thenThrow(new UserNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(get("/users/999/tasks"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("User mit der ID 999 wurde nicht gefunden"))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(taskService).getTasksByUserId(999L);
    }

    @Test
    void getTasksByStatus_shouldReturnFilteredTasks() throws Exception {

        // Arrange
        TaskResponse task1 = new TaskResponse(
                1L,
                "Java lernen",
                null,
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null,
                null,
                1L
        );

        TaskResponse task2 = new TaskResponse(
                2L,
                "Spring Boot lernen",
                null,
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null,
                null,
                1L
        );

        when(taskService.getTasksByStatus(
                eq(TaskStatus.TODO),
                any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(task1, task2)));

        // Act & Assert
        mockMvc.perform(get("/tasks")
                        .param("status", "TODO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].status").value("TODO"))
                .andExpect(jsonPath("$.content[1].status").value("TODO"))
                .andExpect(jsonPath("$.totalElements").value(2));

        verify(taskService).getTasksByStatus(
                eq(TaskStatus.TODO),
                any(Pageable.class)
        );
    }

    @Test
    void getTasksByPriority_shouldReturnFilteredTasks() throws Exception {

        TaskResponse task = new TaskResponse(
                1L,
                "Spring Boot lernen",
                null,
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null,
                null,
                1L
        );

        when(taskService.getTasksByPriority(
                eq(TaskPriority.HIGH),
                any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(task)));

        mockMvc.perform(get("/tasks")
                        .param("priority", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].priority").value("HIGH"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(taskService).getTasksByPriority(
                eq(TaskPriority.HIGH),
                any(Pageable.class)
        );
    }

    @Test
    void getTasksByStatusAndPriority_shouldReturnFilteredTasks() throws Exception {

        TaskResponse task = new TaskResponse(
                1L,
                "Spring Boot lernen",
                null,
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null,
                null,
                1L
        );

        when(taskService.getTasksByStatusAndPriority(
                eq(TaskStatus.TODO),
                eq(TaskPriority.HIGH),
                any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(task)));

        mockMvc.perform(get("/tasks")
                        .param("status", "TODO")
                        .param("priority", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].status").value("TODO"))
                .andExpect(jsonPath("$.content[0].priority").value("HIGH"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(taskService).getTasksByStatusAndPriority(
                eq(TaskStatus.TODO),
                eq(TaskPriority.HIGH),
                any(Pageable.class)
        );
    }

    @Test
    void getTasks_shouldSortByTitleAscending() throws Exception {

        when(taskService.getAllTasks(any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/tasks")
                        .param("sortBy", "title")
                        .param("direction", "asc"))
                .andExpect(status().isOk());

        verify(taskService).getAllTasks(
                eq(PageRequest.of(
                        0,
                        10,
                        Sort.by(Sort.Direction.ASC, "title")
                ))
        );
    }

    @Test
    void getTasks_shouldSortByCreatedAtDescending() throws Exception {

        when(taskService.getAllTasks(any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/tasks")
                        .param("sortBy", "createdAt")
                        .param("direction", "desc"))
                .andExpect(status().isOk());

        verify(taskService).getAllTasks(
                eq(PageRequest.of(
                        0,
                        10,
                        Sort.by(Sort.Direction.DESC, "createdAt")
                ))
        );
    }

    @Test
    void getTasks_withNegativePage_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/tasks").param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTasks_withZeroSize_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/tasks").param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTasks_withSizeAbove100_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/tasks").param("size", "101"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTasks_withInvalidSortField_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/tasks").param("sortBy", "unknown"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTasks_withInvalidDirection_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/tasks").param("direction", "random"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTasks_withInvalidStatus_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/tasks")
                        .param("status", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(
                        "Invalid value for parameter 'status'"
                ));
    }

    @Test
    void getTasks_withInvalidPriority_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/tasks")
                        .param("priority", "URGENT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(
                        "Invalid value for parameter 'priority'"
                ));
    }

    @Test
    void createTask_withInvalidStatus_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(APPLICATION_JSON)
                        .content("""
                        {
                            "title": "Test",
                            "status": "ABC",
                            "priority": "HIGH",
                            "userId": 1
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Malformed or invalid request body"));

        verifyNoInteractions(taskService);
    }
}