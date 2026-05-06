package com.example.lab4

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                TextEditorScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextEditorScreen() {
    val context = LocalContext.current
    val activity = context as? Activity

    var text by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    // --- Відкрити файл ---
    val openFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    text = stream.bufferedReader().readText()
                }
                snackbarMessage = "Файл відкрито"
            } catch (e: Exception) {
                snackbarMessage = "Помилка відкриття: ${e.message}"
            }
        }
    }

    // --- Зберегти файл ---
    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(text.toByteArray())
                }
                snackbarMessage = "Файл збережено"
            } catch (e: Exception) {
                snackbarMessage = "Помилка збереження: ${e.message}"
            }
        }
    }

    // Показати Snackbar при зміні повідомлення
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Текстовий редактор") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    // Кнопка меню без іконок — використовуємо символ "⋮"
                    Box {
                        TextButton(onClick = { menuExpanded = true }) {
                            Text(
                                text = "⋮",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 24.sp
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Новий") },
                                onClick = {
                                    text = ""
                                    menuExpanded = false
                                    snackbarMessage = "Новий документ"
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Відкрити") },
                                onClick = {
                                    menuExpanded = false
                                    openFileLauncher.launch(arrayOf("text/plain", "text/*"))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Зберегти") },
                                onClick = {
                                    menuExpanded = false
                                    saveFileLauncher.launch("document.txt")
                                }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Вихід") },
                                onClick = {
                                    menuExpanded = false
                                    activity?.finish()
                                }
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        TextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(8.dp),
            placeholder = { Text("Введіть текст тут...") },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}