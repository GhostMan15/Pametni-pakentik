package org.example.project

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp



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
            Text(
                text = "Ali se je paketnik odprl",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 20.sp
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmation,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFF22D3EE)
                )
            ) {
                Text("Da", fontWeight = FontWeight.Bold)
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismissRequest,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFFB7185)
                )
            ) {
                Text("Ne", fontWeight = FontWeight.Bold)
            }
        }
    )

}