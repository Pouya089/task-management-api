package com.pouya.task_management_api.user.controller;

import com.pouya.task_management_api.user.UserNotFoundException;
import com.pouya.task_management_api.user.UserService;
import com.pouya.task_management_api.user.dto.CreateUserRequest;
import com.pouya.task_management_api.user.dto.UpdateUserRequest;
import com.pouya.task_management_api.user.dto.UserResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void createUserShouldReturnCreatedUser() throws Exception {

        // Arrange
        CreateUserRequest request = new CreateUserRequest();
        request.setName("Ali");
        request.setEmail("ali@gmail.com");

        UserResponse response = new UserResponse(
                1L,
                "Ali",
                "ali@gmail.com",
                null
        );

        when(userService.createUser(any(CreateUserRequest.class)))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Ali",
                                "email": "ali@gmail.com"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ali"))
                .andExpect(jsonPath("$.email").value("ali@gmail.com"));
        verify(userService).createUser(any(CreateUserRequest.class));
    }
    @Test
    void createUserShouldReturnBadRequestWhenInputIsInvalid() throws Exception {

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "",
                                "email": "invalid-email"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);

    }
    @Test
    void getUserByIdShouldReturnUser() throws Exception {

        // Arrange
        UserResponse response = new UserResponse(
                1L,
                "Ali",
                "ali@gmail.com",
                null
        );

        when(userService.getUserById(1L))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ali"))
                .andExpect(jsonPath("$.email").value("ali@gmail.com"));
    }
    @Test
    void getUserByIdShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {

        // Arrange
        when(userService.getUserById(999L))
                .thenThrow(new UserNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(get("/users/999"))
                .andExpect(status().isNotFound());
    }
    @Test
    void updateUserShouldReturnUpdatedUser() throws Exception {

        // Arrange
        UserResponse response = new UserResponse(
                1L,
                "Ali Updated",
                "updated@gmail.com",
                null
        );

        when(userService.updateUser(
                eq(1L),
                any(UpdateUserRequest.class)
        )).thenReturn(response);

        // Act & Assert
        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Ali Updated",
                                "email": "updated@gmail.com"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ali Updated"))
                .andExpect(jsonPath("$.email").value("updated@gmail.com"));
    }
    @Test
    void updateUserShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {

        // Arrange
        when(userService.updateUser(
                eq(999L),
                any(UpdateUserRequest.class)
        )).thenThrow(new UserNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(put("/users/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Ali",
                                "email": "ali@gmail.com"
                            }
                            """))
                .andExpect(status().isNotFound());
    }
    @Test
    void deleteUserShouldReturnNoContent() throws Exception {

        // Act & Assert
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }
    @Test
    void deleteUserShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {

        // Arrange
        doThrow(new UserNotFoundException(999L))
                .when(userService).deleteUser(999L);

        // Act & Assert
        mockMvc.perform(delete("/users/999"))
                .andExpect(status().isNotFound());

        verify(userService).deleteUser(999L);
    }
    @Test
    void getAllUsersShouldReturnListOfUsers() throws Exception {

        // Arrange
        List<UserResponse> users = List.of(
                new UserResponse(1L, "Ali", "ali@gmail.com", null),
                new UserResponse(2L, "Pouya", "pouya@gmail.com", null)
        );

        when(userService.getAllUsers()).thenReturn(users);

        // Act & Assert
        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ali"))
                .andExpect(jsonPath("$[1].name").value("Pouya"));
    }
}