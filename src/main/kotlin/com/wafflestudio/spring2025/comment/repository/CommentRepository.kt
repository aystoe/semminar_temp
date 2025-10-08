package com.wafflestudio.spring2025.comment.repository

import com.wafflestudio.spring2025.comment.model.Comment
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository

@Repository
interface CommentRepository : CrudRepository<Comment, Long> {
    fun findAllByPostIdOrderByCreatedAtDesc(postId: Long): List<Comment>

    fun deleteAllByPostId(postId: Long)

    fun findByIdAndPostId(
        id: Long,
        postId: Long,
    ): Comment?
}
