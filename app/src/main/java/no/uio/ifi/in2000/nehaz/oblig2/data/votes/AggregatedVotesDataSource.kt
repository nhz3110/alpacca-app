package no.uio.ifi.in2000.nehaz.oblig2.data.votes

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.nehaz.oblig2.model.votes.District
import no.uio.ifi.in2000.nehaz.oblig2.model.votes.DistrictVotes

@Serializable
class ApiAggregatedVotesResponse(
    @SerialName("parties") val parties: List<ApiAggregatedVote>,
)

@Serializable
class ApiAggregatedVote(
    @SerialName("partyId") val partyId: String,
    @SerialName("votes") val votes: Int
)

class AggregatedVotesDataSource(private val apiService: AlpacaApiService) {
    suspend fun getVotes(): List<DistrictVotes> {
        return try {
            val response: ApiAggregatedVotesResponse = apiService.getAggregatedVotes()

            response.parties.map { apiVote ->
                DistrictVotes(
                    district = District.DISTRICT_3,
                    alpacaPartyId = apiVote.partyId,
                    numberOfVotesForParty = apiVote.votes
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}




