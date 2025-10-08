package com.wafflestudio.spring2025.comment.dto.core

import com.wafflestudio.spring2025.user.dto.core.UserDto

data class CommentDto(
    val id: Long,
    val content: String,
    val postId: Long,
    val user: UserDto,
    val createdAt: Long,
    val updatedAt: Long,
)
