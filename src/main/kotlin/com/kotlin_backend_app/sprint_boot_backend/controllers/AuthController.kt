package com.kotlin_backend_app.sprint_boot_backend.controllers

import com.kotlin_backend_app.sprint_boot_backend.common.ApiResponse
import com.kotlin_backend_app.sprint_boot_backend.common.Constant
import com.kotlin_backend_app.sprint_boot_backend.security.AuthService
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Pattern
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController



@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService
) {

    data class AuthRequest(
        @field:Email(message = "Invalid email format.")
        val email: String,
        @field:Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{9,}$",
            message = "Password must be at least 9 characters long and contain at least one digit, uppercase and lowercase character."
        )
        val password: String,
    )

    data class RefreshRequest(
        val refreshToken: String
    )

    @PostMapping("/register")
    fun register(@Valid @RequestBody body: AuthRequest) : ResponseEntity<ApiResponse<Nothing>>
    {
      authService.register(
          body.email,
          body.password
      )
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
            )
        )
    }

    @PostMapping("/login")
    fun login(@RequestBody body: AuthRequest) : ResponseEntity<ApiResponse<Map<String, Any>>>
    {
        val data =  authService.login(
            body.email,
            body.password
        )
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                data = mapOf(
                    "accessToken" to data.accessToken,
                    "refreshToken" to data.refreshToken,
                    "accessTokenValidityMs" to Constant.accessTokenValidityMs,
                    "refreshTokenValidityMs" to Constant.refreshTokenValidityMs,
                )
            )
        )
    }

    @PostMapping("/refresh")
    fun refreshToken(@RequestBody body: RefreshRequest): ResponseEntity<ApiResponse<Map<String, Any>>>
    {
        val data = authService.refresh(body.refreshToken)

        return ResponseEntity.ok(
            ApiResponse<Map<String, Any>>(
                success = true,
                data= mapOf(
                    "accessToken" to data.accessToken,
                    "refreshToken" to data.refreshToken,
                    "accessTokenValidityMs" to Constant.accessTokenValidityMs,
                    "refreshTokenValidityMs" to Constant.refreshTokenValidityMs,
                )
            )
        )
    }
}