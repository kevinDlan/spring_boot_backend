package com.kotlin_backend_app.sprint_boot_backend.common

import java.time.Instant


data class ApiResponse<T> (
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null,
    val errors: Any? = null,
    val timestamp: Instant = Instant.now()
)