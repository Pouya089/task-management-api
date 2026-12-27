package com.pouya.task_management_api.task;
import com.pouya.task_management_api.task.dto.CreateTaskRequest;
import com.pouya.task_management_api.task.dto.TaskResponse;
import com.pouya.task_management_api.task.dto.UpdateTaskRequest;
import com.pouya.task_management_api.user.User;
import com.pouya.task_management_api.user.UserNotFoundException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import com.pouya.task_management_api.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskService taskService;


    @Test
    void createTask_shouldReturnTaskResponse() {

        // Arrange
        User user = new User();
        user.setId(1L);

        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Spring Boot lernen");
        request.setDescription("REST API entwickeln");
        request.setStatus(TaskStatus.TODO);
        request.setPriority(TaskPriority.HIGH);
        request.setUserId(1L);

        Task savedTask = new Task();
        savedTask.setId(10L);
        savedTask.setTitle("Spring Boot lernen");
        savedTask.setUser(user);

        TaskResponse expectedResponse = new TaskResponse(
                10L,
                "Spring Boot lernen",
                "REST API entwickeln",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null,
                null,
                1L
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(taskRepository.save(any(Task.class)))
                .thenReturn(savedTask);

        when(taskMapper.toResponse(savedTask))
                .thenReturn(expectedResponse);

        // Act
        TaskResponse result = taskService.createTask(request);

        // Assert
        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getTitle()).isEqualTo("Spring Boot lernen");
        assertThat(result.getUserId()).isEqualTo(1L);

        verify(userRepository).findById(1L);
        verify(taskRepository).save(any(Task.class));
        verify(taskMapper).toResponse(savedTask);
    }

    @Test
    void createTask_shouldThrowException_whenUserNotFound() {

        // Arrange
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("Spring Boot lernen");
        request.setStatus(TaskStatus.TODO);
        request.setPriority(TaskPriority.HIGH);
        request.setUserId(999L);

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.createTask(request))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User mit der ID 999 wurde nicht gefunden");

        verify(userRepository).findById(999L);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void getAllTasks_shouldReturnListOfTasks() {

        // Arrange
        User user = new User();
        user.setId(1L);

        Task task1 = new Task();
        task1.setId(1L);
        task1.setTitle("Java lernen");
        task1.setUser(user);

        Task task2 = new Task();
        task2.setId(2L);
        task2.setTitle("Spring Boot lernen");
        task2.setUser(user);

        TaskResponse response1 = new TaskResponse(
                1L, "Java lernen", null, TaskStatus.TODO,
                TaskPriority.MEDIUM, null, null, 1L
        );

        TaskResponse response2 = new TaskResponse(
                2L, "Spring Boot lernen", null, TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH, null, null, 1L
        );

        when(taskRepository.findAll())
                .thenReturn(List.of(task1, task2));

        when(taskMapper.toResponse(task1)).thenReturn(response1);
        when(taskMapper.toResponse(task2)).thenReturn(response2);

        // Act
        List<TaskResponse> result = taskService.getAllTasks();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("Java lernen");
        assertThat(result.get(1).getTitle()).isEqualTo("Spring Boot lernen");

        verify(taskRepository).findAll();
        verify(taskMapper, times(2)).toResponse(any(Task.class));
    }

    @Test
    void getTaskById_shouldReturnTask_whenTaskExists() {

        // Arrange
        User user = new User();
        user.setId(1L);

        Task task = new Task();
        task.setId(10L);
        task.setTitle("Spring Boot lernen");
        task.setUser(user);

        TaskResponse response = new TaskResponse(
                10L,
                "Spring Boot lernen",
                null,
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null,
                null,
                1L
        );

        when(taskRepository.findById(10L))
                .thenReturn(Optional.of(task));

        when(taskMapper.toResponse(task))
                .thenReturn(response);

        // Act
        TaskResponse result = taskService.getTaskById(10L);

        // Assert
        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getTitle()).isEqualTo("Spring Boot lernen");
        assertThat(result.getUserId()).isEqualTo(1L);

        verify(taskRepository).findById(10L);
        verify(taskMapper).toResponse(task);
    }

    @Test
    void getTaskById_shouldThrowException_whenTaskNotFound() {

        // Arrange
        when(taskRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.getTaskById(999L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task with id 999 not found");

        verify(taskRepository).findById(999L);
        verify(taskMapper, never()).toResponse(any(Task.class));
    }

    @Test
    void updateTask_shouldReturnUpdatedTask() {

        // Arrange
        User user = new User();
        user.setId(1L);

        Task existingTask = new Task();
        existingTask.setId(10L);
        existingTask.setTitle("Java lernen");
        existingTask.setUser(user);

        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("Spring Boot lernen");
        request.setDescription("REST API entwickeln");
        request.setStatus(TaskStatus.IN_PROGRESS);
        request.setPriority(TaskPriority.HIGH);
        request.setUserId(1L);

        TaskResponse response = new TaskResponse(
                10L,
                "Spring Boot lernen",
                "REST API entwickeln",
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                null,
                null,
                1L
        );

        when(taskRepository.findById(10L))
                .thenReturn(Optional.of(existingTask));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(taskRepository.save(existingTask))
                .thenReturn(existingTask);

        when(taskMapper.toResponse(existingTask))
                .thenReturn(response);

        // Act
        TaskResponse result = taskService.updateTask(10L, request);

        // Assert
        assertThat(result.getTitle()).isEqualTo("Spring Boot lernen");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(result.getPriority()).isEqualTo(TaskPriority.HIGH);

        verify(taskRepository).findById(10L);
        verify(userRepository).findById(1L);
        verify(taskRepository).save(existingTask);
    }

    @Test
    void updateTask_shouldThrowException_whenUserNotFound() {

        // Arrange
        Task task = new Task();
        task.setId(10L);

        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setUserId(999L);

        when(taskRepository.findById(10L))
                .thenReturn(Optional.of(task));

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.updateTask(10L, request))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User mit der ID 999 wurde nicht gefunden");

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void deleteTask_shouldDeleteTask_whenTaskExists() {

        // Arrange
        Task task = new Task();
        task.setId(10L);

        when(taskRepository.findById(10L))
                .thenReturn(Optional.of(task));

        // Act
        taskService.deleteTask(10L);

        // Assert
        verify(taskRepository).findById(10L);
        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTask_shouldThrowException_whenTaskNotFound() {

        // Arrange
        when(taskRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.deleteTask(999L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task with id 999 not found");

        verify(taskRepository, never()).delete(any(Task.class));
    }

    @Test
    void getTasksByUserId_shouldReturnTasksForUser() {

        // Arrange
        User user = new User();
        user.setId(1L);

        Task task = new Task();
        task.setId(10L);
        task.setTitle("Java lernen");
        task.setUser(user);

        TaskResponse response = new TaskResponse(
                10L,
                "Java lernen",
                null,
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null,
                null,
                1L
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(taskRepository.findByUserId(1L))
                .thenReturn(List.of(task));

        when(taskMapper.toResponse(task))
                .thenReturn(response);

        // Act
        List<TaskResponse> result = taskService.getTasksByUserId(1L);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Java lernen");
        assertThat(result.get(0).getUserId()).isEqualTo(1L);

        verify(userRepository).findById(1L);
        verify(taskRepository).findByUserId(1L);
    }

    @Test
    void getTasksByUserId_shouldThrowException_whenUserNotFound() {

        // Arrange
        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.getTasksByUserId(999L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User mit der ID 999 wurde nicht gefunden");

        verify(taskRepository, never()).findByUserId(anyLong());
    }

    @Test
    void getAllTasks_shouldReturnPaginatedTasks() {

        // Arrange
        User user = new User();
        user.setId(1L);

        Task task = new Task();
        task.setId(1L);
        task.setTitle("Spring Boot lernen");
        task.setUser(user);

        TaskResponse response = new TaskResponse(
                1L,
                "Spring Boot lernen",
                null,
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null,
                null,
                1L
        );

        Pageable pageable = PageRequest.of(0, 2);

        Page<Task> taskPage = new PageImpl<>(
                List.of(task),
                pageable,
                5
        );

        when(taskRepository.findAll(pageable))
                .thenReturn(taskPage);

        when(taskMapper.toResponse(task))
                .thenReturn(response);

        // Act
        Page<TaskResponse> result = taskService.getAllTasks(pageable);

        // Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle())
                .isEqualTo("Spring Boot lernen");

        assertThat(result.getTotalElements()).isEqualTo(5);
        assertThat(result.getTotalPages()).isEqualTo(3);
        assertThat(result.getNumber()).isZero();

        verify(taskRepository).findAll(pageable);
        verify(taskMapper).toResponse(task);
    }

    @Test
    void updateTask_shouldThrowException_whenTaskNotFound() {

        // Arrange
        Long taskId = 999L;

        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("Neuer Titel");
        request.setDescription("Neue Beschreibung");
        request.setStatus(TaskStatus.IN_PROGRESS);
        request.setPriority(TaskPriority.HIGH);
        request.setUserId(1L);

        when(taskRepository.findById(taskId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.updateTask(taskId, request))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task with id 999 not found");

        verify(taskRepository).findById(taskId);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void getTasksByStatus_shouldReturnFilteredTasks() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        Task task = new Task();
        task.setId(1L);
        task.setTitle("Spring Boot lernen");

        TaskResponse response = new TaskResponse(
                1L,
                "Spring Boot lernen",
                null,
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                null,
                null,
                null
        );

        Page<Task> taskPage = new PageImpl<>(
                List.of(task),
                pageable,
                1
        );

        when(taskRepository.findByStatus(TaskStatus.IN_PROGRESS, pageable))
                .thenReturn(taskPage);

        when(taskMapper.toResponse(task))
                .thenReturn(response);

        // Act
        Page<TaskResponse> result = taskService.getTasksByStatus(
                TaskStatus.IN_PROGRESS,
                pageable
        );

        // Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getStatus())
                .isEqualTo(TaskStatus.IN_PROGRESS);

        verify(taskRepository).findByStatus(TaskStatus.IN_PROGRESS, pageable);
        verify(taskMapper).toResponse(task);
    }

    @Test
    void getTasksByPriority_shouldReturnFilteredTasks() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        Task task = new Task();
        task.setId(1L);
        task.setTitle("Spring Boot lernen");

        TaskResponse response = new TaskResponse(
                1L,
                "Spring Boot lernen",
                null,
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null,
                null,
                null
        );

        Page<Task> taskPage = new PageImpl<>(
                List.of(task),
                pageable,
                1
        );

        when(taskRepository.findByPriority(TaskPriority.HIGH, pageable))
                .thenReturn(taskPage);

        when(taskMapper.toResponse(task))
                .thenReturn(response);

        // Act
        Page<TaskResponse> result = taskService.getTasksByPriority(
                TaskPriority.HIGH,
                pageable
        );

        // Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getPriority())
                .isEqualTo(TaskPriority.HIGH);

        verify(taskRepository).findByPriority(TaskPriority.HIGH, pageable);
        verify(taskMapper).toResponse(task);
    }

    @Test
    void getTasksByStatusAndPriority_shouldReturnFilteredTasks() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        Task task = new Task();
        task.setId(1L);
        task.setTitle("Spring Boot lernen");

        TaskResponse response = new TaskResponse(
                1L,
                "Spring Boot lernen",
                null,
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                null,
                null,
                null
        );

        Page<Task> taskPage = new PageImpl<>(
                List.of(task),
                pageable,
                1
        );

        when(taskRepository.findByStatusAndPriority(
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                pageable
        )).thenReturn(taskPage);

        when(taskMapper.toResponse(task))
                .thenReturn(response);

        // Act
        Page<TaskResponse> result =
                taskService.getTasksByStatusAndPriority(
                        TaskStatus.IN_PROGRESS,
                        TaskPriority.HIGH,
                        pageable
                );

        // Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getStatus())
                .isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(result.getContent().get(0).getPriority())
                .isEqualTo(TaskPriority.HIGH);

        verify(taskRepository).findByStatusAndPriority(
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                pageable
        );

        verify(taskMapper).toResponse(task);
    }
}