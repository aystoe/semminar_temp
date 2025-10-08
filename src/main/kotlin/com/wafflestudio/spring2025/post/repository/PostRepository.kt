package com.wafflestudio.spring2025.post.repository

import com.wafflestudio.spring2025.post.model.PostWithUserAndBoard
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.Instant

@Repository
class PostRepository(
    private val jdbcTemplate: JdbcTemplate,
) {
    fun save(post: com.wafflestudio.spring2025.post.model.Post): com.wafflestudio.spring2025.post.model.Post {
        val postId =
            savePost(
                userId = post.userId,
                boardId = post.boardId,
                title = post.title,
                content = post.content,
            )
        // DB에서 조회하지 않고 Post 객체를 그대로 만들어 반환
        return com.wafflestudio.spring2025.post.model.Post(
            id = postId,
            userId = post.userId,
            boardId = post.boardId,
            title = post.title,
            content = post.content,
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )
    }

    fun existsBoardById(boardId: Long): Boolean =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM boards WHERE id = ?",
            Long::class.java,
            boardId,
        )!! > 0

    fun findPostWithUserAndBoardById(postId: Long): PostWithUserAndBoard? =
        jdbcTemplate
            .query(
                """
                SELECT p.id, p.title, p.content, p.created_at, p.updated_at,
                       u.id AS user_id, u.username AS user_username,
                       b.id AS board_id, b.name AS board_name
                FROM posts p
                JOIN users u ON p.user_id = u.id
                JOIN boards b ON p.board_id = b.id
                WHERE p.id = ?
                """.trimIndent(),
                arrayOf(postId),
            ) { rs, _ -> mapPostWithUserAndBoard(rs) }
            .firstOrNull()

    fun findPostsByBoardWithPagination(
        boardId: Long,
        lastCreatedAt: Long?,
        lastId: Long?,
        limit: Int,
    ): List<PostWithUserAndBoard> {
        val params = mutableListOf<Any>(boardId)
        val whereClause =
            if (lastCreatedAt != null && lastId != null) {
                params.add(Instant.ofEpochMilli(lastCreatedAt))
                params.add(lastId)
                "AND (p.created_at < ? OR (p.created_at = ? AND p.id < ?))"
            } else {
                ""
            }
        params.add(limit)

        return jdbcTemplate.query(
            """
            SELECT p.id, p.title, p.content, p.created_at, p.updated_at,
                   u.id AS user_id, u.username AS user_username,
                   b.id AS board_id, b.name AS board_name
            FROM posts p
            JOIN users u ON p.user_id = u.id
            JOIN boards b ON p.board_id = b.id
            WHERE p.board_id = ? $whereClause
            ORDER BY p.created_at DESC, p.id DESC
            LIMIT ?
            """.trimIndent(),
            params.toTypedArray(),
        ) { rs, _ -> mapPostWithUserAndBoard(rs) }
    }

    fun savePost(
        userId: Long,
        boardId: Long,
        title: String,
        content: String,
    ): Long {
        jdbcTemplate.update(
            "INSERT INTO posts (user_id, board_id, title, content, created_at, updated_at) VALUES (?, ?, ?, ?, NOW(), NOW())",
            userId,
            boardId,
            title,
            content,
        )
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long::class.java)!!
    }

    fun updatePost(
        postId: Long,
        title: String,
        content: String,
    ) {
        jdbcTemplate.update(
            "UPDATE posts SET title = ?, content = ?, updated_at = NOW() WHERE id = ?",
            title,
            content,
            postId,
        )
    }

    fun deletePost(postId: Long) {
        jdbcTemplate.update("DELETE FROM posts WHERE id = ?", postId)
    }

    private fun mapPostWithUserAndBoard(rs: ResultSet): PostWithUserAndBoard =
        PostWithUserAndBoard(
            id = rs.getLong("id"),
            title = rs.getString("title"),
            content = rs.getString("content"),
            createdAt = rs.getTimestamp("created_at").toInstant(),
            updatedAt = rs.getTimestamp("updated_at").toInstant(),
            user =
                PostWithUserAndBoard.User(
                    id = rs.getLong("user_id"),
                    username = rs.getString("user_username"),
                ),
            board =
                PostWithUserAndBoard.Board(
                    id = rs.getLong("board_id"),
                    name = rs.getString("board_name"),
                ),
        )
}
