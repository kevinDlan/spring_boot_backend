package com.kotlin_backend_app.sprint_boot_backend.database.repositories

import com.kotlin_backend_app.sprint_boot_backend.database.models.RefreshToken
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository


interface RefreshTokenRepository: MongoRepository<RefreshToken, ObjectId>
{
    fun findByUserIdAndHashedToken(userId: ObjectId, hashedToken: String)
    fun deleteByUserIdAndHashedToken(userId: ObjectId, hashedToken: String)
}