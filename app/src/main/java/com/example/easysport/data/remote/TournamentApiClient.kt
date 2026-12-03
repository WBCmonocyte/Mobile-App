package com.example.easysport.data.remote

import com.example.easysport.data.model.TournamentItem

class TournamentApiClient {

    suspend fun getOpenTournaments(): List<TournamentItem> =
        PaymentApiClient.getUpcomingTournaments()

    suspend fun registerTournament(tournamentId: String, teamName: String): Result<Unit> =
        PaymentApiClient.registerTournament(tournamentId, teamName)
}
