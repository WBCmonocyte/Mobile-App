package com.example.easysport.data.model

data class TournamentItem(
    val id: String,
    val title: String,
    val courtId: String,
    val courtName: String,
    val address: String,
    val startsAt: String,
    val endsAt: String,
    val maxTeams: Int,
    val isDemo: Boolean,
    val registeredTeamsCount: Int = 0,
    val entryFee: Int = 0,
    val prizePool: String = "",
    val description: String = "",
    val sportType: String = "FOOTBALL",
    val formatType: String = "KNOCKOUT",
    val alreadyRegistered: Boolean = false,
)
