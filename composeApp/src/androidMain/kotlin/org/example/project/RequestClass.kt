package org.example.project

import android.graphics.Color
import androidx.compose.foundation.content.MediaType.Companion.Text
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        onDismissRequest = onDismissRequest,
        containerColor = Color(0xFF1E293B),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFCBD5E1),
        shape = RoundedCornerShape(20.dp),

        title = {
            Text(text = "Ali se je paktenik odprl?",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 20.sp
            )
        },
        text = {
            Text(response,
                color = Color(0xFF94A3B8),
                fontSize = 14.sp
            )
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