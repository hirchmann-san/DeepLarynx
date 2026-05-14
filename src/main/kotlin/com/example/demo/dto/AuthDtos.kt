package com.example.demo.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @Schema(example = "Anna Kowalska")
    @field:NotBlank(message = "Name cannot be blank")
    val name: String,

    @Schema(example = "anna@example.com")
    @field:NotBlank(message = "Email cannot be blank")
    val email: String,

    @Schema(example = "1234")
    @field:Size(min = 4, message = "Password must be at least 4 characters")
    val password: String
)

data class LoginRequest(
    @Schema(example = "anna@example.com")
    @field:NotBlank(message = "Email cannot be blank")
    val email: String,

    @Schema(example = "1234")
    @field:NotBlank(message = "Password cannot be blank")
    val password: String
)

data class AuthResponse(
    @Schema(example = "1")
    val id: Long,

    @Schema(example = "Anna Kowalska")
    val name: String,

    @Schema(example = "anna@example.com")
    val email: String,

    @Schema(example = "USER")
    val role: String
)
