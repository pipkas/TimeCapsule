package com.example.timecapsule.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.timecapsule.util.formatDay
import com.example.timecapsule.util.today

/** Главный экран: список закрытых капсул + кнопка создания письма. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onCreate: () -> Unit,
    onHistory: () -> Unit,
    onOpenLetter: (Long) -> Unit,
    viewModel: LettersViewModel = viewModel()
) {
    val letters by viewModel.closedLetters.collectAsStateWithLifecycle()
    val todayDay = today()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Письмо себе в будущее") },
                actions = { TextButton(onClick = onHistory) { Text("История") } }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreate,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Новое письмо") }
            )
        }
    ) { padding ->
        if (letters.isEmpty()) {
            CenterMessage(
                "Закрытых капсул пока нет.\nСоздайте первое письмо!",
                Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(letters, key = { it.id }) { letter ->
                    val available = letter.openDate <= todayDay
                    LetterCard(
                        title = letter.title,
                        subtitle = if (available) "Пора открыть! Нажмите, чтобы прочитать"
                        else "Откроется: ${formatDay(letter.openDate)}",
                        highlighted = available,
                        onClick = { onOpenLetter(letter.id) }
                    )
                }
            }
        }
    }
}
