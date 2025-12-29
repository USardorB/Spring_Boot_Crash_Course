package dev.usardor.spring_boot_crash_course.controllers

import dev.usardor.spring_boot_crash_course.database.model.Note
import dev.usardor.spring_boot_crash_course.database.repository.NoteRepository
import org.bson.types.ObjectId
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*
import java.time.Instant


@RestController
@RequestMapping("/notes")
class NoteController(
    private val repository: NoteRepository,
) {
    data class NoteRequest(
        val id: String?,
        val title: String,
        val content: String,
        val color: Long,
    )

    data class NoteResponse(
        val id: String,
        val title: String,
        val content: String,
        val color: Long,
        val createdAt: Instant
    )


    @PostMapping
    fun save(@RequestBody body: NoteRequest): NoteResponse {
        val ownerId =
            SecurityContextHolder.getContext().authentication!!.principal as String
        val note = repository.save(
            Note(
                id = body.id?.let { ObjectId(it) } ?: ObjectId.get(),
                title = body.title,
                description = body.content,
                color = body.color,
                createdAt = Instant.now(),
                ownerId = ObjectId(ownerId),
            )
        )
        return note.toResponse()
    }


    @GetMapping
    fun findByOwnerId(): List<NoteResponse> {
        val ownerId =
            SecurityContextHolder.getContext().authentication!!.principal as String
        return repository.findByOwnerId(ObjectId(ownerId)).map {
            it.toResponse()
        }
    }

    @DeleteMapping(path = ["/{id}"])
    fun deleteById(@PathVariable id: String) {
        val ownerId =
            SecurityContextHolder.getContext().authentication!!.principal as String
        val note = repository.findById(ObjectId(id)).orElseThrow {
            IllegalArgumentException("Note not found")
        }
        if (note.ownerId.toHexString() != ownerId) {
            return repository.deleteById(ObjectId(id))
        }


    }

}

private fun Note.toResponse(): NoteController.NoteResponse {
    return NoteController.NoteResponse(
        id = id.toHexString(),
        title = title,
        content = description,
        color = color,
        createdAt = createdAt
    )
}