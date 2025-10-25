package com.kotlin_backend_app.sprint_boot_backend.controllers

import com.kotlin_backend_app.sprint_boot_backend.common.ApiResponse
import com.kotlin_backend_app.sprint_boot_backend.common.sha256
import com.kotlin_backend_app.sprint_boot_backend.controllers.NoteController.NoteResponse
import com.kotlin_backend_app.sprint_boot_backend.database.models.Note
import com.kotlin_backend_app.sprint_boot_backend.database.repositories.NoteRepository
import com.kotlin_backend_app.sprint_boot_backend.database.repositories.RefreshTokenRepository
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.bson.types.ObjectId
import org.springframework.http.ResponseEntity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

@RestController
@RequestMapping("/notes")
class NoteController (
    private val repository: NoteRepository,
    private  val refreshTokenRepository: RefreshTokenRepository
) {

    data class NoteRequest(
        val id: String?,
        @field:NotBlank(message = "Title is required")
        val title: String,
        @field:NotBlank(message = "Content is required")
        val content: String,
        val color: Long,
        //val ownerId: String
    )

    data class NoteResponse(
         val id: String,
         val title: String,
         val content: String,
         val color: Long,
         val createdAt: Instant
    )

    @PostMapping
    fun save( @Valid @RequestBody body: NoteRequest): ResponseEntity<ApiResponse<NoteResponse>> {
        val ownerId = SecurityContextHolder.getContext().authentication.principal as String
    val note =   repository.save<Note>(
          Note(
              id = body.id?.let { ObjectId(it) } ?: ObjectId.get(),
              title = body.title,
              content = body.content,
              color = body.color,
              createdAt = Instant.now(),
              ownerId = ObjectId(ownerId),
          )
      )
    return ResponseEntity.ok(
        ApiResponse(
            data = note.toResponse()
        )
    )
    }

    @GetMapping
    fun findByOwnerId(
    ): ResponseEntity<ApiResponse<List<NoteResponse>>>
    {
        val ownerId = SecurityContextHolder.getContext().authentication.principal as String
        val data =  repository.findByOwnerId(ObjectId(ownerId)).map {
            it.toResponse()
        }

        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                data = data
            )
        )
    }

    @DeleteMapping(path = ["/{id}"])
    fun deleteById(@PathVariable id: String): ResponseEntity<ApiResponse<Nothing>>
    {
        val note = repository.findById(ObjectId(id)).orElseThrow{
            IllegalArgumentException("Note not found")
        }
        val ownerId = SecurityContextHolder.getContext().authentication.principal as String
        if(note.ownerId.toHexString() == ownerId)
        {
            repository.deleteById(ObjectId(id))

            return ResponseEntity.ok(
                ApiResponse(
                    message = "Note deleted successfully"
                )
            )
        }

        return ResponseEntity.ok(
            ApiResponse(
                success = false,
                message = "That note can't be deleted."
            )
        )

    }

    @PostMapping("/logout")
    fun logout(@RequestBody body: AuthController.RefreshRequest) : ResponseEntity<ApiResponse<Nothing>>
    {
        val hashedToken = body.refreshToken.sha256()
        val ownerId = SecurityContextHolder.getContext().authentication.principal as String

         refreshTokenRepository.deleteByUserIdAndHashedToken(ObjectId(ownerId), hashedToken)

         return ResponseEntity.ok(
             ApiResponse<Nothing>(
                 success = true,
                 message = "Logout successful"
             )
         )

    }


}

private fun Note.toResponse() : NoteController.NoteResponse {
    return NoteResponse(
        id = id.toHexString(),
        title = title,
        content = content,
        color = color,
        createdAt = createdAt
    )
}