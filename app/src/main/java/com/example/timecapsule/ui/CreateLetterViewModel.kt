package com.example.timecapsule.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.timecapsule.data.AppDatabase
import com.example.timecapsule.data.Letter
import com.example.timecapsule.util.today
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateLetterState(
    val title: String = "",
    val text: String = "",
    val openDate: Long? = null,
    val showErrors: Boolean = false,
    val saved: Boolean = false
)

class CreateLetterViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).letterDao()

    private val _state = MutableStateFlow(CreateLetterState())
    val state: StateFlow<CreateLetterState> = _state.asStateFlow()

    fun onTitleChange(value: String) = _state.update { it.copy(title = value) }

    fun onTextChange(value: String) = _state.update { it.copy(text = value) }

    fun onDateChange(epochDay: Long) = _state.update { it.copy(openDate = epochDay) }

    fun save() {
        val s = _state.value
        val date = s.openDate
        // Валидация обязательных полей
        if (s.title.isBlank() || s.text.isBlank() || date == null || date < today()) {
            _state.update { it.copy(showErrors = true) }
            return
        }
        viewModelScope.launch {
            dao.insert(
                Letter(
                    title = s.title.trim(),
                    text = s.text.trim(),
                    createdAt = today(),
                    openDate = date
                )
            )
            _state.update { it.copy(saved = true) }
        }
    }
}
