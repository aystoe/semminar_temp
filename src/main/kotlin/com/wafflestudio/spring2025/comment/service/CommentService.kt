package com.wafflestudio.spring2025.comment.service

import com.wafflestudio.spring2025.comment.dto.CreateCommentRequest
import com.wafflestudio.spring2025.comment.dto.ListCommentResponse
import com.wafflestudio.spring2025.comment.dto.UpdateCommentRequest
import com.wafflestudio.spring2025.comment.dto.core.CommentDto
import com.wafflestudio.spring2025.comment.model.Comment
import com.wafflestudio.spring2025.comment.repository.CommentRepository
import com.wafflestudio.spring2025.user.dto.core.UserDto
import com.wafflestudio.spring2025.user.model.User
import com.wafflestudio.spring2025.user.repository.UserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.Instant

@Service
class CommentService(
    private val commentRepository: CommentRepository,
    private val userRepository: UserRepository,
) {
    // TODO
    fun getComments(postId: Long): ListCommentResponse {
        val comments = commentRepository.findAllByPostIdOrderByCreatedAtDesc(postId)

        // N+1 방지
        val userIds = comments.map { it.userId }.distinct()
        val usersById = userRepository.findAllById(userIds).associateBy { it.id!! }

        val commentDtos =
            comments.map { comment ->
                val user =
                    usersById[comment.userId]
                        ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User not found for comment ${comment.id}")

                CommentDto(
                    id = comment.id!!,
                    content = comment.content,
                    postId = comment.postId,
                    user = UserDto(user),
                    createdAt = comment.createdAt!!.epochSecond,
                    updatedAt = comment.updatedAt!!.epochSecond,
                )
            }

        return ListCommentResponse(commentDtos)
    }

    fun createComment(
        user: User,
        postId: Long,
        request: CreateCommentRequest,
    ): CommentDto {
        if (request.content.isBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Content cannot be blank")
        }

        val now = Instant.now()
        val saved =
            commentRepository.save(
                Comment(
                    content = request.content.trim(),
                    userId = user.id!!,
                    postId = postId,
                    createdAt = now,
                    updatedAt = now,
                ),
            )

        return CommentDto(
            id = saved.id!!,
            content = saved.content,
            postId = saved.postId,
            user = UserDto(user),
            createdAt = saved.createdAt!!.epochSecond,
            updatedAt = saved.updatedAt!!.epochSecond,
        )
    }

    fun updateComment(
        user: User,
        postId: Long,
        commentId: Long,
        request: UpdateCommentRequest,
    ): CommentDto {
        if (request.content.isBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Content cannot be blank")
        }

        val comment =
            commentRepository.findByIdAndPostId(commentId, postId)
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found")

        if (comment.userId != user.id) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed to edit")
        }

        comment.content = request.content.trim()
        comment.updatedAt = Instant.now()
        val saved = commentRepository.save(comment)

        val commentOwner =
            userRepository.findByIdOrNull(saved.userId)
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")

        return CommentDto(
            id = saved.id!!,
            content = saved.content,
            postId = saved.postId,
            user = UserDto(commentOwner),
            createdAt = saved.createdAt!!.epochSecond,
            updatedAt = saved.updatedAt!!.epochSecond,
        )
    }

    fun deleteComment(
        user: User,
        postId: Long,
        commentId: Long,
    ) {
        val comment =
            commentRepository.findByIdAndPostId(commentId, postId)
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found")

        if (comment.userId != user.id) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed to delete")
        }

        commentRepository.delete(comment)
    }
}
