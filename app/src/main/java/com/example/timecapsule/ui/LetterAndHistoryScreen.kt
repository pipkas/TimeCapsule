package com.example.timecapsule.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.timecapsule.util.formatDay

/** История: список уже открытых писем. */
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpenLetter: (Long) -> Unit,
    viewModel: LettersViewModel = viewModel()
) {
    val letters by viewModel.openedLetters.collectAsStateWithLifecycle()

    Scaffold(topBar = { BackTopBar("История", onBack) }) { padding ->
        if (letters.isEmpty()) {
            CenterMessage("Вы ещё не открывали письма", Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(letters, key = { it.id }) { letter ->
                    LetterCard(
                        title = letter.title,
                        subtitle = "Открыто: ${formatDay(letter.openedAt ?: letter.openDate)}",
                        onClick = { onOpenLetter(letter.id) }
                    )
                }
            }
        }
    }
}

/**
 * Просмотр письма. Один и тот же экран используется и для первого открытия капсулы,
 * и для повторного чтения из истории.
 */
@Composable
fun LetterScreen(
    onBack: () -> Unit,
    viewModel: LetterDetailViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(topBar = { BackTopBar("Письмо", onBack) }) { padding ->
        val modifier = Modifier.padding(padding)
        when (val s = state) {
            LetterUiState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            LetterUiState.NotFound -> CenterMessage("Письмо не найдено", modifier)

            is LetterUiState.Locked -> CenterMessage(
                "Это письмо ещё закрыто.\nОно станет доступно ${formatDay(s.openDate)}.",
                modifier
            )

            is LetterUiState.Available -> Column(
                modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(s.letter.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Написано: ${formatDay(s.letter.createdAt)} · Открытие: ${formatDay(s.letter.openDate)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(16.dp))
                Text(s.letter.text, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
