package com.example.easysport.ui.tournament

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.easysport.data.model.TournamentItem

@Composable
fun RegisterTournamentDialog(
    tournament: TournamentItem,
    isSubmitting: Boolean,
    onConfirmRegister: (teamName: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var teamName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Đăng ký giải đấu", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Giải: ${tournament.title}")
                Text("Lệ phí: ${String.format("%,d VNĐ", tournament.entryFee)}")
                Text("Đăng ký: ${tournament.registeredTeams}/${tournament.maxTeams} đội")
                if (tournament.entryFee > 0) {
                    Text("Lệ phí sẽ được trừ từ Ví EasySport sau khi xác nhận.")
                }

                OutlinedTextField(
                    value = teamName,
                    onValueChange = { teamName = it },
                    label = { Text("Tên đội / VĐV") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = teamName.isNotBlank() && !isSubmitting,
                onClick = { onConfirmRegister(teamName.trim()) }
            ) {
                Text(if (isSubmitting) "Đang đăng ký..." else "Xác nhận đăng ký")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Hủy") }
        }
    )
}