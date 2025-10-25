package com.kotlin_backend_app.sprint_boot_backend

import com.kotlin_backend_app.sprint_boot_backend.common.ApiResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice


@RestControllerAdvice
class GlobalValidationHandler {

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handlerValidationError(e: MethodArgumentNotValidException): ResponseEntity<ApiResponse<Nothing>>
    {
        val errors = e.bindingResult.allErrors.map {
            it.defaultMessage ?: "Invalid value"
        }

        return ResponseEntity
            .status(400)
            .body(ApiResponse(
                    success = false,
                    message = "Validations fails",
                    errors = errors
                )
            )
    }

}