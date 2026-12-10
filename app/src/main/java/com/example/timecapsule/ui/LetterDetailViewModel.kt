package com.example.timecapsule.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.timecapsule.data.AppDatabase
import com.example.timecapsule.data.Letter
import com.example.timecapsule.util.today
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LetterUiState {
    data object Loading : LetterUiState
    data object NotFound : LetterUiState

    /** Дата ещё не наступила: текст письма в состояние НЕ попадает. */
    data class Locked(val openDate: Long) : LetterUiState

    data class Available(val letter: Letter) : LetterUiState
}

class LetterDetailViewModel(
    app: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).letterDao()
    private val letterId: Long = checkNotNull(savedStateHandle["id"])

    private val _state = MutableStateFlow<LetterUiState>(LetterUiState.Loading)
    val state: StateFlow<LetterUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val letter = dao.getById(letterId)
            _state.value = when {
                letter == null -> LetterUiState.NotFound
                letter.openDate > today() -> LetterUiState.Locked(letter.openDate)
                else -> {
                    // Дата наступила: помечаем письмо открытым (оно попадает в историю)
                    if (!letter.isOpened) dao.markOpened(letter.id, today())
                    LetterUiState.Available(letter)
                }
            }
        }
    }
}
