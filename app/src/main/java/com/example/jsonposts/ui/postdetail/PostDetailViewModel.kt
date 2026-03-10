package com.example.jsonposts.ui.postdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jsonposts.domain.model.PostDetail
import com.example.jsonposts.domain.repository.PostRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PostDetailState {
    data object Loading : PostDetailState
    data class Success(val post: PostDetail) : PostDetailState
    data class Failure(val message: String) : PostDetailState
}

@HiltViewModel
class PostDetailViewModel @Inject constructor(
    handle: SavedStateHandle,
    private val repo: PostRepository
) : ViewModel() {

    private val postId: Int = checkNotNull(handle["postId"])

    private val _state = MutableStateFlow<PostDetailState>(PostDetailState.Loading)
    val state: StateFlow<PostDetailState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = PostDetailState.Loading
            repo.getPost(postId)
                .onSuccess { _state.value = PostDetailState.Success(it) }
                .onFailure { _state.value = PostDetailState.Failure(it.localizedMessage ?: "Unknown error") }
        }
    }
}
