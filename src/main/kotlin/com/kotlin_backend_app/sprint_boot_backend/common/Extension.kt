package com.kotlin_backend_app.sprint_boot_backend.common

import java.security.MessageDigest
import java.util.Base64

fun String.sha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val hashBytes = digest.digest(this.encodeToByteArray())
    return Base64.getEncoder().encodeToString(hashBytes)
}