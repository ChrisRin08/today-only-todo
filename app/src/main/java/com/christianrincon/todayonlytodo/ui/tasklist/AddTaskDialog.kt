package com.christianrincon.todayonlytodo.ui.tasklist

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // The text field value is temporary UI state only until the user confirms.
    var title by remember { mutableStateOf("") }
    val trimmedTitle = title.trim()

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Add Task")
        },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = {
                    Text(text = "Task title")
                },
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                enabled = trimmedTitle.isNotBlank(),
                onClick = { onConfirm(trimmedTitle) }
            ) {
                Text(text = "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        }
    )
}
