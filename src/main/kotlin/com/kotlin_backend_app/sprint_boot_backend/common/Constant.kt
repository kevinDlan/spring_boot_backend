package com.kotlin_backend_app.sprint_boot_backend.common

object Constant {
    const val accessTokenValidityMs = 15L * 60L * 1000L
    const val refreshTokenValidityMs = 30L * 24 * 60 * 60 * 1000L
    val excludedPaths = listOf<String>("/auth")
} 