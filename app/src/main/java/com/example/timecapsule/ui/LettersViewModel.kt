package com.example.timecapsule.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.timecapsule.data.AppDatabase
import com.example.timecapsule.data.Letter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Списки писем для главного экрана (закрытые) и истории (открытые). */
class LettersViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).letterDao()

    val closedLetters: StateFlow<List<Letter>> = dao.observeClosed()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val openedLetters: StateFlow<List<Letter>> = dao.observeOpened()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
