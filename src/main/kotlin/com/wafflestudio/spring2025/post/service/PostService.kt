package com.wafflestudio.spring2025.post.service

import com.wafflestudio.spring2025.comment.repository.CommentRepository
import com.wafflestudio.spring2025.post.dto.CreatePostRequest
import com.wafflestudio.spring2025.post.dto.CreatePostResponse
import com.wafflestudio.spring2025.post.dto.PostPagingResponse
import com.wafflestudio.spring2025.post.dto.UpdatePostRequest
import com.wafflestudio.spring2025.post.dto.core.PostDto
import com.wafflestudio.spring2025.post.repository.PostRepository
import com.wafflestudio.spring2025.user.model.User
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.Instant

@Service
class PostService(
    private val postRepository: PostRepository,
    private val commentRepository: CommentRepository,
) {
    fun createPost(
        user: User,
        boardId: Long,
        request: CreatePostRequest,
    ): CreatePostResponse {
        if (request.title.isBlank() || request.content.isBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Title/content cannot be empty")
        }

        val post =
            postRepository.save(
                com.wafflestudio.spring2025.post.model.Post(
                    id = null,
                    userId = user.id!!,
                    boardId = boardId,
                    title = request.title,
                    content = request.content,
                    createdAt = Instant.now(),
                    updatedAt = Instant.now(),
                ),
            )

        val postWithUserAndBoard =
            postRepository.findPostWithUserAndBoardById(post.id!!)
                ?: throw ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Post not found after creation")

        return PostDto(postWithUserAndBoard)
    }

    fun getPost(postId: Long): PostDto {
        val post =
            postRepository.findPostWithUserAndBoardById(postId)
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found")
        return PostDto(post)
    }

    fun getPosts(
        boardId: Long,
        nextCreatedAt: Long?,
        nextId: Long?,
        limit: Int,
    ): PostPagingResponse {
        if (!postRepository.existsBoardById(boardId)) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Board not found")
        }

        val posts = postRepository.findPostsByBoardWithPagination(boardId, nextCreatedAt, nextId, limit)
        val postDtos = posts.map { PostDto(it) }

        val last = posts.lastOrNull()
        val hasNext = posts.size == limit

        val paging =
            PostPagingResponse.Paging(
                nextCreatedAt = last?.createdAt?.toEpochMilli(),
                nextId = last?.id,
                hasNext = hasNext,
            )

        return PostPagingResponse(data = postDtos, paging = paging)
    }

    fun updatePost(
        user: User,
        postId: Long,
        request: UpdatePostRequest,
    ): PostDto {
        val post =
            postRepository.findPostWithUserAndBoardById(postId)
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found")

        if (post.user?.id != user.id) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Only author can update")
        }

        if (request.title.isNullOrBlank() || request.content.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Title/content cannot be empty")
        }

        postRepository.updatePost(postId, request.title, request.content)

        val updatedPost = postRepository.findPostWithUserAndBoardById(postId)!!
        return PostDto(updatedPost)
    }

    fun deletePost(
        user: User,
        postId: Long,
    ) {
        val post =
            postRepository.findPostWithUserAndBoardById(postId)
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found")

        if (post.user?.id != user.id) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Only author can delete")
        }

        commentRepository.deleteAllByPostId(postId) // 여기 이름 바꿔야 함
        postRepository.deletePost(postId)
    }
}
