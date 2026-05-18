package org.example.project

import androidx.compose.foundation.content.MediaType.Companion.Text
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog

data class OpenBoxRequest(
    val boxId: Int = 1955,
    val tokenFormat: Int = 2
)

data class OpenBoxResponse(
    val data: String?,
    val result: Int,
    val errorNumber: Int
)

@Composable
fun SuccessfulOpeningPopUp(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    response: String
){
    AlertDialog(
        title = {
            Text(text = "Ali se je paktenik odprl?")
        },
        text = {
            Text(response)
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                Text("Da")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                }
            ) {
                Text("Ne")
            }
        }
    )
}