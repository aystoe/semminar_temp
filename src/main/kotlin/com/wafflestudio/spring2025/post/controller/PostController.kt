package com.wafflestudio.spring2025.post.controller

import com.wafflestudio.spring2025.post.dto.CreatePostRequest
import com.wafflestudio.spring2025.post.dto.CreatePostResponse
import com.wafflestudio.spring2025.post.dto.PostPagingResponse
import com.wafflestudio.spring2025.post.dto.UpdatePostRequest
import com.wafflestudio.spring2025.post.service.PostService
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
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/boards/{boardId}/posts")
class PostController(
    private val postService: PostService,
) {
    // TODO
    @PostMapping
    fun createPost(
        @LoggedInUser user: User,
        @RequestParam boardId: Long,
        @RequestBody request: CreatePostRequest,
    ): ResponseEntity<CreatePostResponse> = ResponseEntity.ok(postService.createPost(user, boardId, request))

    @GetMapping("/{postId}")
    fun getPost(
        @PathVariable postId: Long,
    ): ResponseEntity<CreatePostResponse> = ResponseEntity.ok(postService.getPost(postId))

    @GetMapping
    fun getPosts(
        @RequestParam boardId: Long,
        @RequestParam(required = false) nextCreatedAt: Long?,
        @RequestParam(required = false) nextId: Long?,
        @RequestParam(defaultValue = "20") limit: Int,
    ): ResponseEntity<PostPagingResponse> = ResponseEntity.ok(postService.getPosts(boardId, nextCreatedAt, nextId, limit))

    @PutMapping("/{postId}")
    fun updatePost(
        @LoggedInUser user: User,
        @PathVariable postId: Long,
        @RequestBody request: UpdatePostRequest,
    ): ResponseEntity<CreatePostResponse> = ResponseEntity.ok(postService.updatePost(user, postId, request))

    @DeleteMapping("/{postId}")
    fun deletePost(
        @LoggedInUser user: User,
        @PathVariable postId: Long,
    ): ResponseEntity<Void> {
        postService.deletePost(user, postId)
        return ResponseEntity.noContent().build()
    }
}
