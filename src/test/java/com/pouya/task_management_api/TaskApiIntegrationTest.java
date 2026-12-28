package com.pouya.task_management_api;

import com.pouya.task_management_api.task.Task;
import com.pouya.task_management_api.task.TaskPriority;
import com.pouya.task_management_api.task.TaskRepository;
import com.pouya.task_management_api.task.TaskStatus;
import com.pouya.task_management_api.user.User;
import com.pouya.task_management_api.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class TaskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        userRepository.deleteAll();

        User newUser = new User();
        newUser.setName("Pouya");
        newUser.setEmail("pouya@example.com");
        newUser.setCreatedAt(LocalDateTime.now());
        user = userRepository.save(newUser);
    }

    @Test
    void createTask_shouldPersistTask() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(APPLICATION_JSON)
                        .content(taskJson(user.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Integration Test"))
                .andExpect(jsonPath("$.userId").value(user.getId()));

        assertThat(taskRepository.findAll())
                .extracting(Task::getTitle)
                .containsExactly("Integration Test");
    }

    @Test
    void createTask_shouldReturnNotFound_whenUserDoesNotExist() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(APPLICATION_JSON)
                        .content(taskJson(999999L)))
                .andExpect(status().isNotFound());

        assertThat(taskRepository.count()).isZero();
    }

    @Test
    void getTasks_shouldFilterByStatus() throws Exception {
        saveTask("Offen", TaskStatus.TODO);
        saveTask("Fertig", TaskStatus.DONE);

        mockMvc.perform(get("/tasks").param("status", "TODO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Offen"))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void deleteUser_shouldReturnConflict_whenUserHasTasks() throws Exception {
        saveTask("Offen", TaskStatus.TODO);

        mockMvc.perform(delete("/users/{id}", user.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        assertThat(userRepository.existsById(user.getId())).isTrue();
    }

    private void saveTask(String title, TaskStatus status) {
        Task task = new Task();
        task.setTitle(title);
        task.setStatus(status);
        task.setPriority(TaskPriority.HIGH);
        task.setUser(user);
        task.setCreatedAt(LocalDateTime.now());
        taskRepository.save(task);
    }

    private String taskJson(Long userId) {
        return """
                {
                    "title": "Integration Test",
                    "status": "TODO",
                    "priority": "HIGH",
                    "userId": %d
                }
                """.formatted(userId);
    }

    @Test
    void createUser_shouldReturnConflict_whenEmailExists() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Anna",
                                    "email": "POUYA@example.com"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void getTasks_shouldSortByPriorityInLogicalOrder() throws Exception {
        saveTask("Mittel", TaskPriority.MEDIUM);
        saveTask("Hoch", TaskPriority.HIGH);
        saveTask("Niedrig", TaskPriority.LOW);

        mockMvc.perform(get("/tasks")
                        .param("sortBy", "priority")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Hoch"))
                .andExpect(jsonPath("$.content[1].title").value("Mittel"))
                .andExpect(jsonPath("$.content[2].title").value("Niedrig"));
    }

    private void saveTask(String title, TaskPriority priority) {
        Task task = new Task();
        task.setTitle(title);
        task.setStatus(TaskStatus.TODO);
        task.setPriority(priority);
        task.setUser(user);
        task.setCreatedAt(LocalDateTime.now());
        taskRepository.save(task);
    }
}