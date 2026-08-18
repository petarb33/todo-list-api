package com.petarb.todolist.dto;

public record AuthResponse(String token, String email, String role) {
}
