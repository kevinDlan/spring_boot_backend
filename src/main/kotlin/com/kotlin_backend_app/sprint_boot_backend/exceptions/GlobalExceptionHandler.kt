package com.kotlin_backend_app.sprint_boot_backend.exceptions

import com.kotlin_backend_app.sprint_boot_backend.common.ApiResponse
import io.jsonwebtoken.ExpiredJwtException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.server.ResponseStatusException


@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ExpiredJwtException::class)
    fun handleExpiredJwtException(ex: ExpiredJwtException): ResponseEntity<ApiResponse<Nothing>> {
        val error = ApiResponse<Nothing>(
            success = false,
            errors = "Token expired",
            message = "Your session has expired. Please login again."
        )
        return ResponseEntity(error, HttpStatus.UNAUTHORIZED)
    }


    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDenied(ex: AccessDeniedException): ResponseEntity<ApiResponse<Nothing>> {
        val error = ApiResponse<Nothing>(
            success = false,
            errors = "Access denied",
            message = "You don't have permission to access this resource."
        )
        return ResponseEntity(error, HttpStatus.FORBIDDEN)
    }

    @ExceptionHandler(ResponseStatusException::class)
    fun handleResponseStatus(ex: ResponseStatusException): ResponseEntity<ApiResponse<Nothing>> {
        val status = HttpStatus.resolve(ex.statusCode.value()) ?: HttpStatus.BAD_REQUEST
        val error = ApiResponse<Nothing>(
            success = true,
            errors = status.reasonPhrase,
            message = ex.reason ?: "Something wrong"
        )
        return ResponseEntity(error, status)
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ResponseEntity<ApiResponse<Nothing>> {
        val error = ApiResponse<Nothing>(
            success = false,
            errors = "Internal Server Error",
            message = ex.localizedMessage
        )
        return ResponseEntity(error, HttpStatus.INTERNAL_SERVER_ERROR)
    }
}