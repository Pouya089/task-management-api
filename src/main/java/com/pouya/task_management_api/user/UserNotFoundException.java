package com.pouya.task_management_api.user;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long id) {
        super("User mit der ID " + id + " wurde nicht gefunden");
    }
}
