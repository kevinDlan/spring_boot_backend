package com.kotlin_backend_app.sprint_boot_backend.database.repositories

import com.kotlin_backend_app.sprint_boot_backend.database.models.User
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository

interface UserRepository: MongoRepository<User, ObjectId> {
    fun findByEmail(email: String): User?
}