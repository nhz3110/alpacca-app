package no.uio.ifi.in2000.nehaz.oblig2.data.alpacas

import no.uio.ifi.in2000.nehaz.oblig2.data.votes.VotesRepository
import no.uio.ifi.in2000.nehaz.oblig2.model.alpacas.PartyInfo
import no.uio.ifi.in2000.nehaz.oblig2.model.votes.District

interface AlpacaPartiesRepository {
    suspend fun getAlpacaParties(): List<PartyInfo>
    suspend fun getPartyById(partyId: String): PartyInfo?
    suspend fun getVotesWithPartyNames(): List<PartyVotes>
}

class NetworkAlpacaPartiesRepository(
    private val alpacaPartiesApiService: AlpacaPartiesApiService,
    private val votesRepository: VotesRepository
) : AlpacaPartiesRepository {

    override suspend fun getAlpacaParties() : List<PartyInfo> = alpacaPartiesApiService.getParties().parties

    override suspend fun getPartyById(partyId: String): PartyInfo? {
        return alpacaPartiesApiService.getParties().parties.find{it.id == partyId}
    }

    override suspend fun getVotesWithPartyNames(): List<PartyVotes> {
        val votes = votesRepository.getAllVotes()
        val parties = getAlpacaParties()

        return votes.mapNotNull { vote ->
            val party = parties.find {it.id == vote.alpacaPartyId}
            party?.let {
                PartyVotes(
                    district = vote.district,
                    partyName = it.name,
                    numberOfVotes = vote.numberOfVotesForParty
                )
            }
        }
    }
}

data class PartyVotes(
    val district: District,
    val partyName: String,
    val numberOfVotes: Int
)

