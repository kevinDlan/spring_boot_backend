package com.kotlin_backend_app.sprint_boot_backend.database.repositories

import com.kotlin_backend_app.sprint_boot_backend.database.models.Note
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository

interface NoteRepository: MongoRepository<Note, ObjectId> {

    fun findByOwnerId(ownerId: ObjectId): List<Note>
}