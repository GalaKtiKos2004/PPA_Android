package com.example.jsonposts.ui.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jsonposts.domain.model.Post
import com.example.jsonposts.domain.repository.PostRepository
import com.example.jsonposts.util.RequestThrottler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PostListState {
    data object Loading : PostListState
    data class Success(val posts: List<Post>, val activeFilter: Int?) : PostListState
    data class Failure(val message: String) : PostListState
}

@HiltViewModel
class PostListViewModel @Inject constructor(
    private val repo: PostRepository
) : ViewModel() {

    private val throttler = RequestThrottler()

    private val _state = MutableStateFlow<PostListState>(PostListState.Loading)
    val state: StateFlow<PostListState> = _state.asStateFlow()

    private val _throttledEvent = MutableSharedFlow<Long>()
    val throttledEvent: SharedFlow<Long> = _throttledEvent.asSharedFlow()

    private var currentFilter: Int? = null

    init {
        loadPosts()
    }

    fun refresh() {
        if (!throttler.tryAcquire()) {
            emitThrottled()
            return
        }
        loadPosts()
    }

    fun filterByUser(userId: Int?) {
        if (!throttler.tryAcquire()) {
            emitThrottled()
            return
        }
        currentFilter = userId
        loadPosts()
    }

    private fun emitThrottled() {
        viewModelScope.launch { _throttledEvent.emit(throttler.remainingMs()) }
    }

    private fun loadPosts() {
        viewModelScope.launch {
            _state.value = PostListState.Loading
            val result = if (currentFilter != null) {
                repo.getPostsByUser(currentFilter!!)
            } else {
                repo.getPosts()
            }
            result
                .onSuccess { _state.value = PostListState.Success(it, currentFilter) }
                .onFailure { _state.value = PostListState.Failure(it.localizedMessage ?: "Unknown error") }
        }
    }
}
