package com.example.jsonposts.data.repository

import com.example.jsonposts.data.remote.JsonPlaceholderApi
import com.example.jsonposts.data.remote.dto.PostDto
import com.example.jsonposts.domain.model.Post
import com.example.jsonposts.domain.model.PostDetail
import com.example.jsonposts.domain.repository.PostRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

private const val PREVIEW_MAX_LENGTH = 100

@Singleton
class PostRepositoryImpl @Inject constructor(
    private val api: JsonPlaceholderApi
) : PostRepository {

    override suspend fun getPosts(): Result<List<Post>> = apiCall {
        api.getPosts().map { it.toPost() }
    }

    override suspend fun getPostsByUser(userId: Int): Result<List<Post>> = apiCall {
        api.getPostsByUser(userId).map { it.toPost() }
    }

    override suspend fun getPost(id: Int): Result<PostDetail> = apiCall {
        api.getPost(id).toPostDetail()
    }

    // отдельная обёртка вместо runCatching — тот глотает CancellationException и ломает structured concurrency
    private inline fun <T> apiCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (cancel: CancellationException) {
        throw cancel
    } catch (ex: Exception) {
        Result.failure(ex)
    }

    private fun PostDto.toPost() = Post(
        id = id,
        userId = userId,
        title = title.replaceFirstChar { it.uppercaseChar() },
        preview = buildPreview(body)
    )

    private fun PostDto.toPostDetail() = PostDetail(
        id = id,
        userId = userId,
        title = title.replaceFirstChar { it.uppercaseChar() },
        body = body.trim()
    )

    private fun buildPreview(raw: String): String {
        val oneLine = raw.replace('\n', ' ').trim()
        if (oneLine.length <= PREVIEW_MAX_LENGTH) return oneLine
        return oneLine.take(PREVIEW_MAX_LENGTH).trimEnd() + "…"
    }
}
