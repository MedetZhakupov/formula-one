package app.formulaone.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.formulaone.shared.domain.Loaded
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>

    /** [isStale]: shown from an expired cache because the network failed. [isRefreshing]: a reload is in flight. */
    data class Content<T>(
        val value: T,
        val isStale: Boolean = false,
        val isRefreshing: Boolean = false,
    ) : UiState<T>

    data class Error(val message: String) : UiState<Nothing>
}

/** Base for screens that load one [Loaded] value, with retry and pull-to-refresh. */
abstract class LoadableViewModel<T>(private val loader: suspend (forceRefresh: Boolean) -> Loaded<T>) : ViewModel() {
    private val _state = MutableStateFlow<UiState<T>>(UiState.Loading)
    val state: StateFlow<UiState<T>> = _state.asStateFlow()

    init {
        load(force = false)
    }

    fun retry() {
        _state.value = UiState.Loading
        load(force = true)
    }

    fun refresh() {
        _state.update { if (it is UiState.Content) it.copy(isRefreshing = true) else UiState.Loading }
        load(force = true)
    }

    private fun load(force: Boolean) {
        viewModelScope.launch {
            try {
                val loaded = loader(force)
                _state.value = UiState.Content(loaded.value, isStale = loaded.isStale)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { previous ->
                    // Keep showing existing content if only a manual refresh failed.
                    if (previous is UiState.Content) previous.copy(isRefreshing = false, isStale = true)
                    else UiState.Error(e.toUserMessage())
                }
            }
        }
    }
}

internal fun Throwable.toUserMessage(): String = when (this) {
    is NoSuchElementException -> "Nothing found for this request."
    else -> "Couldn't load data. Check your connection and try again."
}
