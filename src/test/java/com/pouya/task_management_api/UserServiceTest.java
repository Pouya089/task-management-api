package com.pouya.task_management_api;
import com.pouya.task_management_api.user.dto.UpdateUserRequest;
import static org.mockito.Mockito.never;
import com.pouya.task_management_api.user.*;
import com.pouya.task_management_api.user.dto.CreateUserRequest;
import com.pouya.task_management_api.user.dto.UserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    @Test
    void createUserShouldSaveUserAndReturnResponse() {

        // Arrange
        CreateUserRequest request = new CreateUserRequest();
        request.setName("Ali");
        request.setEmail("ali@gmail.com");

        User savedUser = new User();
        savedUser.setName("Ali");
        savedUser.setEmail("ali@gmail.com");

        UserResponse expectedResponse =
                new UserResponse(
                        1L,
                        "Ali",
                        "ali@gmail.com",
                        null
                );

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        when(userMapper.toResponse(savedUser))
                .thenReturn(expectedResponse);

        // Act
        UserResponse actualResponse =
                userService.createUser(request);

        // Assert
        assertThat(actualResponse.getId()).isEqualTo(1L);
        assertThat(actualResponse.getName()).isEqualTo("Ali");
        assertThat(actualResponse.getEmail())
                .isEqualTo("ali@gmail.com");
        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User capturedUser = userCaptor.getValue();

        assertThat(capturedUser.getName()).isEqualTo("Ali");
        assertThat(capturedUser.getEmail()).isEqualTo("ali@gmail.com");

        verify(userRepository).save(any(User.class));
        verify(userMapper).toResponse(savedUser);
    }
    @Test
    void getUserByIdShouldThrowExceptionWhenUserDoesNotExist() {

        // Arrange
        Long userId = 999L;

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> userService.getUserById(userId))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User mit der ID 999 wurde nicht gefunden");

        verify(userRepository).findById(userId);

        verifyNoInteractions(userMapper);
    }
    @Test
    void updateUserShouldUpdateExistingUser() {

        // Arrange
        Long userId = 1L;

        UpdateUserRequest request = new UpdateUserRequest();
        request.setName("Ali Updated");
        request.setEmail("updated@gmail.com");

        User existingUser = new User();
        existingUser.setName("Ali");
        existingUser.setEmail("ali@gmail.com");

        UserResponse expectedResponse =
                new UserResponse(
                        1L,
                        "Ali Updated",
                        "updated@gmail.com",
                        null
                );

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(existingUser));

        when(userRepository.save(existingUser))
                .thenReturn(existingUser);

        when(userMapper.toResponse(existingUser))
                .thenReturn(expectedResponse);

        // Act
        UserResponse actualResponse =
                userService.updateUser(userId, request);

        // Assert
        assertThat(actualResponse.getName())
                .isEqualTo("Ali Updated");

        assertThat(actualResponse.getEmail())
                .isEqualTo("updated@gmail.com");

        verify(userRepository).findById(userId);
        verify(userRepository).save(existingUser);
        verify(userMapper).toResponse(existingUser);
    }
    @Test
    void updateUserShouldThrowExceptionWhenUserDoesNotExist() {

        // Arrange
        Long userId = 999L;

        UpdateUserRequest request = new UpdateUserRequest();
        request.setName("Ali");
        request.setEmail("ali@gmail.com");

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> userService.updateUser(userId, request))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User mit der ID 999 wurde nicht gefunden");

        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any(User.class));

        verifyNoInteractions(userMapper);
    }
    @Test
    void deleteUserShouldDeleteExistingUser() {

        // Arrange
        Long userId = 1L;

        User existingUser = new User();
        existingUser.setName("Ali");
        existingUser.setEmail("ali@gmail.com");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(existingUser));

        // Act
        userService.deleteUser(userId);

        // Assert
        verify(userRepository).findById(userId);
        verify(userRepository).delete(existingUser);

        verifyNoInteractions(userMapper);
    }
    @Test
    void deleteUserShouldThrowExceptionWhenUserDoesNotExist() {

        // Arrange
        Long userId = 999L;

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> userService.deleteUser(userId))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User mit der ID 999 wurde nicht gefunden");

        // Assert repository interactions
        verify(userRepository).findById(userId);

        verify(userRepository, never())
                .delete(any(User.class));

        verifyNoInteractions(userMapper);
    }

    @Test
    void getAllUsersShouldReturnListOfUsers() {

        // Arrange
        User user1 = new User();
        user1.setName("Ali");
        user1.setEmail("ali@gmail.com");

        User user2 = new User();
        user2.setName("Max");
        user2.setEmail("max@gmail.com");

        UserResponse response1 = new UserResponse(
                1L, "Ali", "ali@gmail.com", null
        );

        UserResponse response2 = new UserResponse(
                2L, "Max", "max@gmail.com", null
        );

        when(userRepository.findAll())
                .thenReturn(List.of(user1, user2));

        when(userMapper.toResponse(user1)).thenReturn(response1);
        when(userMapper.toResponse(user2)).thenReturn(response2);

        // Act
        List<UserResponse> result = userService.getAllUsers();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(UserResponse::getName)
                .containsExactly("Ali", "Max");

        verify(userRepository).findAll();
        verify(userMapper).toResponse(user1);
        verify(userMapper).toResponse(user2);
    }

    @Test
    void getUserByIdShouldReturnUserWhenUserExists() {

        // Arrange
        Long userId = 1L;

        User user = new User();
        user.setName("Ali");
        user.setEmail("ali@gmail.com");

        UserResponse expectedResponse = new UserResponse(
                1L,
                "Ali",
                "ali@gmail.com",
                null
        );

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(userMapper.toResponse(user))
                .thenReturn(expectedResponse);

        // Act
        UserResponse result = userService.getUserById(userId);

        // Assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Ali");
        assertThat(result.getEmail()).isEqualTo("ali@gmail.com");

        verify(userRepository).findById(userId);
        verify(userMapper).toResponse(user);
    }

    @Test
    void updateUserShouldThrowExceptionWhenEmailIsTaken() {
        User existingUser = new User();
        existingUser.setName("Ali");
        existingUser.setEmail("ali@gmail.com");

        UpdateUserRequest request = new UpdateUserRequest();
        request.setName("Ali");
        request.setEmail("max@gmail.com");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmailIgnoreCase("max@gmail.com"))
                .thenReturn(true);

        assertThatThrownBy(() -> userService.updateUser(1L, request))
                .isInstanceOf(EmailAlreadyExistsException.class);

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUserShouldSkipEmailCheckWhenEmailIsUnchanged() {
        User existingUser = new User();
        existingUser.setName("Ali");
        existingUser.setEmail("ali@gmail.com");

        UpdateUserRequest request = new UpdateUserRequest();
        request.setName("Ali Updated");
        request.setEmail("ali@gmail.com");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(existingUser));
        when(userRepository.save(existingUser))
                .thenReturn(existingUser);

        userService.updateUser(1L, request);

        assertThat(existingUser.getName()).isEqualTo("Ali Updated");
        verify(userRepository, never()).existsByEmailIgnoreCase(any());
        verify(userRepository).save(existingUser);
    }
}