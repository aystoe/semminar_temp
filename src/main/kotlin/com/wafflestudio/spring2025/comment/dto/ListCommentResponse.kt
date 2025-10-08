package com.wafflestudio.spring2025.comment.dto

import com.wafflestudio.spring2025.comment.dto.core.CommentDto

data class ListCommentResponse(
    val comments: List<CommentDto>,
)
