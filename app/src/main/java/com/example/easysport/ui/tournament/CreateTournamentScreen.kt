package com.example.easysport.ui.tournament

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.easysport.data.remote.StaffOwnerApiClient
import com.example.easysport.data.repository.CourtStore
import com.example.easysport.ui.owner.TournamentFormSheet
import kotlinx.coroutines.launch

@Composable
fun CreateTournamentScreen(
    onTournamentCreated: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val courts by CourtStore.courts.collectAsState()
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (courts.isEmpty()) CourtStore.refresh(context)
    }

    TournamentFormSheet(
        initial = null,
        courts = courts,
        onDismiss = onBack,
        onSave = { title, courtId, startsAt, endsAt, maxTeams, entryFee, prizePool, contactPhone, description, sportType, formatType ->
            if (!saving) {
                saving = true
                coroutineScope.launch {
                    runCatching {
                        StaffOwnerApiClient.createOwnerTournament(
                            title,
                            courtId,
                            startsAt,
                            endsAt,
                            maxTeams,
                            entryFee,
                            prizePool,
                            contactPhone,
                            description,
                            sportType,
                            formatType
                        )
                    }.onSuccess {
                        Toast.makeText(context, "Đã tạo giải đấu thành công.", Toast.LENGTH_SHORT).show()
                        onTournamentCreated()
                        onBack()
                    }.onFailure { error ->
                        Toast.makeText(
                            context,
                            error.message ?: "Không thể tạo giải đấu.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    saving = false
                }
            }
        },
    )
}
