package com.pouya.task_management_api.task;

import com.pouya.task_management_api.TestcontainersConfiguration;
import com.pouya.task_management_api.user.User;
import com.pouya.task_management_api.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        user = saveUser("Pouya", "pouya@example.com");

        saveTask("C", TaskStatus.TODO, TaskPriority.HIGH, user);
        saveTask("A", TaskStatus.TODO, TaskPriority.LOW, user);
        saveTask("B", TaskStatus.DONE, TaskPriority.HIGH, user);
    }

    @Test
    void findByStatus_shouldPaginateAndSort() {
        Page<Task> result = taskRepository.findByStatus(
                TaskStatus.TODO,
                PageRequest.of(0, 1, Sort.by("title").ascending())
        );

        assertThat(result.getContent())
                .extracting(Task::getTitle)
                .containsExactly("A");
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getTotalPages()).isEqualTo(2);
    }

    @Test
    void findByPriority_shouldReturnMatchingTasks() {
        Page<Task> result = taskRepository.findByPriority(
                TaskPriority.HIGH, PageRequest.of(0, 10)
        );

        assertThat(result.getContent())
                .extracting(Task::getTitle)
                .containsExactlyInAnyOrder("B", "C");
    }

    @Test
    void findByStatusAndPriority_shouldReturnOnlyExactMatches() {
        Page<Task> result = taskRepository.findByStatusAndPriority(
                TaskStatus.TODO, TaskPriority.HIGH, PageRequest.of(0, 10)
        );

        assertThat(result.getContent())
                .extracting(Task::getTitle)
                .containsExactly("C");
    }

    @Test
    void findByUserId_shouldReturnOnlyTasksOfThatUser() {
        User otherUser = saveUser("Anna", "anna@example.com");
        saveTask("D", TaskStatus.TODO, TaskPriority.LOW, otherUser);

        assertThat(taskRepository.findByUserId(user.getId()))
                .extracting(Task::getTitle)
                .containsExactlyInAnyOrder("A", "B", "C");
    }

    private User saveUser(String name, String email) {
        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setCreatedAt(LocalDateTime.now());
        return userRepository.save(newUser);
    }

    private void saveTask(
            String title, TaskStatus status, TaskPriority priority, User owner
    ) {
        Task task = new Task();
        task.setTitle(title);
        task.setStatus(status);
        task.setPriority(priority);
        task.setUser(owner);
        task.setCreatedAt(LocalDateTime.now());
        taskRepository.save(task);
    }
}