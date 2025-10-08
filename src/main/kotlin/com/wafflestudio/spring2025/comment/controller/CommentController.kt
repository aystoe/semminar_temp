package com.wafflestudio.spring2025.comment.controller

import com.wafflestudio.spring2025.comment.dto.CreateCommentRequest
import com.wafflestudio.spring2025.comment.dto.ListCommentResponse
import com.wafflestudio.spring2025.comment.dto.UpdateCommentRequest
import com.wafflestudio.spring2025.comment.service.CommentService
import com.wafflestudio.spring2025.user.LoggedInUser
import com.wafflestudio.spring2025.user.model.User
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/posts/{postId}/comments")
class CommentController(
    private val commentService: CommentService,
) {
    // TODO
    @GetMapping
    fun getComments(
        @PathVariable postId: Long,
    ): ResponseEntity<ListCommentResponse> {
        val response = commentService.getComments(postId)
        return ResponseEntity.ok(response)
    }

    @PostMapping
    fun createComment(
        @PathVariable postId: Long,
        @LoggedInUser user: User,
        @RequestBody request: CreateCommentRequest,
    ): ResponseEntity<Any> {
        val response = commentService.createComment(user, postId, request)
        return ResponseEntity.ok(response)
    }

    @PutMapping("/{commentId}")
    fun updateComment(
        @PathVariable postId: Long,
        @PathVariable commentId: Long,
        @LoggedInUser user: User,
        @RequestBody request: UpdateCommentRequest,
    ): ResponseEntity<Any> {
        val response = commentService.updateComment(user, postId, commentId, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{commentId}")
    fun deleteComment(
        @PathVariable postId: Long,
        @PathVariable commentId: Long,
        @LoggedInUser user: User,
    ): ResponseEntity<Void> {
        commentService.deleteComment(user, postId, commentId)
        return ResponseEntity.noContent().build()
    }
}
